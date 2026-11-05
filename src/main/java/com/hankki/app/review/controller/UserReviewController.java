package com.hankki.app.review.controller;

import java.util.Collections;
import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.multipart.MultipartFile;

import com.hankki.app.auth.model.AuthDto;
import com.hankki.app.review.model.UserReviewDto;
import com.hankki.app.review.service.ReviewPhotoStorageService;
import com.hankki.app.review.service.UserReviewService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class UserReviewController {	// 식당 상세의 리뷰 목록과 작성

	private final UserReviewService userReviewService;
	private final ReviewPhotoStorageService reviewPhotoStorageService;

	@GetMapping("/review/api/facilities/{facilityId}")
	@ResponseBody
	public List<UserReviewDto> list(@PathVariable Long facilityId,
			@SessionAttribute(name = AuthDto.SESSION_MEMBER_ID, required = false) Long memberId) {	// 비회원도 읽는다. 세션을 새로 만들지 않는다
		return userReviewService.findReviews(facilityId, memberId);
	}

	@PostMapping("/review/api/facilities/{facilityId}")
	@ResponseBody
	public ResponseEntity<?> write(@PathVariable Long facilityId,
			@RequestParam(required = false) Integer score,
			@RequestParam(defaultValue = "") String content,
			@RequestParam(required = false) MultipartFile photo,
			@SessionAttribute(name = AuthDto.SESSION_MEMBER_ID, required = false) Long memberId,	// 요청 값이 아니라 세션의 회원 번호로만 저장한다
			@SessionAttribute(name = AuthDto.SESSION_AUTH, required = false) AuthDto auth) {
		if (memberId == null) return failure(HttpStatus.UNAUTHORIZED, "로그인 후 이용해 주세요.");
		if (auth != null && auth.isBlocked()) return failure(HttpStatus.FORBIDDEN, "차단된 계정은 리뷰를 쓸 수 없어요.");
		try {
			return ResponseEntity.status(HttpStatus.CREATED).body(userReviewService.write(facilityId, memberId, score, content, photo));
		} catch (IllegalArgumentException e) {
			return failure(HttpStatus.BAD_REQUEST, e.getMessage());
		} catch (IllegalStateException e) {
			return failure(HttpStatus.CONFLICT, e.getMessage());
		} catch (DuplicateKeyException e) {	// 같은 리뷰가 동시에 두 번 들어와 먼저 저장된 경우
			return failure(HttpStatus.CONFLICT, "이미 등록한 리뷰예요.");
		}
	}

	@GetMapping("/uploads/reviews/{fileName:.+}")
	public ResponseEntity<Resource> photo(@PathVariable String fileName) {	// 저장한 리뷰 사진을 화면에 보여 준다
		Resource image = reviewPhotoStorageService.load(fileName);
		if (image == null) return ResponseEntity.notFound().build();

		MediaType type = fileName.endsWith(".png") ? MediaType.IMAGE_PNG : MediaType.IMAGE_JPEG;
		return ResponseEntity.ok().contentType(type).body(image);
	}

	private ResponseEntity<?> failure(HttpStatus status, String message) {	// 화면이 안내 문구를 읽을 수 있게 JSON으로 돌려준다
		return ResponseEntity.status(status).body(Collections.singletonMap("message", message));
	}

}
