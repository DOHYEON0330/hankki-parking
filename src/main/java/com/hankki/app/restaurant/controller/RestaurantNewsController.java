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

import com.hankki.app.restaurant.model.RestaurantNewsDto;
import com.hankki.app.restaurant.model.RestaurantNewsForm;
import com.hankki.app.restaurant.model.RestaurantOwnerDto;
import com.hankki.app.restaurant.service.RestaurantNewsService;
import com.hankki.app.restaurant.service.RestaurantOwnerService;

@Controller
@RequestMapping("/business/restaurant/news")
public class RestaurantNewsController extends RestaurantOwnerSupport {	// 내 식당 > 소식 관리 (F-27-01)

	private static final String LIST = BASE + "/news/list";

	private final RestaurantNewsService newsService;

	public RestaurantNewsController(RestaurantOwnerService ownerService, RestaurantNewsService newsService) {
		super(ownerService);
		this.newsService = newsService;
	}

	@GetMapping("/list")
	public String list(@RequestParam(required = false) Long edit, HttpSession session, Model model, RedirectAttributes redirect) {
		RestaurantOwnerDto owner = page(session, model, "news");
		model.addAttribute("newsList", newsService.news(owner));
		model.addAttribute("newsReady", newsService.ready());
		if (edit != null) {
			RestaurantNewsDto editing = newsService.one(owner, edit);
			if (editing == null) {
				redirect.addFlashAttribute("flash", "이미 삭제했거나 없는 소식이에요.");
				return "redirect:" + LIST;
			}
			model.addAttribute("editing", editing);
		}
		return "business/restaurant/news";
	}

	@PostMapping("")
	public String create(RestaurantNewsForm form, HttpSession session, RedirectAttributes redirect) {
		RestaurantOwnerDto owner = owner(session);
		try {
			newsService.create(owner, form);
			redirect.addFlashAttribute("flash", "소식을 올렸어요. 식당 상세에 바로 보여요.");
		} catch (IllegalArgumentException | IllegalStateException e) {
			keep(redirect, form, e);
		}
		return "redirect:" + LIST;
	}

	@PostMapping("/{newsId}/edit")
	public String update(@PathVariable Long newsId, RestaurantNewsForm form, HttpSession session, RedirectAttributes redirect) {
		RestaurantOwnerDto owner = owner(session);
		try {
			newsService.update(owner, newsId, form);
			redirect.addFlashAttribute("flash", "소식을 수정했어요.");
			return "redirect:" + LIST;
		} catch (IllegalArgumentException e) {
			keep(redirect, form, e);
			redirect.addAttribute("edit", newsId);
		} catch (IllegalStateException e) {
			redirect.addFlashAttribute("flash", e.getMessage());
		}
		return "redirect:" + LIST;
	}

	@PostMapping("/{newsId}/delete")
	public String delete(@PathVariable Long newsId, HttpSession session, RedirectAttributes redirect) {
		RestaurantOwnerDto owner = owner(session);
		try {
			newsService.delete(owner, newsId);
			redirect.addFlashAttribute("flash", "소식을 내렸어요.");
		} catch (IllegalStateException e) {
			redirect.addFlashAttribute("flash", e.getMessage());
		}
		return "redirect:" + LIST;
	}

	private static void keep(RedirectAttributes redirect, RestaurantNewsForm form, RuntimeException e) {
		redirect.addFlashAttribute("newsError", e.getMessage());
		redirect.addFlashAttribute("form", form);
	}

}
