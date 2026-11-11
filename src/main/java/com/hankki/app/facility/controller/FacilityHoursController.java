package com.hankki.app.facility.controller;

import java.util.List;
import com.hankki.app.auth.model.AuthDto;
import com.hankki.app.facility.model.FacilityDto;
import com.hankki.app.facility.model.FacilityHoursEditRequest;
import com.hankki.app.facility.service.FacilityHoursService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Controller
@RequiredArgsConstructor
public class FacilityHoursController {
    private final FacilityHoursService hoursService;

    @GetMapping("/business/facility/hours")
    public String edit(@RequestParam(value="facilityId", required=false) String facilityId, Model model,
            @SessionAttribute(name = AuthDto.SESSION_MEMBER_ID, required = false) Long memberId,
            @SessionAttribute(name = AuthDto.SESSION_AUTH, required = false) AuthDto auth) {
        String member = managerId(memberId, auth);
        List<FacilityDto> facilities = hoursService.facilities(member);
        if (facilities.isEmpty()) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "담당 시설만 이용할 수 있습니다.");
        String selected = facilityId == null ? String.valueOf(facilities.get(0).getFacilityId()) : facilityId;
        FacilityDto facility = facilities.stream().filter(f -> selected.equals(String.valueOf(f.getFacilityId()))).findFirst()
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "담당 시설만 이용할 수 있습니다."));
        model.addAttribute("fdto", facility);
        model.addAttribute("mdto", auth);
        model.addAttribute("managedFacilities", facilities);
        model.addAttribute("hours", hoursService.load(member, selected));
        return "business/facility/hours-edit";
    }

    @ExceptionHandler(ResponseStatusException.class)
    public org.springframework.http.ResponseEntity<java.util.Map<String, String>> problem(ResponseStatusException error) {
        return org.springframework.http.ResponseEntity.status(error.getStatus())
            .body(java.util.Collections.singletonMap("message", error.getReason() == null ? "요청을 확인해주세요." : error.getReason()));
    }

    @PostMapping("/business/facility/hours/save")
    @ResponseBody
    public String save(@RequestBody FacilityHoursEditRequest request,
            @SessionAttribute(name = AuthDto.SESSION_MEMBER_ID, required = false) Long memberId,
            @SessionAttribute(name = AuthDto.SESSION_AUTH, required = false) AuthDto auth) {
        hoursService.save(managerId(memberId, auth), request);
        return "1";
    }

    private String managerId(Long memberId, AuthDto auth) {
        if (memberId == null || auth == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다.");
        }
        if (auth.isBlocked()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "이용이 제한된 계정입니다.");
        }
        return String.valueOf(memberId);
    }
}
