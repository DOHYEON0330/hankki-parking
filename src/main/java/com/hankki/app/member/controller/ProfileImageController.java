package com.hankki.app.member.controller;

import org.springframework.core.io.Resource;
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
		return ResponseEntity.ok().contentType(type).body(image);
	}

}
