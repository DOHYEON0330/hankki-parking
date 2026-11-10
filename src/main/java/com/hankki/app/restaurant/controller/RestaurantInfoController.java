package com.hankki.app.restaurant.controller;

import java.util.List;

import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hankki.app.restaurant.model.RestaurantInfoForm;
import com.hankki.app.restaurant.model.RestaurantOwnerDto;
import com.hankki.app.restaurant.model.RestaurantServiceDto;
import com.hankki.app.restaurant.service.RestaurantInfoService;
import com.hankki.app.restaurant.service.RestaurantOwnerService;

@Controller
@RequestMapping("/business/restaurant")
public class RestaurantInfoController extends RestaurantOwnerSupport {	// 내 식당 > 식당 정보 관리 (F-33-02)

	private static final String INFO = BASE + "/info";

	private final RestaurantInfoService infoService;

	public RestaurantInfoController(RestaurantOwnerService ownerService, RestaurantInfoService infoService) {
		super(ownerService);
		this.infoService = infoService;
	}

	@GetMapping("/info")
	public String info(HttpSession session, Model model) {
		RestaurantOwnerDto owner = page(session, model, "info");
		model.addAttribute("info", infoService.info(owner));
		model.addAttribute("hours", infoService.hours(owner));
		List<RestaurantServiceDto> services = infoService.services(owner);
		Object kept = model.asMap().get("form");	// 저장에 실패해 돌아왔으면 고르던 조건을 그대로 보여 준다
		if (kept instanceof RestaurantInfoForm && ((RestaurantInfoForm) kept).isServicesShown()) {
			List<Long> picked = ((RestaurantInfoForm) kept).getServices();
			for (RestaurantServiceDto s : services) s.setSelected(picked != null && picked.contains(s.getServiceId()));
		}
		model.addAttribute("services", services);
		return "business/restaurant/info";
	}

	@PostMapping("/info")
	public String save(RestaurantInfoForm form, HttpSession session, RedirectAttributes redirect) {
		RestaurantOwnerDto owner = owner(session);
		try {
			infoService.save(owner, form);
			redirect.addFlashAttribute("flash", "식당 정보를 저장했어요. 지도에도 바로 반영돼요.");
		} catch (IllegalArgumentException | IllegalStateException e) {
			redirect.addFlashAttribute("infoError", e.getMessage());
			redirect.addFlashAttribute("form", form);	// 고치던 값을 지우지 않는다
		}
		return "redirect:" + INFO;
	}

}
