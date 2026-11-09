package com.hankki.app.restaurant.controller;

import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;

import com.hankki.app.restaurant.service.RestaurantPublicService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class RestaurantPublicController {	// 이용자 지도: 식당 상세의 메뉴 · 소식 탭 (로그인 없이 읽기만)

	private final RestaurantPublicService publicService;

	@GetMapping("/map/facilities/{facilityId}/restaurant")	// 주소가 /map/facilities로 시작해 오류도 JSON으로 안내된다
	@ResponseBody
	public Map<String, Object> extras(@PathVariable Long facilityId) {
		return publicService.extras(facilityId);
	}

}
