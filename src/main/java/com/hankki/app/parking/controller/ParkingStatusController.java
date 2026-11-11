package com.hankki.app.parking.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.server.ResponseStatusException;

import com.hankki.app.auth.model.AuthDto;
import com.hankki.app.business.service.BusinessService;
import com.hankki.app.facility.model.FacilityDto;
import com.hankki.app.parking.model.DrawingElementDto;
import com.hankki.app.parking.model.DrawingGroupDto;
import com.hankki.app.parking.model.ParkingDetailDto;
import com.hankki.app.parking.model.ParkingDrawingDto;
import com.hankki.app.parking.model.ParkingStatusDto;
import com.hankki.app.parking.model.ParkingStatusSaveRequest;
import com.hankki.app.parking.service.ParkingService;
import com.hankki.app.parking.service.ParkingStatusService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class ParkingStatusController {
    private final BusinessService bService;
    private final ParkingService pService;
    private final ParkingStatusService statusService;

    @GetMapping("/business/parking/status")
    public String status(
            Model model,
            @SessionAttribute(name = AuthDto.SESSION_MEMBER_ID, required = false) Long memberId,
            @SessionAttribute(name = AuthDto.SESSION_AUTH, required = false) AuthDto aDto) {
        FacilityDto facility = requireManagedParking(memberId, aDto);
        ParkingDetailDto parking = pService.getParkingDetail(String.valueOf(facility.getFacilityId()));
        if (parking == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);

        String parkingId = parking.getParkingId();
        List<ParkingDrawingDto> drawings = pService.getDrawing(String.valueOf(facility.getFacilityId()));	// getDrawing은 시설 번호로 찾는다
        List<DrawingGroupDto> groups = new ArrayList<>();
        List<DrawingElementDto> elements = new ArrayList<>();
        for (ParkingDrawingDto drawing : drawings) {
            groups.addAll(pService.getGroupList(drawing.getDrawingId()));
            elements.addAll(pService.getDrawingElement(drawing.getDrawingId()));
        }
        model.addAttribute("fdto", facility);
        model.addAttribute("mdto", aDto);
        model.addAttribute("pdto", parking);
        model.addAttribute("drawingDtoList", drawings);
        model.addAttribute("elementTypeDtoList", pService.getElementType());
        model.addAttribute("groupDtoList", groups);
        model.addAttribute("elementDtoList", elements);
        model.addAttribute("seatStatuses", statusService.currentSpaces(parkingId));

        ParkingStatusDto published = statusService.latest(parkingId);
        if (published != null) {
            model.addAttribute("published", published);
            model.addAttribute("publishedInputMode", published.getInputMode());
            model.addAttribute("occupiedRate", published.getOccupiedRate());
            if (published.getValidUntil() != null) {
                model.addAttribute("statusValidUntilMillis", published.getValidUntil().getTime());
            }
        }
        return "business/parking/status";
    }

    @PostMapping("/business/parking/status/save")
    @ResponseBody
    public String save(
            @RequestBody ParkingStatusSaveRequest request,
            @SessionAttribute(name = AuthDto.SESSION_MEMBER_ID, required = false) Long memberId,
            @SessionAttribute(name = AuthDto.SESSION_AUTH, required = false) AuthDto aDto) {
        requireManagedParking(memberId, aDto);
        statusService.save(String.valueOf(memberId), request);
        return "1";
    }

    private FacilityDto requireManagedParking(Long memberId, AuthDto aDto) {
        if (memberId == null || aDto == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다.");
        }
        if (aDto.isBlocked()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "이용이 제한된 계정입니다.");
        }
        FacilityDto parking = bService.getManagedParkingDetail(String.valueOf(memberId));
        if (parking == null || !"PARKING".equals(parking.getFacilityType())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "담당 주차장만 이용할 수 있습니다.");
        }
        return parking;
    }
}
