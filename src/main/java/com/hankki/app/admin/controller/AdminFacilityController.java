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

import com.hankki.app.admin.model.AdminFacilityDto;
import com.hankki.app.admin.model.AdminFacilitySearchRequest;
import com.hankki.app.admin.model.AdminFacilityOperationRequest;
import com.hankki.app.admin.model.AdminFacilityUpdateRequest;
import com.hankki.app.admin.model.AdminFacilityUsableRequest;
import com.hankki.app.admin.service.AdminFacilityService;
import com.hankki.app.admin.support.AdminSessions;

import lombok.RequiredArgsConstructor;

//시설 관리 (TestMain admin/place)
@Controller
@RequiredArgsConstructor
public class AdminFacilityController {

	private final AdminFacilityService facilityService;

	//시설 목록: ?facilityType=RESTAURANT(맛집 탭) · PARKING(주차장 탭)
	@GetMapping(value = "/admin/facility/list")
	public String list(@ModelAttribute("search") AdminFacilitySearchRequest search, Model model) {

		List<AdminFacilityDto> list = facilityService.findList(search);

		model.addAttribute("list", list);

		long total = facilityService.countList(search);
		model.addAttribute("total", total);
		model.addAttribute("totalPages", search.totalPages(total));
		model.addAttribute("stats", facilityService.findStats());
		model.addAttribute("districts", facilityService.findDistricts(search.getFacilityType()));

		return "admin/facility/list";
	}

	//시설 상세
	@GetMapping(value = "/admin/facility/view")
	public String view(@RequestParam("facilityId") Long facilityId, Model model) {

		AdminFacilityDto dto = facilityService.findById(facilityId);

		if (dto == null) {
			return "redirect:/admin/facility/list";
		}

		model.addAttribute("dto", dto);
		model.addAttribute("hours", facilityService.findHours(facilityId));

		//맛집이면 필터 속성(서비스 선택)도 보여 줌
		if ("RESTAURANT".equals(dto.getFacilityType())) {
			model.addAttribute("services", facilityService.findServices(facilityId));
		}

		return "admin/facility/view";
	}

	//서비스 노출(사용 · 미사용) 바꾸기
	@PostMapping(value = "/admin/facility/usable")
	public String usable(AdminFacilityUsableRequest request, HttpSession session, RedirectAttributes rttr) {

		//처리자는 폼 값이 아니라 항상 세션에서 (폼에 adminMemberId를 넣어 보내도 덮어씀)
		request.setAdminMemberId(AdminSessions.memberId(session));

		try {
			if (facilityService.updateUsable(request)) {
				rttr.addFlashAttribute("message", "Y".equals(request.getUsableFlag())
						? "서비스에 노출합니다." : "서비스에서 숨겼습니다.");
			} else {
				rttr.addFlashAttribute("message", "바뀐 내용이 없습니다. (이미 같은 상태)");
			}
		} catch (IllegalArgumentException e) {
			rttr.addFlashAttribute("message", e.getMessage());
		}

		rttr.addAttribute("facilityId", request.getFacilityId());

		return "redirect:/admin/facility/view";
	}

	//시설 기본정보 수정 (F-30-01)
	@PostMapping(value = "/admin/facility/update")
	public String update(AdminFacilityUpdateRequest request, HttpSession session, RedirectAttributes rttr) {

		request.setAdminMemberId(AdminSessions.memberId(session));

		try {
			rttr.addFlashAttribute("message", facilityService.updateInfo(request)
					? "기본정보를 저장했습니다." : "시설을 찾을 수 없습니다.");
		} catch (IllegalArgumentException e) {
			rttr.addFlashAttribute("message", e.getMessage());
		}

		rttr.addAttribute("facilityId", request.getFacilityId());

		return "redirect:/admin/facility/view";
	}

	//운영 상태 변경
	@PostMapping(value = "/admin/facility/operation")
	public String operation(AdminFacilityOperationRequest request, HttpSession session, RedirectAttributes rttr) {

		request.setAdminMemberId(AdminSessions.memberId(session));

		try {
			rttr.addFlashAttribute("message", facilityService.updateOperation(request)
					? "운영 상태를 저장했습니다." : "바뀐 내용이 없습니다. (이미 같은 상태)");
		} catch (IllegalArgumentException e) {
			rttr.addFlashAttribute("message", e.getMessage());
		}

		rttr.addAttribute("facilityId", request.getFacilityId());

		return "redirect:/admin/facility/view";
	}

	//선택한 시설의 노출 일괄 변경
	@PostMapping(value = "/admin/facility/usable-batch")
	public String usableBatch(@RequestParam(value = "facilityIds", required = false) List<Long> facilityIds,
			@RequestParam("usableFlag") String usableFlag,
			@RequestParam(value = "facilityType", required = false) String facilityType,
			HttpSession session, RedirectAttributes rttr) {

		try {
			int changed = facilityService.updateUsableBatch(facilityIds, usableFlag, AdminSessions.memberId(session));
			rttr.addFlashAttribute("message", changed + "건을 변경했습니다.");
		} catch (IllegalArgumentException e) {
			rttr.addFlashAttribute("message", e.getMessage());
		}

		rttr.addAttribute("facilityType", "PARKING".equals(facilityType) ? "PARKING" : "RESTAURANT");

		return "redirect:/admin/facility/list";
	}

}
