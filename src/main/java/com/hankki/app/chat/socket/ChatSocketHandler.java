package com.hankki.app.chat.socket;

import java.io.IOException;
import java.net.URI;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hankki.app.chat.model.ChatMessageDto;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ChatSocketHandler extends TextWebSocketHandler {
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final ConcurrentHashMap<Long, Set<WebSocketSession>> rooms = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        Long roomId = readRoomId(session.getUri());
        if (roomId == null) {
            session.close(CloseStatus.BAD_DATA);
            return;
        }
        session.getAttributes().put("chatRoomId", roomId);
        rooms.computeIfAbsent(roomId, key -> new CopyOnWriteArraySet<>()).add(session);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        // 클라이언트는 메시지를 WebSocket으로 직접 저장하지 않고 인증된 REST API로 전송합니다.
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Object roomValue = session.getAttributes().get("chatRoomId");
        if (roomValue instanceof Long) {
            Set<WebSocketSession> sessions = rooms.get((Long) roomValue);
            if (sessions != null) {
                sessions.remove(session);
                if (sessions.isEmpty()) rooms.remove((Long) roomValue, sessions);
            }
        }
    }

    public void broadcast(Long roomId, ChatMessageDto message) {
        Set<WebSocketSession> sessions = rooms.get(roomId);
        if (sessions == null || sessions.isEmpty()) return;

        try {
            String payload = objectMapper.writeValueAsString(message);
            for (WebSocketSession session : sessions) {
                if (!session.isOpen()) {
                    sessions.remove(session);
                    continue;
                }
                try {
                    synchronized (session) {
                        session.sendMessage(new TextMessage(payload));
                    }
                } catch (IOException | IllegalStateException ex) {    // 끊어진 연결 때문에 저장된 메시지가 실패로 보이지 않게 한다
                    sessions.remove(session);
                }
            }
        } catch (IOException ignored) {
            // 메시지 DB 저장은 완료되므로, 특정 연결의 실시간 전송 오류가 저장 결과를 취소하지 않게 합니다.
        }
    }

    private Long readRoomId(URI uri) {
        if (uri == null || uri.getQuery() == null) return null;
        for (String pair : uri.getQuery().split("&")) {
            String[] keyValue = pair.split("=", 2);
            if (keyValue.length == 2 && "roomId".equals(keyValue[0])) {
                try {
                    return Long.valueOf(keyValue[1]);
                } catch (NumberFormatException ignored) {
                    return null;
                }
            }
        }
        return null;
    }
}
