package com.hankki.app.chat.controller;

import java.util.Collections;
import java.util.List;

import javax.servlet.http.HttpSession;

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

import com.hankki.app.auth.model.AuthDto;
import com.hankki.app.chat.model.ChatMessageDto;
import com.hankki.app.chat.model.ChatMessageRequest;
import com.hankki.app.chat.model.ChatReportSummaryDto;
import com.hankki.app.chat.model.ChatRoomDto;
import com.hankki.app.chat.service.ReportCooldownException;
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
	public ChatRoomDto room(@RequestParam Long facilityId) {
		ChatRoomDto room = chatRoomService.findRoomByFacility(facilityId);
		if (room == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "이 시설의 그룹톡 방이 없습니다.");
		return room;
	}

	@GetMapping("/rooms/{roomId}/messages")
	public List<ChatMessageDto> messages(@PathVariable Long roomId, @RequestParam(required = false) Long before) {
		if (before != null && before < 1) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "메시지 조회 조건을 확인해 주세요.");
		try {
			return before == null ? chatRoomService.findRecentMessages(roomId) : chatRoomService.findEarlierMessages(roomId, before);
		} catch (IllegalArgumentException e) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
		}
	}

	@GetMapping("/rooms/{roomId}/report-summary")	// 최근 20분 현장 제보 집계. 비회원도 읽을 수 있다
	public ChatReportSummaryDto reportSummary(@PathVariable Long roomId) {
		try {
			return chatRoomService.findRecentReportSummary(roomId);
		} catch (IllegalArgumentException e) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
		}
	}

	@PostMapping("/rooms/{roomId}/messages")
	public ResponseEntity<?> send(@PathVariable Long roomId, @RequestBody ChatMessageRequest request, HttpSession session) {
		Long memberId = (Long) session.getAttribute(AuthDto.SESSION_MEMBER_ID);
		if (memberId == null) return failure(HttpStatus.UNAUTHORIZED, "로그인 후 이용해 주세요.");
		try {
			return ResponseEntity.status(HttpStatus.CREATED).body(chatMessageService.sendMessage(roomId, request, memberId));
        } catch (ReportCooldownException e) {
            return failure(HttpStatus.TOO_MANY_REQUESTS, e.getMessage());
		} catch (IllegalArgumentException e) {
			return failure(HttpStatus.BAD_REQUEST, e.getMessage());
		} catch (IllegalStateException e) {
			return failure(HttpStatus.FORBIDDEN, e.getMessage());
		}
	}

	private ResponseEntity<?> failure(HttpStatus status, String message) {	// 화면이 안내 문구를 읽을 수 있게 JSON으로 돌려준다
		return ResponseEntity.status(status).body(Collections.singletonMap("message", message));
	}

}
