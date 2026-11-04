package com.hankki.app.chat.service;

import java.util.List;

import org.springframework.stereotype.Service;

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

    public ChatRoomDto findRoomByFacility(Long facilityId) {
        return chatRoomMapper.findRoomByFacilityId(facilityId);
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

    public ChatReportSummaryDto findRecentReportSummary(Long roomId) {
        if (chatRoomMapper.findRoomById(roomId) == null) {
            throw new IllegalArgumentException("채팅방을 찾을 수 없습니다.");
        }
        return chatMessageMapper.findRecentReportSummary(roomId);
    }
}
