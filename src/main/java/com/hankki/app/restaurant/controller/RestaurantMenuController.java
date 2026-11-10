package com.hankki.app.restaurant.controller;

import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hankki.app.restaurant.model.RestaurantMenuDto;
import com.hankki.app.restaurant.model.RestaurantMenuForm;
import com.hankki.app.restaurant.model.RestaurantOwnerDto;
import com.hankki.app.restaurant.service.RestaurantMenuService;
import com.hankki.app.restaurant.service.RestaurantOwnerService;

@Controller
@RequestMapping("/business/restaurant")
public class RestaurantMenuController extends RestaurantOwnerSupport {	// 내 식당 > 메뉴 관리 (F-27-02)

	private static final String MENUS = BASE + "/menus";

	private final RestaurantMenuService menuService;

	public RestaurantMenuController(RestaurantOwnerService ownerService, RestaurantMenuService menuService) {
		super(ownerService);
		this.menuService = menuService;
	}

	@GetMapping("/menus")
	public String menus(@RequestParam(required = false) Long edit, HttpSession session, Model model, RedirectAttributes redirect) {
		RestaurantOwnerDto owner = page(session, model, "menus");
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
		RestaurantOwnerDto owner = owner(session);
		try {
			menuService.create(owner, form);
			redirect.addFlashAttribute("flash", "메뉴를 등록했어요.");
		} catch (IllegalArgumentException | IllegalStateException e) {
			keep(redirect, form, e);
		}
		return "redirect:" + MENUS;
	}

	@PostMapping("/menus/{menuId}/edit")
	public String update(@PathVariable Long menuId, RestaurantMenuForm form, HttpSession session, RedirectAttributes redirect) {
		RestaurantOwnerDto owner = owner(session);
		try {
			menuService.update(owner, menuId, form);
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
		RestaurantOwnerDto owner = owner(session);
		try {
			menuService.delete(owner, menuId);
			redirect.addFlashAttribute("flash", "메뉴를 삭제했어요.");
		} catch (IllegalStateException e) {
			redirect.addFlashAttribute("flash", e.getMessage());
		}
		return "redirect:" + MENUS;
	}

	@PostMapping("/menus/{menuId}/move")
	public String move(@PathVariable Long menuId, @RequestParam(defaultValue = "") String direction, HttpSession session, RedirectAttributes redirect) {
		RestaurantOwnerDto owner = owner(session);
		try {
			if (!menuService.move(owner, menuId, direction)) redirect.addFlashAttribute("flash", "더 옮길 수 없어요.");
		} catch (IllegalArgumentException | IllegalStateException e) {
			redirect.addFlashAttribute("flash", e.getMessage());
		}
		return "redirect:" + MENUS;
	}

	private static void keep(RedirectAttributes redirect, RestaurantMenuForm form, RuntimeException e) {	// 잘못 입력한 값을 지우지 않고 돌려준다
		redirect.addFlashAttribute("menuError", form.getPhoto() != null && !form.getPhoto().isEmpty()
				? e.getMessage() + " 사진은 다시 골라 주세요." : e.getMessage());	// 보안상 파일 칸은 되돌려 줄 수 없다
		form.setPhoto(null);	// 업로드 파일은 세션(플래시)에 담지 않는다
		redirect.addFlashAttribute("form", form);
	}

}
