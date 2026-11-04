package com.hankki.app.admin.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.hankki.app.admin.service.AdminDataService;

import lombok.RequiredArgsConstructor;

//데이터 수집 관리 (TestMain admin/api/list.jsp)
//수집 이력 · 오류 · 신규 중복 의심은 수집 기능(external)과 기록 테이블이 정해지면 채움
@Controller
@RequiredArgsConstructor
public class AdminDataController {

	private final AdminDataService dataService;

	//?tab=log(수집 이력) · error(오류 · 정제 제외) · dup(신규 중복 의심)
	@GetMapping(value = "/admin/data/list")
	public String list(@RequestParam(value = "tab", defaultValue = "log") String tab, Model model) {

		model.addAttribute("sources", dataService.findSources());
		model.addAttribute("tab", tab);

		return "admin/data/list";
	}

}
