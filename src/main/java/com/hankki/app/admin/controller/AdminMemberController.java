package com.hankki.app.admin.controller;

import java.util.List;

import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hankki.app.admin.model.AdminMemberBlockRequest;
import com.hankki.app.admin.model.AdminMemberDto;
import com.hankki.app.admin.model.AdminMemberSearchRequest;
import com.hankki.app.admin.service.AdminMemberService;
import com.hankki.app.admin.support.AdminSessions;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class AdminMemberController {

	private final AdminMemberService memberService;
	
	@GetMapping(value = "/admin/member/list")
	public String list(@ModelAttribute("search") AdminMemberSearchRequest search, Model model) {
		
		List<AdminMemberDto> list = memberService.findList(search);
		
		model.addAttribute("list", list);

		long total = memberService.countList(search);
		model.addAttribute("total", total);
		model.addAttribute("totalPages", search.totalPages(total));
		model.addAttribute("stats", memberService.findStats());
		
		return "admin/member/list";
	}
	
	@GetMapping(value = "/admin/member/view")
	public String view(@RequestParam("memberId") Long memberId,Model model) {
		
		AdminMemberDto dto = memberService.findById(memberId);
		
		if(dto == null) {
			return "redirect:/admin/member/list";
		}
		
		model.addAttribute("dto", dto);
		model.addAttribute("blockHistory", memberService.findBlockHistory(memberId));

		return "admin/member/view";
	}
	
	@PostMapping(value = "/admin/member/block")
	public String block(AdminMemberBlockRequest request, HttpSession session, RedirectAttributes rttr) {

		//처리자는 폼 값이 아니라 항상 세션에서 (폼에 adminMemberId를 넣어 보내도 덮어씀)
		request.setAdminMemberId(AdminSessions.memberId(session));

		try {
			if (memberService.block(request)) {
				rttr.addFlashAttribute("message", "회원을 차단했습니다.");
			} else {
				rttr.addFlashAttribute("message", "차단할 수 없는 상태입니다. (이미 차단됐거나 탈퇴한 회원)");				
			}
		} catch (IllegalArgumentException e) {
			rttr.addFlashAttribute("message", e.getMessage());
		}
		
		rttr.addAttribute("memberId", request.getMemberId());
		
		return "redirect:/admin/member/view";
		
	}
	
	@PostMapping(value = "/admin/member/unblock")
	public String unblock(@RequestParam("memberId") Long memberId,
			@RequestParam(value = "unblockReason", required = false) String unblockReason,
			HttpSession session, RedirectAttributes rttr) {

		AdminMemberBlockRequest request = new AdminMemberBlockRequest();
		request.setMemberId(memberId);
		request.setUnblockReason(unblockReason);
		request.setAdminMemberId(AdminSessions.memberId(session));

		try {
			if (memberService.unblock(request)) {
				rttr.addFlashAttribute("message", "차단을 해제했습니다.");
			} else {
				rttr.addFlashAttribute("message", "해제할 수 없는 상태입니다. (차단된 회원이 아님)");
			}
		} catch (IllegalArgumentException e) {
			rttr.addFlashAttribute("message", e.getMessage());
		}
		
		rttr.addAttribute("memberId", memberId);
		
		return "redirect:/admin/member/view";
		
	}

	//선택한 회원 일괄 차단
	@PostMapping(value = "/admin/member/block-batch")
	public String blockBatch(@RequestParam(value = "memberIds", required = false) List<Long> memberIds,
			@RequestParam(value = "blockReason", required = false) String blockReason,
			HttpSession session, RedirectAttributes rttr) {

		try {
			int changed = memberService.blockBatch(memberIds, blockReason, AdminSessions.memberId(session));
			rttr.addFlashAttribute("message", changed + "명을 차단했습니다.");
		} catch (IllegalArgumentException e) {
			rttr.addFlashAttribute("message", e.getMessage());
		}

		return "redirect:/admin/member/list";
	}

	//선택한 회원 일괄 해제
	@PostMapping(value = "/admin/member/unblock-batch")
	public String unblockBatch(@RequestParam(value = "memberIds", required = false) List<Long> memberIds,
			@RequestParam(value = "unblockReason", required = false) String unblockReason,
			HttpSession session, RedirectAttributes rttr) {

		try {
			int changed = memberService.unblockBatch(memberIds, unblockReason, AdminSessions.memberId(session));
			rttr.addFlashAttribute("message", changed + "명의 차단을 해제했습니다.");
		} catch (IllegalArgumentException e) {
			rttr.addFlashAttribute("message", e.getMessage());
		}

		return "redirect:/admin/member/list";
	}

}
