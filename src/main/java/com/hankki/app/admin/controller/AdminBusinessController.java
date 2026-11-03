package com.hankki.app.admin.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hankki.app.admin.model.AdminBusinessApplicationDto;
import com.hankki.app.admin.model.AdminBusinessManagerDto;
import com.hankki.app.admin.model.AdminBusinessManagerSearchRequest;
import com.hankki.app.admin.model.AdminBusinessReviewRequest;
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
	
	@GetMapping(value = "/admin/business/application/view")
	public String applicationView(@RequestParam("applicationId") Long applicationId, Model model) {

		AdminBusinessApplicationDto dto = businessService.findById(applicationId);

		if (dto == null) {
			return "redirect:/admin/business/application/list";
		}

		model.addAttribute("dto", dto);

		return "admin/business/application-view";
	}
	
	@PostMapping(value = "/admin/business/application/reject")
	public String reject(AdminBusinessReviewRequest request, RedirectAttributes rttr) {

		try {
			if (businessService.reject(request)) {
				rttr.addFlashAttribute("message", "신청을 반려했습니다.");
			} else {
				rttr.addFlashAttribute("message", "반려할 수 없는 상태입니다. (이미 처리된 신청)");
			}
		} catch (IllegalArgumentException e) {
			rttr.addFlashAttribute("message", e.getMessage());
		}

		rttr.addAttribute("applicationId", request.getApplicationId());

		return "redirect:/admin/business/application/view";
	}
	
	@GetMapping(value = "/admin/business/manager/list")
	public String managerList(@ModelAttribute("search") AdminBusinessManagerSearchRequest search, Model model) {

		List<AdminBusinessManagerDto> list = businessService.findManagerList(search);

		model.addAttribute("list", list);

		return "admin/business/manager-list";
	}
	
}
