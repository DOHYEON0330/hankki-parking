package com.hankki.app.auth.controller;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;	// @Controller가 어디에 있는지 알려 주는 줄
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hankki.app.auth.model.AuthDto;
import com.hankki.app.member.model.MemberDto;
import com.hankki.app.member.service.MemberService;

import lombok.RequiredArgsConstructor;

@Controller											// 주소 요청을 받는 클래스라는 표시
@RequestMapping("/auth")							// 이 클래스의 주소는 모두 /auth로 시작한다.
@RequiredArgsConstructor
public class AuthController {

	private final MemberService memberService;		// 회원 조회와 비밀번호 대조를 맡긴다

	@GetMapping("/login")	// GET /auth/login 요청이 오면 아래 메서드를 실행한다
	public String login(@RequestParam(required = false) String blocked, HttpSession session) {	// 로그인 화면을 보여줄 메서드

		if (session.getAttribute(AuthDto.SESSION_MEMBER_ID) != null && !"1".equals(blocked)) {
			return "redirect:/map";	// 이미 로그인했으면 메인으로 보낸다 (차단 안내를 보여 줄 때는 제외)
		}
		return "auth/login";	// 보여줄 화면 이름을 돌려준다

	}

	@PostMapping("/login")	// POST /auth/login 요청이 오면 아래 메서드를 실행한다 (F-02-02)
	public String login(@RequestParam(defaultValue = "") String id,
						@RequestParam(defaultValue = "") String pw,
						@RequestParam(defaultValue = "") String back,
						HttpServletRequest request,
						RedirectAttributes redirect) {

		MemberDto member = memberService.authenticate(id, pw);
		if (member == null) {	// 아이디와 비밀번호 중 무엇이 틀렸는지 알려 주지 않는다
			return loginError("fail", back, redirect);
		}
		if ("Y".equals(member.getWithdrawnFlag())) {	// 탈퇴 회원은 비밀번호가 맞아도 거부한다
			return loginError("left", back, redirect);
		}

		HttpSession session = request.getSession();
		request.changeSessionId();	// 로그인 전 세션 번호를 계속 쓰지 않게 바꾼다
		session.setAttribute(AuthDto.SESSION_MEMBER_ID, member.getMemberId());
		session.setAttribute(AuthDto.SESSION_AUTH, AuthDto.from(member));

		if ("Y".equals(member.getBlockedFlag())) {	// 차단 회원은 로그인되지만 이용 범위를 안내한다
			return "redirect:/auth/login?blocked=1";
		}
		return "redirect:" + safeBack(back, request.getContextPath());
	}

	@RequestMapping("/logout")	// 로그아웃 (F-02-03). 화면의 링크(GET)와 폼(POST)을 모두 받는다
	public String logout(HttpSession session, RedirectAttributes redirect) {
		session.invalidate();
		redirect.addFlashAttribute("flash", "로그아웃했어요.");
		return "redirect:/map";
	}

	private String loginError(String error, String back, RedirectAttributes redirect) {
		redirect.addAttribute("error", error);
		if (!back.isEmpty()) redirect.addAttribute("back", back);
		return "redirect:/auth/login";
	}

	private String safeBack(String back, String contextPath) {	// 다른 사이트로 보내는 주소는 쓰지 않는다
		String path = back.startsWith(contextPath + "/") ? back.substring(contextPath.length()) : back;
		boolean inside = path.startsWith("/") && !path.startsWith("//")
				&& path.indexOf('\\') < 0 && path.indexOf('\r') < 0 && path.indexOf('\n') < 0 && path.indexOf('{') < 0;
		return inside ? path : "/map";
	}

}
