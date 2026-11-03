package com.hankki.app.map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.hankki.app.facility.service.FacilityService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class MapController {

	private final FacilityService fService;
	
	@GetMapping(value = {"/", "/index"})
	public String index(Model model) {

		String time = fService.test();

		model.addAttribute("time", time);
		
		return "map/index";
	}
	
}
