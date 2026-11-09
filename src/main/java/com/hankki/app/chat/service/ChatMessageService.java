package com.hankki.app.chat.service;

import com.hankki.app.common.OracleVarchar;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.BeanUtils;
import org.springframework.dao.DuplicateKeyException;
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
import com.hankki.app.point.service.PointGrantService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ChatMessageService {
    private static final double REPORT_RADIUS_METERS = 150.0;
    private static final int MAX_CONTENT = 300;	// 그룹톡 메시지 글자 수 (F-12-02)
    private static final long GPS_MAX_AGE_MILLIS = 2 * 60 * 1000L;
    private static final long GPS_FUTURE_TOLERANCE_MILLIS = 30 * 1000L;

    private final ChatMessageMapper chatMessageMapper;
    private final ChatRoomMapper chatRoomMapper;
    private final MemberMapper memberMapper;
    private final ChatSocketHandler socketHandler;
    private final PointGrantService pointGrantService;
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
        String content = report ? reportContent(request, room) : (request.getContent() == null ? "" : request.getContent().replace("\r\n", "\n").replace('\r', '\n').trim());
        if (content.isEmpty()) {
            throw new IllegalArgumentException("메시지 내용을 입력해 주세요.");
        }
        if (content.codePointCount(0, content.length()) > MAX_CONTENT) {	// DB 칸도 글자 수로 센다
            throw new IllegalArgumentException("메시지는 300자까지 쓸 수 있어요.");
        }

        String gpsStatus = "NOT_CHECKED";
        List<ReportValue> reportValues = report ? reportValues(request) : new ArrayList<>();
        if (report) {
            gpsStatus = isNearFacility(request, room) ? "VERIFIED" : "NOT_VERIFIED";	// 150m 안이면 인증 표시를 달고, 아니면 표시 없이 제보한다

            // 한 메시지의 각 선택 항목을 각각 구조화해 저장한다.
            for (ReportValue value : reportValues) {
                value.reportItemId = chatMessageMapper.findReportItemId(value.itemCode);
                if (value.reportItemId == null) {
                    throw new IllegalStateException("제보 항목 코드가 DB에 없습니다: " + value.itemCode);
                }
            }
        }

        String requestKey = request.getRequestKey();
        if (requestKey == null || requestKey.trim().isEmpty()) {
            requestKey = UUID.randomUUID().toString();
        }
        if (!OracleVarchar.fitsUtf8Bytes(requestKey, 100)) {
            throw new IllegalArgumentException("요청 키가 올바르지 않습니다.");
        }

        Long existingMessageId = chatMessageMapper.findExistingMessageId(memberId, requestKey);
        if (existingMessageId != null) {
            return chatMessageMapper.findMessageById(existingMessageId);
        }

        if (report) {
            // 회원 행 잠금 뒤 제한을 확인해 같은 계정의 동시 요청도 10분 제한을 우회하지 못하게 한다.
            chatMessageMapper.lockMemberForReport(memberId);
            existingMessageId = chatMessageMapper.findExistingMessageId(memberId, requestKey);
            if (existingMessageId != null) {
                return chatMessageMapper.findMessageById(existingMessageId);
            }
            for (ReportValue value : reportValues) {	// 같은 회원, 시설, 항목의 직전 인정 제보로부터 10분을 본다 (F-19-01)
                value.approved = chatMessageMapper.hasRecentApprovedReport(memberId, room.getFacilityId(), value.reportItemId) == 0;
            }
        }

        ChatMessageDto message = new ChatMessageDto();
        message.setRoomId(roomId);
        message.setMemberId(memberId);
        message.setMessageType(messageType);
        message.setContent(content);
        message.setRequestKey(requestKey);
        message.setGpsStatus(gpsStatus);
        try {
            chatMessageMapper.insertMessage(message);
        } catch (DuplicateKeyException e) {	// 같은 요청이 동시에 와서 먼저 저장된 경우 그 결과를 돌려준다 (F-17-02)
            existingMessageId = chatMessageMapper.findExistingMessageId(memberId, requestKey);
            if (existingMessageId == null) throw e;
            return chatMessageMapper.findMessageById(existingMessageId);
        }

        boolean verified = "VERIFIED".equals(gpsStatus);
        List<String> notApproved = new ArrayList<>();
        for (ReportValue value : reportValues) {
            Long reportId = chatMessageMapper.nextMemberReportId();
            chatMessageMapper.insertMemberReport(
                    reportId, room.getFacilityId(),
                    message.getMessageId(), value.reportItemId, value.textValue, value.unitName,
                    value.approved ? "APPROVED" : "REJECTED",
                    value.approved ? (verified ? "GPS 150m 이내 확인" : "GPS 통과 표시 없이 인정") : "같은 항목의 직전 인정 제보로부터 10분이 지나지 않음",
                    gpsStatus, memberId);
            if (value.approved) {
                pointGrantService.grantForReport(memberId, reportId, verified);	// F-30-01
            } else {
                notApproved.add(value.label());
            }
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

        ChatMessageDto result = new ChatMessageDto();	// 안내는 보낸 사람에게만 돌려주고 같은 방에는 전달하지 않는다
        BeanUtils.copyProperties(saved, result);
        if (!notApproved.isEmpty()) {
            result.setReportNotice(String.join(", ", notApproved) + " 항목은 10분이 지나야 다시 제보로 인정돼요. 메시지는 채팅에 남았어요.");
        }
        return result;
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

    private List<ReportValue> reportValues(ChatMessageRequest request) {
        List<ReportValue> values = new ArrayList<>();
        if (request.getCrowdLevel() != null) {
            values.add(new ReportValue("CROWD_LEVEL", request.getCrowdLevel(), "문자"));
        }
        if (request.getWaitMinutes() != null) {
            values.add(new ReportValue("WAIT_TIME", String.valueOf(request.getWaitMinutes()), "분"));
        }
        if (request.getSeat() != null) {
            values.add(new ReportValue("PARKING_STATUS", request.getSeat(), "문자"));
        }
        return values;
    }

    private boolean isNearFacility(ChatMessageRequest request, ChatRoomDto room) {    // 브라우저가 보낸 판정은 쓰지 않고 서버에서 거리를 잰다
        if (request.getLatitude() == null || request.getLongitude() == null || request.getGpsTimestamp() == null
                || room.getLatitude() == null || room.getLongitude() == null) {
            return false;
        }
        double latitude = request.getLatitude();
        double longitude = request.getLongitude();
        if (!Double.isFinite(latitude) || !Double.isFinite(longitude)
                || latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180) {
            return false;
        }
        long gpsAge = System.currentTimeMillis() - request.getGpsTimestamp();
        if (gpsAge > GPS_MAX_AGE_MILLIS || gpsAge < -GPS_FUTURE_TOLERANCE_MILLIS) {
            return false;
        }
        return distanceMeters(room.getLatitude(), room.getLongitude(),
                latitude, longitude) <= REPORT_RADIUS_METERS;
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

    private static class ReportValue {
        private final String itemCode;
        private final String textValue;
        private final String unitName;
        private Long reportItemId;
        private boolean approved;

        private ReportValue(String itemCode, String textValue, String unitName) {
            this.itemCode = itemCode;
            this.textValue = textValue;
            this.unitName = unitName;
        }

        private String label() {
            return "CROWD_LEVEL".equals(itemCode) ? "혼잡도" : "WAIT_TIME".equals(itemCode) ? "대기시간" : "자리 여부";
        }
    }
}
