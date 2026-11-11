package com.hankki.app.member.controller;

import java.util.concurrent.TimeUnit;

import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.hankki.app.member.service.ProfileImageStorageService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class ProfileImageController {	// 저장한 프로필 사진을 화면에 보여 준다

	private final ProfileImageStorageService profileImageStorageService;

	@GetMapping("/uploads/profiles/{fileName:.+}")
	public ResponseEntity<Resource> image(@PathVariable String fileName) {
		Resource image = profileImageStorageService.load(fileName);
		if (image == null) return ResponseEntity.notFound().build();

		MediaType type = fileName.endsWith(".png") ? MediaType.IMAGE_PNG : MediaType.IMAGE_JPEG;
		// 상단 메뉴에서 페이지마다 부르는 사진이다. 사진을 바꾸면 주소도 바뀌므로 브라우저에 하루 동안 보관해 DB 조회를 줄인다
		return ResponseEntity.ok().contentType(type).cacheControl(CacheControl.maxAge(1, TimeUnit.DAYS).cachePrivate()).body(image);
	}

}
