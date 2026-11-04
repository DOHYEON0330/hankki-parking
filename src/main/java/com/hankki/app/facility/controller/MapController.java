package com.hankki.app.facility.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.hankki.app.facility.service.FacilityService;

import lombok.RequiredArgsConstructor;

import java.util.List;
import com.hankki.app.facility.model.FacilityDto;

@Controller
@RequiredArgsConstructor
public class MapController {

	private final FacilityService fService;
	
	@GetMapping({"/", "/index"})
	public String index(Model model) {
        model.addAttribute("activeMenu", "map");
	    List<FacilityDto> facilities = fService.findDemoFacilities();
	    model.addAttribute("facilities", facilities);

	    return "map/index";
	}
	
}

