package com.hankki.app.admin.controller;

import java.util.List;

import javax.servlet.http.HttpSession;

import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hankki.app.admin.model.AdminBusinessApplicationDto;
import com.hankki.app.admin.model.AdminBusinessManagerDto;
import com.hankki.app.admin.model.AdminBusinessManagerSearchRequest;
import com.hankki.app.admin.model.AdminBusinessReviewRequest;
import com.hankki.app.admin.model.AdminBusinessRevokeRequest;
import com.hankki.app.admin.model.AdminBusinessSearchRequest;
import com.hankki.app.admin.service.AdminBusinessService;
import com.hankki.app.admin.service.AdminFacilityService;
import com.hankki.app.admin.support.AdminSessions;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class AdminBusinessController {

	private final AdminBusinessService businessService;
	private final AdminFacilityService facilityService;
	
	@GetMapping(value = "/admin/business/application/list")
	public String applicationList(@ModelAttribute("search") AdminBusinessSearchRequest search, Model model) {
		
		List<AdminBusinessApplicationDto> list = businessService.findList(search);
		
		model.addAttribute("list", list);

		long total = businessService.countList(search);
		model.addAttribute("total", total);
		model.addAttribute("totalPages", search.totalPages(total));
		model.addAttribute("stats", businessService.findStats());

		return "admin/business/application-list";
	}
	
	@GetMapping(value = "/admin/business/application/view")
	public String applicationView(@RequestParam("applicationId") Long applicationId, Model model) {

		AdminBusinessApplicationDto dto = businessService.findById(applicationId);

		if (dto == null) {
			return "redirect:/admin/business/application/list";
		}

		model.addAttribute("dto", dto);
		model.addAttribute("approveProblems", businessService.findApproveProblems(dto));

		return "admin/business/application-view";
	}
	
	@PostMapping(value = "/admin/business/application/reject")
	public String reject(AdminBusinessReviewRequest request, HttpSession session, RedirectAttributes rttr) {

		//처리자는 폼 값이 아니라 항상 세션에서 (폼에 adminMemberId를 넣어 보내도 덮어씀)
		request.setAdminMemberId(AdminSessions.memberId(session));

		try {
			if (businessService.reject(request)) {
				rttr.addFlashAttribute("message", "신청을 반려했습니다.");
			} else {
				rttr.addFlashAttribute("message", "반려할 수 없는 상태입니다. (이미 처리된 신청)");
			}
		} catch (IllegalArgumentException e) {
			rttr.addFlashAttribute("message", e.getMessage());
		}

		rttr.addAttribute("applicationId", request.getApplicationId());

		return "redirect:/admin/business/application/view";
	}

	//업체 신청 승인 (F-03-02). 실패하면 Service의 트랜잭션이 모든 변경을 되돌림
	@PostMapping(value = "/admin/business/application/approve")
	public String approve(AdminBusinessReviewRequest request, HttpSession session, RedirectAttributes rttr) {

		request.setAdminMemberId(AdminSessions.memberId(session));

		try {
			businessService.approve(request);
			rttr.addFlashAttribute("message", "신청을 승인했습니다. 업체 역할을 주고 담당 시설과 연결했습니다.");
		} catch (IllegalArgumentException | IllegalStateException e) {
			rttr.addFlashAttribute("message", e.getMessage());
		} catch (DataAccessException e) {
			rttr.addFlashAttribute("message", "DB 처리 중 오류가 나서 승인을 모두 취소했습니다. (" + rootMessage(e) + ")");
		}

		rttr.addAttribute("applicationId", request.getApplicationId());

		return "redirect:/admin/business/application/view";
	}

	//업체 권한 회수 (F-03-03)
	@PostMapping(value = "/admin/business/application/revoke")
	public String revoke(AdminBusinessRevokeRequest request, HttpSession session, RedirectAttributes rttr) {

		request.setAdminMemberId(AdminSessions.memberId(session));

		try {
			businessService.revoke(request);
			rttr.addFlashAttribute("message", "업체 권한을 회수했습니다. 계정은 일반 회원으로 돌아갑니다.");
		} catch (IllegalArgumentException | IllegalStateException e) {
			rttr.addFlashAttribute("message", e.getMessage());
		} catch (DataAccessException e) {
			rttr.addFlashAttribute("message", "DB 처리 중 오류가 나서 회수를 모두 취소했습니다. (" + rootMessage(e) + ")");
		}

		rttr.addAttribute("applicationId", request.getApplicationId());

		return "redirect:/admin/business/application/view";
	}

	//Oracle 오류 첫 줄만 (예: ORA-02289: 시퀀스가 존재하지 않습니다)
	private String rootMessage(DataAccessException e) {
		Throwable root = e.getMostSpecificCause();
		String msg = root.getMessage() == null ? root.getClass().getSimpleName() : root.getMessage();
		return msg.split("\\R")[0];
	}

	//업체 상세: 계정, 담당 시설, 업체가 관리하는 정보
	@GetMapping(value = "/admin/business/manager/view")
	public String managerView(@RequestParam("businessManagerId") Long businessManagerId, Model model) {

		AdminBusinessManagerDto dto = businessService.findManagerById(businessManagerId);

		if (dto == null) {
			return "redirect:/admin/business/manager/list";
		}

		model.addAttribute("dto", dto);
		model.addAttribute("facility", facilityService.findById(dto.getFacilityId()));

		return "admin/business/manager-view";
	}

	@GetMapping(value = "/admin/business/manager/list")
	public String managerList(@ModelAttribute("search") AdminBusinessManagerSearchRequest search, Model model) {

		List<AdminBusinessManagerDto> list = businessService.findManagerList(search);

		model.addAttribute("list", list);
		model.addAttribute("stats", businessService.findStats());

		return "admin/business/manager-list";
	}
	
}
