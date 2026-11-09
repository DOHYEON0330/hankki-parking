package com.hankki.app.favorite.controller;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpSession;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hankki.app.auth.model.AuthDto;
import com.hankki.app.favorite.service.FacilityFavoriteService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/member/favorites/api")
@RequiredArgsConstructor
public class FacilityFavoriteController {
	private final FacilityFavoriteService favoriteService;

	@GetMapping
	public ResponseEntity<?> list(HttpSession session) {
		Long memberId = (Long) session.getAttribute(AuthDto.SESSION_MEMBER_ID);
		if (memberId == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		return ResponseEntity.ok(favoriteService.findByMemberId(memberId));
	}

	@GetMapping("/ids")
	public ResponseEntity<?> ids(HttpSession session) {
		Long memberId = (Long) session.getAttribute(AuthDto.SESSION_MEMBER_ID);
		if (memberId == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		return ResponseEntity.ok(favoriteService.findFacilityIdsByMemberId(memberId));
	}

	@PostMapping
	public ResponseEntity<?> add(@RequestParam Long facilityId, HttpSession session) {
		Long memberId = (Long) session.getAttribute(AuthDto.SESSION_MEMBER_ID);
		if (memberId == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		try {
			boolean saved = favoriteService.add(memberId, facilityId);
			return saved ? ResponseEntity.ok(result(true)) : ResponseEntity.status(HttpStatus.FORBIDDEN).body(error("즐겨찾기를 저장할 수 없는 계정이거나 시설이에요."));
		} catch (DuplicateKeyException e) {
			return ResponseEntity.ok(result(true));
		} catch (IllegalArgumentException e) {
			return ResponseEntity.badRequest().body(error(e.getMessage()));
		}
	}

	@DeleteMapping("/{facilityId}")
	public ResponseEntity<?> remove(@PathVariable Long facilityId, HttpSession session) {
		Long memberId = (Long) session.getAttribute(AuthDto.SESSION_MEMBER_ID);
		if (memberId == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		try {
			boolean removed = favoriteService.remove(memberId, facilityId);
			return removed ? ResponseEntity.ok(result(false)) : ResponseEntity.status(HttpStatus.FORBIDDEN).body(error("즐겨찾기를 변경할 수 없는 계정이에요."));
		} catch (IllegalArgumentException e) {
			return ResponseEntity.badRequest().body(error(e.getMessage()));
		}
	}

	private Map<String, Object> result(boolean saved) {
		Map<String, Object> body = new HashMap<>();
		body.put("saved", saved);
		return body;
	}

	private Map<String, Object> error(String message) {
		return Collections.singletonMap("message", message);
	}
}
