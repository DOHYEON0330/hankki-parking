package com.hankki.app.admin.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.hankki.app.admin.model.AdminBusinessApplicationDto;
import com.hankki.app.admin.model.AdminBusinessSearchRequest;
import com.hankki.app.admin.service.AdminBusinessService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class AdminBusinessController {

	private final AdminBusinessService businessService;
	
	@GetMapping(value = "/admin/business/application/list")
	public String applicationList(@ModelAttribute("search") AdminBusinessSearchRequest search, Model model) {
		
		List<AdminBusinessApplicationDto> list = businessService.findList(search);
		
		model.addAttribute("list", list);

		return "admin/business/application-list";
	}
	
}
