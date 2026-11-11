package com.hankki.app.restaurant.controller;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.FlashMap;
import org.springframework.web.servlet.support.RequestContextUtils;

import com.hankki.app.auth.model.AuthDto;
import com.hankki.app.restaurant.model.RestaurantOwnerDto;
import com.hankki.app.restaurant.service.RestaurantOwnerService;

/**
 * 음식점 업체 화면(/business/restaurant/**) 공통.
 * 식당은 요청 값이 아니라 세션의 회원 번호로만 정하고, 로그인 · 권한 문제는 여기서 한 번에 안내한다.
 */
public abstract class RestaurantOwnerSupport {

	protected static final String BASE = "/business/restaurant";

	private final RestaurantOwnerService ownerService;

	protected RestaurantOwnerSupport(RestaurantOwnerService ownerService) {
		this.ownerService = ownerService;
	}

	/** 담당 식당. 로그인 전이면 로그인으로, 음식점 업체가 아니면 지도로 보낸다 (예외 처리기). */
	protected RestaurantOwnerDto owner(HttpSession session) {
		Long memberId = (Long) session.getAttribute(AuthDto.SESSION_MEMBER_ID);
		if (memberId == null) throw new LoginRequired();
		RestaurantOwnerDto owner = ownerService.findOwner(memberId);
		if (owner == null) throw new NotRestaurantOwner();
		return owner;
	}

	/** 사이드바(business/inc/sidebar.jsp)가 읽는 값과 지금 메뉴 */
	protected RestaurantOwnerDto page(HttpSession session, Model model, String bizMenu) {
		RestaurantOwnerDto owner = owner(session);
		model.addAttribute("fdto", owner);
		model.addAttribute("bizMenu", bizMenu);
		return owner;
	}

	@ExceptionHandler(LoginRequired.class)	// 로그인 뒤 보던 화면으로 돌아온다. 저장 요청이었다면 그 기능의 목록 화면으로
	public String loginRequired(HttpServletRequest request) {
		return "redirect:/auth/login?back=" + java.net.URLEncoder.encode(backPath(request), java.nio.charset.StandardCharsets.UTF_8);
	}

	static String backPath(HttpServletRequest request) {
		String path = request.getRequestURI().substring(request.getContextPath().length());
		if (!path.startsWith(BASE + "/")) return BASE + "/dashboard";
		if ("GET".equals(request.getMethod())) return path;
		String section = path.substring(BASE.length() + 1).split("/")[0];	// menus, news, reviews, info …
		if (!section.matches("[a-z]+")) return BASE + "/dashboard";
		return BASE + ("news".equals(section) ? "/news/list" : "/" + section);
	}

	@ExceptionHandler(NotRestaurantOwner.class)	// 일반 회원 · 주차장 업체 · 권한이 회수된 계정
	public String notOwner(HttpServletRequest request) {
		FlashMap flash = RequestContextUtils.getOutputFlashMap(request);
		flash.put("flash", "음식점 업체로 승인된 계정만 내 식당을 관리할 수 있어요.");
		return "redirect:/map";
	}

	static class LoginRequired extends RuntimeException {
		private static final long serialVersionUID = 1L;
	}

	static class NotRestaurantOwner extends RuntimeException {
		private static final long serialVersionUID = 1L;
	}

}
