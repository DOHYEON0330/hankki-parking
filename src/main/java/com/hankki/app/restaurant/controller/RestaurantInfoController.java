package com.hankki.app.restaurant.controller;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hankki.app.restaurant.model.RestaurantHoursDto;
import com.hankki.app.restaurant.model.RestaurantInfoForm;
import com.hankki.app.restaurant.model.RestaurantOwnerDto;
import com.hankki.app.restaurant.model.RestaurantServiceDto;
import com.hankki.app.restaurant.service.RestaurantInfoService;
import com.hankki.app.restaurant.service.RestaurantOwnerService;

@Controller
@RequestMapping("/business/restaurant")
public class RestaurantInfoController extends RestaurantOwnerSupport {	// 내 식당 > 식당 정보 관리 (F-33-02)

	private static final String INFO = BASE + "/info";
	private static final ObjectMapper JSON = new ObjectMapper();

	private final RestaurantInfoService infoService;

	public RestaurantInfoController(RestaurantOwnerService ownerService, RestaurantInfoService infoService) {
		super(ownerService);
		this.infoService = infoService;
	}

	@GetMapping("/info")
	public String info(HttpSession session, Model model) {
		RestaurantOwnerDto owner = page(session, model, "info");
		model.addAttribute("info", infoService.info(owner));
		List<RestaurantHoursDto> hours = infoService.hours(owner);
		List<RestaurantServiceDto> services = infoService.services(owner);
		List<?> holidays = infoService.holidays(owner);
		Object kept = model.asMap().get("form");	// 저장에 실패해 돌아왔으면 고르던 값을 그대로 보여 준다
		List<Map<String, String>> days = new ArrayList<>();
		for (RestaurantHoursDto h : hours) days.add(day(h.getMode(), h.getStartTime(), h.getEndTime()));
		if (kept instanceof RestaurantInfoForm) {
			RestaurantInfoForm form = (RestaurantInfoForm) kept;
			if (form.isServicesShown()) {
				List<Long> picked = form.getServices();
				for (RestaurantServiceDto s : services) s.setSelected(picked != null && picked.contains(s.getServiceId()));
			}
			List<String> order = new ArrayList<>(RestaurantHoursDto.DAYS.keySet());
			for (RestaurantInfoForm.Hours in : form.getHours()) {
				int i = in == null ? -1 : order.indexOf(in.getDayType());
				if (i >= 0) days.set(i, day(in.getMode(), in.getOpen(), in.getClose()));
			}
			if (form.isSpecialsShown()) holidays = form.getSpecials();
		}
		model.addAttribute("hours", hours);
		model.addAttribute("hoursJson", json(days));
		model.addAttribute("holidaysJson", json(holidays));
		model.addAttribute("services", services);
		return "business/restaurant/info";
	}

	private static Map<String, String> day(String mode, String open, String close) {	// 운영시간 화면(restaurant-hours.js)이 읽는 하루 값
		Map<String, String> day = new LinkedHashMap<>();
		day.put("mode", mode == null ? "NONE" : mode);
		day.put("open", open == null ? "" : open);
		day.put("close", close == null ? "" : close);
		return day;
	}

	private static String json(Object value) {
		try { return JSON.writeValueAsString(value); } catch (JsonProcessingException e) { return "[]"; }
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
