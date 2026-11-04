package com.hankki.app.chat.service;

import java.nio.charset.StandardCharsets;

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
        if (request == null || request.getContent() == null || request.getContent().trim().isEmpty()) {
            throw new IllegalArgumentException("메시지 내용을 입력해 주세요.");
        }

        String content = request.getContent().trim();
        if (content.getBytes(StandardCharsets.UTF_8).length > 300) {    // DB 칸이 300바이트
            throw new IllegalArgumentException("메시지가 너무 길어요. 한글은 100자까지 쓸 수 있어요.");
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

        String gpsStatus = "NOT_CHECKED";
        Long reportItemId = null;
        String reportValue = content;	// tblMemberReport.text_value. 혼잡도는 집계할 수 있게 코드로 저장
        if ("REPORT".equals(messageType)) {
            if (request.getLatitude() == null || request.getLongitude() == null
                    || room.getLatitude() == null || room.getLongitude() == null) {
                throw new IllegalArgumentException("현장 제보를 위해 위치 확인이 필요합니다.");
            }
            double distance = distanceMeters(
                    room.getLatitude(), room.getLongitude(),
                    request.getLatitude(), request.getLongitude());
            if (distance > REPORT_RADIUS_METERS) {
                throw new IllegalStateException("시설 반경 150m 안에서만 현장 제보를 할 수 있습니다.");
            }
            String reportCode = request.getReportCode();
            if (!"PARKING_STATUS".equals(reportCode)
                    && !"CROWD_LEVEL".equals(reportCode)
                    && !"WAIT_TIME".equals(reportCode)
                    && !"OTHER_INFO".equals(reportCode)) {
                throw new IllegalArgumentException("제보 항목을 선택해 주세요.");
            }
            if ("CROWD_LEVEL".equals(reportCode)) {
                String crowdLevel = request.getCrowdLevel();
                if (!"LOW".equals(crowdLevel) && !"MEDIUM".equals(crowdLevel) && !"HIGH".equals(crowdLevel)) {
                    throw new IllegalArgumentException("혼잡도를 선택해 주세요.");
                }
                reportValue = crowdLevel;
            }
            reportItemId = chatMessageMapper.findReportItemId(reportCode);
            if (reportItemId == null) {
                throw new IllegalStateException("채팅 제보 항목 초기 SQL을 로컬 DB에 먼저 적용해 주세요.");
            }
            gpsStatus = "VERIFIED";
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
                    message.getMessageId(), reportItemId, reportValue, memberId);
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
