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
import com.hankki.app.parking.model.DrawingSaveRequest;
import com.hankki.app.parking.model.ElementTypeDto;
import com.hankki.app.parking.model.ParkingDetailDto;
import com.hankki.app.parking.model.ParkingDrawingDto;
import com.hankki.app.parking.model.ParkingDrawingSaveRequest;
import com.hankki.app.parking.service.ParkingService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class ParkingController {

	private final BusinessService bService;
	private final ParkingService pService;
	
	@GetMapping(value = "/business/parking/drawing")
	public String drawingList(
			Model model,
			@SessionAttribute(name = AuthDto.SESSION_MEMBER_ID, required = false) Long memberId,
			@SessionAttribute(name = AuthDto.SESSION_AUTH, required = false) AuthDto aDto) {
		FacilityDto parkingDto = requireManagedParking(memberId, aDto);
		ParkingDetailDto pDetailDto = pService.getParkingDetail(String.valueOf(parkingDto.getFacilityId()));
		if (pDetailDto == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
		
		List<ParkingDrawingDto> drawingDtoList = pService.getDrawing(String.valueOf(parkingDto.getFacilityId()));	// getDrawing은 시설 번호로 찾는다
		List<ElementTypeDto> elementTypeDtoList = pService.getElementType();
		List<DrawingGroupDto> groupDtoList = new ArrayList<DrawingGroupDto>();
		List<DrawingElementDto> elementDtoList = new ArrayList<DrawingElementDto>();
		
		
		if(drawingDtoList != null) {
			for(ParkingDrawingDto dto : drawingDtoList) {
				String drawingId = dto.getDrawingId();
				groupDtoList.addAll(pService.getGroupList(drawingId));
				elementDtoList.addAll(pService.getDrawingElement(drawingId));
			}
		}
		
		
		model.addAttribute("fdto", parkingDto);
		model.addAttribute("mdto", aDto);
		model.addAttribute("pdto", pDetailDto);
		model.addAttribute("drawingDtoList", drawingDtoList);
		model.addAttribute("elementTypeDtoList", elementTypeDtoList);
		model.addAttribute("groupDtoList", groupDtoList);
		model.addAttribute("elementDtoList", elementDtoList);
		
		
		
		return "business/parking/drawing-edit";
	}
	
	@PostMapping("/business/parking/drawing/save")
	@ResponseBody
	public String drawingSave(
	        @RequestBody ParkingDrawingSaveRequest request,
	        @SessionAttribute(name = AuthDto.SESSION_MEMBER_ID, required = false) Long memberId,
	        @SessionAttribute(name = AuthDto.SESSION_AUTH, required = false) AuthDto aDto) {
	    requireManagedParking(memberId, aDto);
	    if (aDto.getId() == null || aDto.getId().isEmpty()) {
	        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "담당 주차장만 이용할 수 있습니다.");
	    }
	    pService.saveDrawing(aDto.getId(), request);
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
