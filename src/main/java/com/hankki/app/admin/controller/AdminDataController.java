package com.hankki.app.admin.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.hankki.app.admin.service.AdminDataService;

import lombok.RequiredArgsConstructor;

//데이터 수집 관리 (TestMain admin/api/list.jsp)
//수집 실행 기록 표와 수집 프로그램이 없어 출처 카드(현재 DB 건수)만 보여 준다. 수집 이력 · 오류 · 중복 의심 탭은 2026-11-10에 뺐다
@Controller
@RequiredArgsConstructor
public class AdminDataController {

	private final AdminDataService dataService;

	@GetMapping(value = "/admin/data/list")
	public String list(Model model) {

		model.addAttribute("sources", dataService.findSources());

		return "admin/data/list";
	}

}
