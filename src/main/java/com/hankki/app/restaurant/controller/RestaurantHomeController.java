package com.hankki.app.restaurant.controller;

import java.time.LocalDate;
import java.util.List;

import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.hankki.app.facility.model.FacilityOpenAt;
import com.hankki.app.restaurant.model.RestaurantHoursDto;
import com.hankki.app.restaurant.model.RestaurantOwnerDto;
import com.hankki.app.restaurant.service.RestaurantHomeService;
import com.hankki.app.restaurant.service.RestaurantInfoService;
import com.hankki.app.restaurant.service.RestaurantOwnerService;
import com.hankki.app.restaurant.service.RestaurantReviewService;

@Controller
@RequestMapping("/business/restaurant")
public class RestaurantHomeController extends RestaurantOwnerSupport {	// 내 식당 홈과 다른 기능으로 이어지는 메뉴

	private final RestaurantHomeService homeService;
	private final RestaurantInfoService infoService;
	private final RestaurantReviewService reviewService;

	public RestaurantHomeController(RestaurantOwnerService ownerService, RestaurantHomeService homeService,
			RestaurantInfoService infoService, RestaurantReviewService reviewService) {
		super(ownerService);
		this.homeService = homeService;
		this.infoService = infoService;
		this.reviewService = reviewService;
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
		model.addAttribute("todayText", LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy년 M월 d일 EEEE", java.util.Locale.KOREAN)));
		return "business/restaurant/dashboard";
	}

	@GetMapping("/photos")	// 사진 저장 테이블이 정해질 때까지 현재 상태와 안내만 보여 준다
	public String photos(HttpSession session, Model model) {
		page(session, model, "photos");
		return "business/restaurant/photos";
	}

	@GetMapping("/chat/room")	// 그룹톡은 지도의 내 식당 상세에서 연다 (그룹톡 담당 기능을 그대로 쓴다)
	public String chat(HttpSession session) {
		RestaurantOwnerDto owner = owner(session);
		return "redirect:/map?place=R-" + owner.getFacilityId();
	}

	@GetMapping("/inquiry/list")	// 건의는 팀 건의게시판에 함께 등록된다 (F-28-06)
	public String inquiry(HttpSession session) {
		owner(session);
		return "redirect:/inquiry/list";
	}

}
