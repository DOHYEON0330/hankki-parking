package com.hankki.app.map.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.hankki.app.facility.model.FacilityDto;
import com.hankki.app.facility.service.FacilityService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class MapController {

	private final FacilityService fService;
	
	@GetMapping(value = { "/", "/map", "/index" })
	public String index(Model model) {

		String time = fService.test();

		model.addAttribute("time", time);
		
		return "map/index";
	}

	@GetMapping("/map/facilities")	// 지도 화면이 부르는 주소. 시설 목록을 JSON으로 돌려준다
	@ResponseBody
	public List<FacilityDto> facilities() {
		return fService.findFacilities();
	}
	
}
