package com.hankki.app.restaurant.controller;

import java.time.LocalDate;
import java.util.List;

import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hankki.app.facility.model.FacilityDto;
import com.hankki.app.facility.model.FacilityOpenAt;
import com.hankki.app.restaurant.model.RestaurantHoursDto;
import com.hankki.app.restaurant.model.RestaurantOwnerDto;
import com.hankki.app.restaurant.service.RestaurantHomeService;
import com.hankki.app.restaurant.service.RestaurantInfoService;
import com.hankki.app.restaurant.service.RestaurantLiveService;
import com.hankki.app.restaurant.service.RestaurantOwnerService;
import com.hankki.app.restaurant.service.RestaurantReviewService;

@Controller
@RequestMapping("/business/restaurant")
public class RestaurantHomeController extends RestaurantOwnerSupport {	// 내 식당 홈과 다른 기능으로 이어지는 메뉴

	private final RestaurantHomeService homeService;
	private final RestaurantInfoService infoService;
	private final RestaurantReviewService reviewService;
	private final RestaurantLiveService liveService;
	private static final ObjectMapper JSON = new ObjectMapper();

	public RestaurantHomeController(RestaurantOwnerService ownerService, RestaurantHomeService homeService,
			RestaurantInfoService infoService, RestaurantReviewService reviewService, RestaurantLiveService liveService) {
		super(ownerService);
		this.homeService = homeService;
		this.infoService = infoService;
		this.reviewService = reviewService;
		this.liveService = liveService;
	}

	@GetMapping({ "", "/" })
	public String root() {
		return "redirect:" + BASE + "/dashboard";
	}

	@GetMapping("/dashboard")
	public String dashboard(HttpSession session, Model model) {
		RestaurantOwnerDto owner = page(session, model, "dashboard");
		List<RestaurantHoursDto> hours = infoService.hours(owner);
		model.addAttribute("home", homeService.summary(owner));
		model.addAttribute("viewPaths", homeService.viewPaths(owner));
		model.addAttribute("todayHours", RestaurantHomeService.todayHours(hours, LocalDate.now()));
		model.addAttribute("openNow", RestaurantHomeService.openNow(owner.getOperationStatus(), hours, new FacilityOpenAt()));	// 지도와 같은 기준
		model.addAttribute("recentReviews", reviewService.reviews(owner, 3));
		FacilityDto now = liveService.now(owner);	// 지도와 같은 최근 20분 회원 제보 · 좌표
		model.addAttribute("liveNow", now);	// "now"는 공통 머리말이 현재 시각으로 쓴다
		model.addAttribute("nearParking", liveService.nearParking(now));
		model.addAttribute("recentChat", liveService.recentChat(owner));
		model.addAttribute("hourlyJson", json(liveService.hourly(owner)));
		model.addAttribute("todayText", LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy년 M월 d일 EEEE", java.util.Locale.KOREAN)));
		return "business/restaurant/dashboard";
	}

	private static String json(Object value) {
		try { return JSON.writeValueAsString(value); } catch (JsonProcessingException e) { return "{}"; }
	}

}
