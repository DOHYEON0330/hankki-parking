package com.hankki.app.inquiry.controller;

import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hankki.app.auth.model.AuthDto;
import com.hankki.app.common.model.PageResult;
import com.hankki.app.inquiry.model.InquiryWriteRequest;
import com.hankki.app.inquiry.model.UserInquiryDto;
import com.hankki.app.inquiry.service.UserInquiryService;
import com.hankki.app.member.model.MemberDto;
import com.hankki.app.member.service.MemberService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/inquiry")
@RequiredArgsConstructor
public class InquiryController {

	private static final long ROLE_ADMIN = 4L;	// 서비스 관리자 역할 번호

	private final UserInquiryService userInquiryService;
	private final MemberService memberService;

	@GetMapping("/list")
	public String list(@RequestParam(defaultValue = "1") int page, Model model) {
		PageResult<UserInquiryDto> result = userInquiryService.findInquiries(page);
		model.addAttribute("list", result.getList());	// 비공개 건의의 제목은 화면에서 가린다
		model.addAttribute("pager", result);
		return "inquiry/list";
	}

	@GetMapping("/view")
	public String view(@RequestParam Long inquiryId, HttpSession session, Model model) {
		UserInquiryDto inquiry = userInquiryService.findInquiry(inquiryId);
		Long memberId = (Long) session.getAttribute(AuthDto.SESSION_MEMBER_ID);
		model.addAttribute("dto", inquiry);
		model.addAttribute("canSee", inquiry != null && canSee(inquiry, memberId));
		return "inquiry/view";
	}

	private boolean canSee(UserInquiryDto inquiry, Long memberId) {	// 비공개 건의는 작성자와 서비스 관리자만 (F-27-06)
		if (inquiry.isOpen()) return true;
		if (memberId == null) return false;
		if (memberId.equals(inquiry.getMemberId())) return true;
		MemberDto member = memberService.findById(memberId);		// 세션 값이 아니라 현재 역할로 확인한다
		return member != null && !"Y".equals(member.getWithdrawnFlag())
				&& member.getRoleId() != null && member.getRoleId() == ROLE_ADMIN;
	}

	@GetMapping("/write")
	public String writeForm(HttpSession session, RedirectAttributes redirect) {
		if (session.getAttribute(AuthDto.SESSION_MEMBER_ID) == null) {
			redirect.addAttribute("back", "/inquiry/write");
			return "redirect:/auth/login";
		}
		return "inquiry/write";
	}

	@PostMapping("/write")
	public String write(InquiryWriteRequest request, HttpSession session, Model model, RedirectAttributes redirect) {
		Long memberId = (Long) session.getAttribute(AuthDto.SESSION_MEMBER_ID);
		if (memberId == null) {
			redirect.addAttribute("back", "/inquiry/write");
			return "redirect:/auth/login";
		}
		try {
			Long inquiryId = userInquiryService.createInquiry(memberId, request);
			redirect.addAttribute("inquiryId", inquiryId);
			redirect.addFlashAttribute("flash", "건의를 등록했어요.");
			return "redirect:/inquiry/view";
		} catch (IllegalArgumentException e) {
			model.addAttribute("errorMessage", e.getMessage());
			return "inquiry/write";
		}
	}

	@GetMapping("/edit")
	public String editForm(@RequestParam Long inquiryId, HttpSession session, Model model, RedirectAttributes redirect) {
		Long memberId = (Long) session.getAttribute(AuthDto.SESSION_MEMBER_ID);
		if (memberId == null) return loginFirst("/inquiry/edit?inquiryId=" + inquiryId, redirect);

		UserInquiryDto inquiry = userInquiryService.findEditableInquiry(inquiryId, memberId);	// 작성자 본인인지 서버에서 확인한다 (F-27-06)
		if (inquiry == null) return backToList("수정할 수 없는 건의예요.", redirect);

		model.addAttribute("dto", inquiry);
		return "inquiry/write";
	}

	@PostMapping("/edit")
	public String edit(@RequestParam Long inquiryId, InquiryWriteRequest request, HttpSession session, Model model, RedirectAttributes redirect) {
		Long memberId = (Long) session.getAttribute(AuthDto.SESSION_MEMBER_ID);
		if (memberId == null) return loginFirst("/inquiry/edit?inquiryId=" + inquiryId, redirect);

		UserInquiryDto inquiry = userInquiryService.findEditableInquiry(inquiryId, memberId);
		if (inquiry == null) return backToList("수정할 수 없는 건의예요.", redirect);

		try {
			if (!userInquiryService.updateInquiry(memberId, inquiryId, request)) return backToList("수정할 수 없는 건의예요.", redirect);
		} catch (IllegalArgumentException e) {
			inquiry.setTitle(request.getTitle());		// 입력한 값을 그대로 보여 주고 안내한다
			inquiry.setContent(request.getContent());
			inquiry.setPublicFlag(request.isOpen() ? "Y" : "N");
			model.addAttribute("dto", inquiry);
			model.addAttribute("errorMessage", e.getMessage());
			return "inquiry/write";
		}
		redirect.addAttribute("inquiryId", inquiryId);
		redirect.addFlashAttribute("flash", "건의를 수정했어요.");
		return "redirect:/inquiry/view";
	}

	@PostMapping("/delete")
	public String delete(@RequestParam Long inquiryId, HttpSession session, RedirectAttributes redirect) {
		Long memberId = (Long) session.getAttribute(AuthDto.SESSION_MEMBER_ID);
		if (memberId == null) return loginFirst("/inquiry/view?inquiryId=" + inquiryId, redirect);

		boolean deleted = userInquiryService.deleteInquiry(memberId, inquiryId);
		return backToList(deleted ? "건의를 삭제했어요." : "삭제할 수 없는 건의예요.", redirect);
	}

	private String loginFirst(String back, RedirectAttributes redirect) {	// 로그인한 뒤 돌아올 주소를 함께 넘긴다
		redirect.addAttribute("back", back);
		return "redirect:/auth/login";
	}

	private String backToList(String message, RedirectAttributes redirect) {
		redirect.addFlashAttribute("flash", message);
		return "redirect:/inquiry/list";
	}

}
