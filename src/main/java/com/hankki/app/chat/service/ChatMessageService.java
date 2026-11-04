package com.hankki.app.chat.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationAdapter;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.hankki.app.chat.mapper.ChatMessageMapper;
import com.hankki.app.chat.mapper.ChatRoomMapper;
import com.hankki.app.chat.model.ChatMessageDto;
import com.hankki.app.chat.model.ChatMessageRequest;
import com.hankki.app.chat.model.ChatRoomDto;
import com.hankki.app.chat.socket.ChatSocketHandler;
import com.hankki.app.member.mapper.MemberMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ChatMessageService {
    private static final double REPORT_RADIUS_METERS = 150.0;

    private final ChatMessageMapper chatMessageMapper;
    private final ChatRoomMapper chatRoomMapper;
    private final MemberMapper memberMapper;
    private final ChatSocketHandler socketHandler;
    @Transactional(rollbackFor = Exception.class)
    public ChatMessageDto sendMessage(Long roomId, ChatMessageRequest request, String loginId) {
        if (request == null) {
            throw new IllegalArgumentException("메시지 정보를 확인할 수 없습니다.");
        }

        String content = request.getContent() == null ? "" : request.getContent().trim();
        String messageType = request.getMessageType();
        if (!"CHAT".equals(messageType) && !"REPORT".equals(messageType)) {
            throw new IllegalArgumentException("지원하지 않는 메시지 종류입니다.");
        }
        if ("REPORT".equals(messageType)) {
            String crowdLevel = request.getCrowdLevel();
            if (!"LOW".equals(crowdLevel) && !"MEDIUM".equals(crowdLevel) && !"HIGH".equals(crowdLevel)) {
                throw new IllegalArgumentException("혼잡도를 선택해 주세요.");
            }
            Integer waitMinutes = request.getWaitMinutes();
            if (waitMinutes != null && (waitMinutes < 1 || waitMinutes > 240)) {
                throw new IllegalArgumentException("대기 시간은 1~240분으로 입력해 주세요.");
            }
            String crowdLabel = "LOW".equals(crowdLevel) ? "여유" : "MEDIUM".equals(crowdLevel) ? "보통" : "혼잡";
            content = "혼잡도 " + crowdLabel + (waitMinutes == null ? "" : " · 대기 " + waitMinutes + "분");
        } else if (content.isEmpty()) {
            throw new IllegalArgumentException("메시지 내용을 입력해 주세요.");
        }
        if (content.length() > 300) {
            throw new IllegalArgumentException("메시지는 300자 이하로 입력해 주세요.");
        }

        ChatRoomDto room = chatRoomMapper.findRoomById(roomId);
        if (room == null) {
            throw new IllegalArgumentException("채팅방을 찾을 수 없습니다.");
        }

        Long memberId = memberMapper.findMemberIdByLoginId(loginId);
        if (memberId == null) {
            throw new IllegalStateException("회원 정보를 확인할 수 없습니다. 다시 로그인해 주세요.");
        }

        String gpsStatus = "NOT_CHECKED";
        Long reportItemId = null;
        if ("REPORT".equals(messageType)) {
            gpsStatus = "NOT_VERIFIED";
            if (request.getLatitude() != null && request.getLongitude() != null
                    && room.getLatitude() != null && room.getLongitude() != null) {
                double distance = distanceMeters(
                        room.getLatitude(), room.getLongitude(),
                        request.getLatitude(), request.getLongitude());
                if (distance <= REPORT_RADIUS_METERS) {
                    gpsStatus = "VERIFIED";
                }
            }
            reportItemId = chatMessageMapper.findReportItemId("CROWD_LEVEL");
            if (reportItemId == null) {
                throw new IllegalStateException("채팅 제보 항목 초기 SQL을 로컬 DB에 먼저 적용해 주세요.");
            }
        }

        String requestKey = request.getRequestKey();
        if (requestKey == null || requestKey.trim().isEmpty()) {
            requestKey = UUID.randomUUID().toString();
        }
        if (requestKey.length() > 100) {
            throw new IllegalArgumentException("요청 키가 올바르지 않습니다.");
        }

        Long existingMessageId = chatMessageMapper.findExistingMessageId(memberId, requestKey);
        if (existingMessageId != null) {
            return chatMessageMapper.findMessageById(existingMessageId);
        }

        ChatMessageDto message = new ChatMessageDto();
        message.setRoomId(roomId);
        message.setMemberId(memberId);
        message.setMessageType(messageType);
        message.setContent(content);
        message.setRequestKey(requestKey);
        message.setGpsStatus(gpsStatus);
        chatMessageMapper.insertMessage(message);

        if ("REPORT".equals(messageType)) {
            chatMessageMapper.insertMemberReport(
                    chatMessageMapper.nextMemberReportId(), room.getFacilityId(),
                    message.getMessageId(), reportItemId, request.getCrowdLevel(), gpsStatus);
        }

        ChatMessageDto saved = chatMessageMapper.findMessageById(message.getMessageId());
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronizationAdapter() {
            @Override
            public void afterCommit() {
                socketHandler.broadcast(roomId, saved);
            }
        });
        return saved;
    }

    private double distanceMeters(double lat1, double lng1, double lat2, double lng2) {
        double earthRadius = 6371000.0;
        double phi1 = Math.toRadians(lat1);
        double phi2 = Math.toRadians(lat2);
        double deltaPhi = Math.toRadians(lat2 - lat1);
        double deltaLambda = Math.toRadians(lng2 - lng1);
        double a = Math.sin(deltaPhi / 2) * Math.sin(deltaPhi / 2)
                + Math.cos(phi1) * Math.cos(phi2)
                * Math.sin(deltaLambda / 2) * Math.sin(deltaLambda / 2);
        return earthRadius * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }
}
