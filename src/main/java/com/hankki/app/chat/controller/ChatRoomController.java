package com.hankki.app.chat.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.hankki.app.chat.model.ChatMessageDto;
import com.hankki.app.chat.model.ChatMessageRequest;
import com.hankki.app.chat.model.ChatReportSummaryDto;
import com.hankki.app.chat.model.ChatRoomDto;
import com.hankki.app.chat.service.ChatMessageService;
import com.hankki.app.chat.service.ChatRoomService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/chat/api")
@RequiredArgsConstructor
public class ChatRoomController {
    private final ChatRoomService chatRoomService;
    private final ChatMessageService chatMessageService;

    @GetMapping("/rooms")
    public ChatRoomDto room(@RequestParam("facilityId") Long facilityId) {
        ChatRoomDto room = chatRoomService.findRoomByFacility(facilityId);
        if (room == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "이 시설의 그룹톡 방이 없습니다.");
        }
        return room;
    }

    @GetMapping("/rooms/{roomId}/messages")
    public List<ChatMessageDto> messages(@PathVariable Long roomId) {
        try {
            return chatRoomService.findRecentMessages(roomId);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage());
        }
    }

    @GetMapping("/rooms/{roomId}/report-summary")
    public ChatReportSummaryDto reportSummary(@PathVariable Long roomId) {
        try {
            return chatRoomService.findRecentReportSummary(roomId);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage());
        }
    }

    @PostMapping("/rooms/{roomId}/messages")
    public ResponseEntity<ChatMessageDto> send(
            @PathVariable Long roomId,
            @RequestBody ChatMessageRequest request,
            Principal principal) {
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "로그인 후 이용해 주세요.");
        }
        try {
            ChatMessageDto message = chatMessageService.sendMessage(roomId, request, principal.getName());
            return ResponseEntity.status(HttpStatus.CREATED).body(message);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
        } catch (IllegalStateException ex) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, ex.getMessage());
        }
    }
}
