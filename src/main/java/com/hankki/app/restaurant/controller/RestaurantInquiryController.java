package com.hankki.app.restaurant.controller;

import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hankki.app.inquiry.model.InquiryWriteRequest;
import com.hankki.app.inquiry.service.UserInquiryService;
import com.hankki.app.restaurant.mapper.RestaurantInquiryMapper;
import com.hankki.app.restaurant.model.RestaurantOwnerDto;
import com.hankki.app.restaurant.service.RestaurantOwnerService;

@Controller
@RequestMapping("/business/restaurant")
public class RestaurantInquiryController extends RestaurantOwnerSupport {	// 내 식당 > 건의 (시안 food/suggest.do, F-28-06)

	private static final String INQUIRY = BASE + "/inquiry/list";
	private static final int RECENT = 20;	// 더 오래된 건의는 건의게시판에서 본다

	private final UserInquiryService inquiryService;	// 검사 · 저장은 팀 건의게시판과 같은 처리를 쓴다
	private final RestaurantInquiryMapper mapper;

	public RestaurantInquiryController(RestaurantOwnerService ownerService, UserInquiryService inquiryService, RestaurantInquiryMapper mapper) {
		super(ownerService);
		this.inquiryService = inquiryService;
		this.mapper = mapper;
	}

	@GetMapping({ "/inquiry/list", "/inquiry" })	// 저장 중 로그인이 풀리면 /inquiry로 돌아온다 (backPath)
	public String list(HttpSession session, Model model) {
		RestaurantOwnerDto owner = page(session, model, "inquiry");
		model.addAttribute("mine", mapper.findMine(owner.getMemberId(), RECENT));
		return "business/restaurant/inquiry";
	}

	@PostMapping("/inquiry")
	public String write(InquiryWriteRequest request, HttpSession session, RedirectAttributes redirect) {
		RestaurantOwnerDto owner = owner(session);
		try {
			inquiryService.createInquiry(owner.getMemberId(), request);
			redirect.addFlashAttribute("flash", "건의를 등록했어요. 답변이 달리면 여기에서 볼 수 있어요.");
		} catch (IllegalArgumentException e) {
			redirect.addFlashAttribute("inquiryError", e.getMessage());
			redirect.addFlashAttribute("form", request);	// 쓰던 글을 지우지 않는다
		}
		return "redirect:" + INQUIRY;
	}

}
