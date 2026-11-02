package com.hankki.app.admin.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;

import com.hankki.app.admin.model.AdminMemberDto;
import com.hankki.app.admin.model.AdminMemberSearchRequest;
import com.hankki.app.admin.service.AdminMemberService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class AdminMemberController {

	private final AdminMemberService memberService;
	
	@GetMapping(value = "/admin/member/list")
	public String list(@ModelAttribute("search") AdminMemberSearchRequest search, Model model) {
		
		List<AdminMemberDto> list = memberService.findList(search);
		
		model.addAttribute("list", list);
		
		return "admin/member/list";
	}
	
	@GetMapping(value = "/admin/member/view")
	public String view(@RequestParam("memberId") Long memberId,Model model) {
		
		AdminMemberDto dto = memberService.findById(memberId);
		
		if(dto == null) {
			return "redirect:/admin/member/list";
		}
		
		model.addAttribute("dto", dto);

		return "admin/member/view";
	}
	
}
