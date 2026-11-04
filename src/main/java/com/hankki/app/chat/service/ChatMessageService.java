package com.hankki.app.chat.service;

import java.nio.charset.StandardCharsets;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.hankki.app.chat.mapper.ChatMessageMapper;
import com.hankki.app.chat.mapper.ChatRoomMapper;
import com.hankki.app.chat.model.ChatMessageDto;
import com.hankki.app.chat.model.ChatMessageRequest;
import com.hankki.app.chat.model.ChatRoomDto;
import com.hankki.app.chat.socket.ChatSocketHandler;
import com.hankki.app.member.mapper.MemberMapper;
import com.hankki.app.member.model.MemberDto;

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
    public ChatMessageDto sendMessage(Long roomId, ChatMessageRequest request, Long memberId) {
        if (request == null) {
            throw new IllegalArgumentException("메시지 정보를 확인할 수 없습니다.");
        }

        String messageType = request.getMessageType();
        if (!"CHAT".equals(messageType) && !"REPORT".equals(messageType)) {
            throw new IllegalArgumentException("지원하지 않는 메시지 종류입니다.");
        }

        ChatRoomDto room = chatRoomMapper.findRoomById(roomId);
        if (room == null) {
            throw new IllegalArgumentException("채팅방을 찾을 수 없습니다.");
        }

        MemberDto member = memberMapper.selectById(memberId);    // 세션 값만 믿지 않고 현재 상태를 다시 확인한다
        if (member == null || "Y".equals(member.getWithdrawnFlag())) {
            throw new IllegalStateException("회원 정보를 확인할 수 없습니다. 다시 로그인해 주세요.");
        }
        if ("Y".equals(member.getBlockedFlag())) {
            throw new IllegalStateException("차단된 계정은 그룹톡에 쓸 수 없어요.");
        }

        boolean report = "REPORT".equals(messageType);
        String content = report ? reportContent(request, room) : (request.getContent() == null ? "" : request.getContent().trim());
        if (content.isEmpty()) {
            throw new IllegalArgumentException("메시지 내용을 입력해 주세요.");
        }
        if (content.getBytes(StandardCharsets.UTF_8).length > 300) {    // DB 칸이 300바이트
            throw new IllegalArgumentException("메시지가 너무 길어요. 한글은 100자까지 쓸 수 있어요.");
        }

        String gpsStatus = "NOT_CHECKED";
        Long reportItemId = null;
        String textValue = null;
        String unitName = null;
        if (report) {
            gpsStatus = isNearFacility(request, room) ? "VERIFIED" : "NOT_VERIFIED";    // 거리를 넘거나 위치를 못 받아도 제보는 저장하고 통과 표시만 뺀다 (F-16-01)

            // 한 제보에 대표 항목 하나만 저장한다. 혼잡도가 있으면 집계에 쓰인다
            String reportCode;
            if (request.getCrowdLevel() != null) {
                reportCode = "CROWD_LEVEL";
                textValue = request.getCrowdLevel();
                unitName = "문자";
            } else if (request.getSeat() != null) {
                reportCode = "PARKING_STATUS";
                textValue = request.getSeat();
                unitName = "문자";
            } else {
                reportCode = "WAIT_TIME";
                textValue = String.valueOf(request.getWaitMinutes());
                unitName = "분";
            }
            reportItemId = chatMessageMapper.findReportItemId(reportCode);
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

        if (report) {
            chatMessageMapper.insertMemberReport(
                    chatMessageMapper.nextMemberReportId(), room.getFacilityId(),
                    message.getMessageId(), reportItemId, textValue, unitName, gpsStatus, memberId);
        }

        ChatMessageDto saved = chatMessageMapper.findMessageById(message.getMessageId());
        if (TransactionSynchronizationManager.isSynchronizationActive()) {    // 트랜잭션이 있으면 커밋한 뒤 보낸다
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    socketHandler.broadcast(roomId, saved);
                }
            });
        } else {
            socketHandler.broadcast(roomId, saved);
        }
        return saved;
    }

    // 시설 종류에 맞는 항목만 받아 서버에서 제보 문장을 만든다 (F-13-01)
    private String reportContent(ChatMessageRequest request, ChatRoomDto room) {
        String crowd = request.getCrowdLevel();
        Integer wait = request.getWaitMinutes();
        String seat = request.getSeat();
        if (crowd == null && wait == null && seat == null) {
            throw new IllegalArgumentException("아는 항목을 하나 이상 골라 주세요.");
        }
        boolean parking = "PARKING".equals(room.getPlaceType());
        if (parking ? wait != null : seat != null) {
            throw new IllegalArgumentException("이 시설에 맞지 않는 제보 항목이에요.");
        }

        List<String> parts = new ArrayList<>();
        if (crowd != null) {
            if (!"LOW".equals(crowd) && !"MEDIUM".equals(crowd) && !"HIGH".equals(crowd)) {
                throw new IllegalArgumentException("혼잡도를 다시 골라 주세요.");
            }
            parts.add("혼잡도 " + ("LOW".equals(crowd) ? "여유" : "MEDIUM".equals(crowd) ? "보통" : "혼잡"));
        }
        if (wait != null) {
            if (wait < 0 || wait > 240) {
                throw new IllegalArgumentException("대기시간은 0~240분으로 입력해 주세요.");
            }
            parts.add("대기 " + wait + "분");
        }
        if (seat != null) {
            if (!"YES".equals(seat) && !"NO".equals(seat)) {
                throw new IllegalArgumentException("자리 여부를 다시 골라 주세요.");
            }
            parts.add("자리 " + ("YES".equals(seat) ? "있음" : "없음"));
        }
        return String.join(" · ", parts);
    }

    private boolean isNearFacility(ChatMessageRequest request, ChatRoomDto room) {    // 브라우저가 보낸 판정은 쓰지 않고 서버에서 거리를 잰다
        if (request.getLatitude() == null || request.getLongitude() == null
                || room.getLatitude() == null || room.getLongitude() == null) {
            return false;
        }
        return distanceMeters(room.getLatitude(), room.getLongitude(),
                request.getLatitude(), request.getLongitude()) <= REPORT_RADIUS_METERS;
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
