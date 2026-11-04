package com.hankki.app.guide.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller		// 주소 요청을 받는 클래스라는 표시
public class GuideController {
	@GetMapping("/guide")
	public String guide() {		// 이용 안내 화면을 보여줄 메서드
		return "guide/guide";	// 보여줄 화면 이름을 돌려준다
	}

}