package com.hankki.app.map.controller;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.hankki.app.facility.model.FacilityDto;
import com.hankki.app.facility.service.FacilityService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class MapController {

	private final FacilityService fService;
	
	@GetMapping(value = { "/", "/map", "/index" })
	public String index() {

		return "map/index";
	}

	@GetMapping("/map/facilities")	// 지도 화면이 부르는 주소. 지도 영역이나 검색어에 맞는 시설을 JSON으로 돌려준다
	@ResponseBody
	public ResponseEntity<?> facilities(@RequestParam(required = false) BigDecimal swLat,
			@RequestParam(required = false) BigDecimal swLng,
			@RequestParam(required = false) BigDecimal neLat,
			@RequestParam(required = false) BigDecimal neLng,
			@RequestParam(required = false) String keyword,
			@RequestParam(required = false) List<String> filter) {	// 화면에서 고른 필터. 여러 개를 함께 보낸다
		try {
			return ResponseEntity.ok(fService.findMapFacilities(swLat, swLng, neLat, neLng, keyword, filter));
		} catch (IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", e.getMessage()));
		}
	}

	@GetMapping("/map/facilities/near")	// 고른 시설 주변의 시설을 가까운 순으로 돌려준다
	@ResponseBody
	public ResponseEntity<?> nearFacilities(@RequestParam BigDecimal lat, @RequestParam BigDecimal lng,
			@RequestParam(defaultValue = "500") int radius, @RequestParam(defaultValue = "park") String kind) {
		try {
			return ResponseEntity.ok(fService.findNearFacilities(lat, lng, radius, kind));
		} catch (IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", e.getMessage()));
		}
	}

	@GetMapping("/map/facilities/{facilityId}")	// 주소로 바로 연 시설과 지도 밖에서 고른 시설 하나
	@ResponseBody
	public ResponseEntity<FacilityDto> facility(@PathVariable Long facilityId) {
		FacilityDto facility = fService.findMapFacility(facilityId);
		return facility == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(facility);
	}

	@PostMapping("/map/facilities/{facilityId}/view")
	@ResponseBody
	public ResponseEntity<Void> recordFacilityView(@PathVariable Long facilityId,
			@RequestParam(defaultValue = "MAP") String viewPath) {
		try {
			return fService.recordFacilityView(facilityId, viewPath)
					? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
		} catch (IllegalArgumentException e) {
			return ResponseEntity.badRequest().build();
		}
	}
	
}
