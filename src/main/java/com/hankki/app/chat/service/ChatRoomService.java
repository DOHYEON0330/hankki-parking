package com.hankki.app.chat.service;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hankki.app.chat.mapper.ChatMessageMapper;
import com.hankki.app.chat.mapper.ChatRoomMapper;
import com.hankki.app.chat.model.ChatMessageDto;
import com.hankki.app.chat.model.ChatReportSummaryDto;
import com.hankki.app.chat.model.ChatRoomDto;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ChatRoomService {
    private final ChatRoomMapper chatRoomMapper;
    private final ChatMessageMapper chatMessageMapper;

    @Transactional(rollbackFor = Exception.class)
    public ChatRoomDto findRoomByFacility(Long facilityId) {
        ChatRoomDto room = chatRoomMapper.findRoomByFacilityId(facilityId);
        if (room != null) return room;

        // 먼저 시설 행을 잠그고 재조회해 최초 진입에서도 시설별 방을 한 개만 만든다.
        if (chatRoomMapper.lockFacilityForRoomCreation(facilityId) == null) return null;
        room = chatRoomMapper.findRoomByFacilityId(facilityId);
        if (room != null) return room;

        Long roomId = chatRoomMapper.nextRoomId();
        if (roomId == null || chatRoomMapper.insertRoom(roomId, facilityId) != 1) return null;
        return chatRoomMapper.findRoomByFacilityId(facilityId);
    }

    public ChatRoomDto findExistingRoomByFacility(Long facilityId) {	// 업체 화면은 조회만 하므로 방이 없으면 새로 만들지 않는다
        return chatRoomMapper.findRoomByFacilityId(facilityId);
    }

    public Map<String, Object> countTodayActivity(Long roomId) {	// 키: todayChat · yesterdayChat · todayReport · todayVerified
        Map<String, Object> counts = chatRoomMapper.countTodayActivity(roomId);
        return counts == null ? Collections.emptyMap() : counts;
    }

    public ChatRoomDto findRoom(Long roomId) {
        return chatRoomMapper.findRoomById(roomId);
    }

    public List<ChatMessageDto> findRecentMessages(Long roomId) {
        if (chatRoomMapper.findRoomById(roomId) == null) {
            throw new IllegalArgumentException("채팅방을 찾을 수 없습니다.");
        }
        return chatMessageMapper.findRecentMessages(roomId);
    }

    public List<ChatMessageDto> findEarlierMessages(Long roomId, Long beforeId) {
        if (chatRoomMapper.findRoomById(roomId) == null) {
            throw new IllegalArgumentException("채팅방을 찾을 수 없습니다.");
        }
        return chatMessageMapper.findEarlierMessages(roomId, beforeId);
    }

    public ChatReportSummaryDto findRecentReportSummary(Long roomId) {
        if (chatRoomMapper.findRoomById(roomId) == null) {
            throw new IllegalArgumentException("채팅방을 찾을 수 없습니다.");
        }
        return chatMessageMapper.findRecentReportSummary(roomId);
    }
}
