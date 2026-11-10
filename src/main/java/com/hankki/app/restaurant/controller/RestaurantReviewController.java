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

import com.hankki.app.restaurant.model.RestaurantOwnerDto;
import com.hankki.app.restaurant.service.RestaurantOwnerService;
import com.hankki.app.restaurant.service.RestaurantReviewService;

@Controller
@RequestMapping("/business/restaurant/reviews")
public class RestaurantReviewController extends RestaurantOwnerSupport {	// 내 식당 > 리뷰 · 요청 (F-26-05)

	private static final String REVIEWS = BASE + "/reviews";

	private final RestaurantReviewService reviewService;

	public RestaurantReviewController(RestaurantOwnerService ownerService, RestaurantReviewService reviewService) {
		super(ownerService);
		this.reviewService = reviewService;
	}

	@GetMapping("")
	public String reviews(@RequestParam(defaultValue = "all") String tab, @RequestParam(required = false) String show,
			@RequestParam(required = false) String status, HttpSession session, Model model) {
		RestaurantOwnerDto owner = page(session, model, "reviews");
		boolean requestTab = "req".equals(tab);
		model.addAttribute("tab", requestTab ? "req" : "all");
		model.addAttribute("stats", reviewService.stats(owner));
		model.addAttribute("requestTypes", RestaurantReviewService.TYPES);
		model.addAttribute("shows", RestaurantReviewService.SHOWS);	// 요약 카드 · 거르기 단추
		model.addAttribute("statuses", RestaurantReviewService.STATUSES);
		if (requestTab) {
			model.addAttribute("status", RestaurantReviewService.status(status));
			model.addAttribute("requestList", reviewService.requests(owner, status));
		} else {
			model.addAttribute("show", RestaurantReviewService.show(show));
			model.addAttribute("reviewList", reviewService.reviews(owner, show, 100));
		}
		return "business/restaurant/reviews";
	}

	@PostMapping("/{reviewId}/request")
	public String request(@PathVariable Long reviewId, @RequestParam(defaultValue = "") String requestType,
			@RequestParam(defaultValue = "") String reason, HttpSession session, RedirectAttributes redirect) {
		RestaurantOwnerDto owner = owner(session);
		try {
			reviewService.request(owner, reviewId, requestType, reason);
			redirect.addFlashAttribute("flash", "관리자에게 요청을 보냈어요. 처리 결과는 '내 요청'에서 볼 수 있어요.");
			return "redirect:" + REVIEWS + "?tab=req";
		} catch (IllegalArgumentException | IllegalStateException e) {
			redirect.addFlashAttribute("flash", e.getMessage());
			redirect.addFlashAttribute("openReview", reviewId);	// 쓰던 요청 칸을 다시 연다
			redirect.addFlashAttribute("reason", reason);
		}
		return "redirect:" + REVIEWS;
	}

}
