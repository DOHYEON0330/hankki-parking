package com.hankki.app.restaurant.controller;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.support.RequestContextUtils;

import com.hankki.app.auth.model.AuthDto;
import com.hankki.app.restaurant.model.RestaurantMenuDto;
import com.hankki.app.restaurant.model.RestaurantMenuForm;
import com.hankki.app.restaurant.model.RestaurantOwnerDto;
import com.hankki.app.restaurant.service.RestaurantMenuService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/business/restaurant")
@RequiredArgsConstructor
public class RestaurantMenuController {	// 내 식당 > 메뉴 관리 (F-27-02). 식당은 요청 값이 아니라 세션의 회원 번호로만 정한다

	private static final String MENUS = "/business/restaurant/menus";

	private final RestaurantMenuService menuService;

	@GetMapping({ "", "/" })
	public String home() {	// 내 식당 홈이 생기기 전까지는 메뉴 관리로 보낸다
		return "redirect:" + MENUS;
	}

	@GetMapping("/menus")
	public String menus(@RequestParam(required = false) Long edit, HttpSession session, Model model, RedirectAttributes redirect) {
		Long memberId = memberId(session);
		if (memberId == null) return login(redirect);
		RestaurantOwnerDto owner = owner(memberId);

		model.addAttribute("fdto", owner);	// 사이드바(business/inc/sidebar.jsp)가 읽는 이름
		model.addAttribute("bizMenu", "menus");
		model.addAttribute("menuList", menuService.menus(owner));
		if (edit != null) {
			RestaurantMenuDto editing = menuService.menu(owner, edit);
			if (editing == null) {
				redirect.addFlashAttribute("flash", "이미 삭제했거나 없는 메뉴예요.");
				return "redirect:" + MENUS;
			}
			model.addAttribute("editing", editing);
		}
		return "business/restaurant/menus";
	}

	@PostMapping("/menus")
	public String create(RestaurantMenuForm form, HttpSession session, RedirectAttributes redirect) {
		Long memberId = memberId(session);
		if (memberId == null) return login(redirect);
		try {
			menuService.create(owner(memberId), form);
			redirect.addFlashAttribute("flash", "메뉴를 등록했어요.");
		} catch (IllegalArgumentException | IllegalStateException e) {
			keep(redirect, form, e);
		}
		return "redirect:" + MENUS;
	}

	@PostMapping("/menus/{menuId}/edit")
	public String update(@PathVariable Long menuId, RestaurantMenuForm form, HttpSession session, RedirectAttributes redirect) {
		Long memberId = memberId(session);
		if (memberId == null) return login(redirect);
		try {
			menuService.update(owner(memberId), menuId, form);
			redirect.addFlashAttribute("flash", "메뉴를 수정했어요.");
			return "redirect:" + MENUS;
		} catch (IllegalArgumentException e) {	// 입력 문제면 고치던 화면으로 돌아간다
			keep(redirect, form, e);
			redirect.addAttribute("edit", menuId);
		} catch (IllegalStateException e) {
			redirect.addFlashAttribute("flash", e.getMessage());
		}
		return "redirect:" + MENUS;
	}

	@PostMapping("/menus/{menuId}/delete")
	public String delete(@PathVariable Long menuId, HttpSession session, RedirectAttributes redirect) {
		Long memberId = memberId(session);
		if (memberId == null) return login(redirect);
		try {
			menuService.delete(owner(memberId), menuId);
			redirect.addFlashAttribute("flash", "메뉴를 삭제했어요.");
		} catch (IllegalStateException e) {
			redirect.addFlashAttribute("flash", e.getMessage());
		}
		return "redirect:" + MENUS;
	}

	@PostMapping("/menus/{menuId}/move")
	public String move(@PathVariable Long menuId, @RequestParam(defaultValue = "") String direction, HttpSession session, RedirectAttributes redirect) {
		Long memberId = memberId(session);
		if (memberId == null) return login(redirect);
		try {
			if (!menuService.move(owner(memberId), menuId, direction)) redirect.addFlashAttribute("flash", "더 옮길 수 없어요.");
		} catch (IllegalArgumentException | IllegalStateException e) {
			redirect.addFlashAttribute("flash", e.getMessage());
		}
		return "redirect:" + MENUS;
	}

	private RestaurantOwnerDto owner(Long memberId) {	// 음식점 업체로 승인되어 담당 식당이 있는 계정만
		RestaurantOwnerDto owner = menuService.findOwner(memberId);
		if (owner == null) throw new NotRestaurantOwner();
		return owner;
	}

	@ExceptionHandler(NotRestaurantOwner.class)	// 일반 회원 · 주차장 업체 · 권한이 회수된 계정은 지도로 돌려보낸다
	public String notOwner(HttpServletRequest request) {
		RequestContextUtils.getOutputFlashMap(request).put("flash", "음식점 업체로 승인된 계정만 내 식당을 관리할 수 있어요.");
		return "redirect:/map";
	}

	static class NotRestaurantOwner extends RuntimeException {
		private static final long serialVersionUID = 1L;
	}

	private static Long memberId(HttpSession session) {
		return (Long) session.getAttribute(AuthDto.SESSION_MEMBER_ID);
	}

	private static String login(RedirectAttributes redirect) {	// 로그인 뒤 메뉴 관리로 돌아온다
		redirect.addAttribute("back", MENUS);
		return "redirect:/auth/login";
	}

	private static void keep(RedirectAttributes redirect, RestaurantMenuForm form, RuntimeException e) {	// 잘못 입력한 값을 지우지 않고 돌려준다
		redirect.addFlashAttribute("menuError", e.getMessage());
		redirect.addFlashAttribute("form", form);
	}

}
