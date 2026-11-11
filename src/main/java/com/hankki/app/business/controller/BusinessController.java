package com.hankki.app.business.controller;

import java.time.LocalDate;
import com.hankki.app.parking.service.ParkingStatusService;
import com.hankki.app.parking.model.ParkingStatusDto;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hankki.app.auth.model.AuthDto;
import com.hankki.app.business.model.FacilityViewPathCountDto;
import com.hankki.app.business.service.BusinessService;
import com.hankki.app.chat.model.ChatMessageDto;
import com.hankki.app.chat.model.ChatRoomDto;
import com.hankki.app.chat.service.ChatRoomService;
import com.hankki.app.facility.model.FacilityDto;
import com.hankki.app.facility.service.FacilityService;
import com.hankki.app.inquiry.model.InquiryWriteRequest;
import com.hankki.app.inquiry.model.UserInquiryDto;
import com.hankki.app.inquiry.service.UserInquiryService;
import com.hankki.app.member.service.MemberService;
import com.hankki.app.parking.model.DrawingElementDto;
import com.hankki.app.parking.model.DrawingGroupDto;
import com.hankki.app.parking.model.ElementTypeDto;
import com.hankki.app.parking.model.ParkingDetailDto;
import com.hankki.app.parking.model.ParkingDrawingDto;
import com.hankki.app.parking.service.ParkingService;
import com.hankki.app.review.model.ReviewRating;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class BusinessController {

	private final BusinessService bService;
	private final ParkingService pService;
    private final ParkingStatusService sService;
	private final ChatRoomService chatRoomService;
	private final UserInquiryService userInquiryService;
	private final MemberService memberService;
	private final FacilityService facilityService;
	
	@GetMapping(value = "/business/parking/dashboard")
	public String dashboard(
			Model model,
			@SessionAttribute(name = AuthDto.SESSION_MEMBER_ID, required = false) Long memberId,
			@SessionAttribute(name = AuthDto.SESSION_AUTH, required = false) AuthDto aDto) {
		
		String[] keys = {"map", "nearby", "search", "etc"};
		
		FacilityDto parkingDto;
		try {
			parkingDto = requireManagedParking(memberId, aDto);
		} catch (ResponseStatusException e) {
			return "business/denied";
		}
		
	     String facilityId = parkingDto.getFacilityId().toString();
	     
		//내 담당 시설 리뷰 평균
		ReviewRating reviewRating = bService.getReviewRating(facilityId);

		//시설 조회 유입 경로 계산
        LocalDate today = LocalDate.now();

        //이번 달 1일
        LocalDate monthStart = today.with(TemporalAdjusters.firstDayOfMonth());
        //말일
        LocalDate nextMonthStart = today.with(TemporalAdjusters.lastDayOfMonth());
        
        HashMap<String, String> viewPathMap = new HashMap<String, String>();

        viewPathMap.put("facilityId", facilityId);
        viewPathMap.put("monthStart", monthStart.toString());
        viewPathMap.put("nextMonthStart", nextMonthStart.toString());
        
		FacilityViewPathCountDto viewPathCountDto = bService.getViewPathCount(viewPathMap);
		
		long total = bService.viewPathTotal(viewPathCountDto);
		
		HashMap<String, Double> ratios = bService.viewPathRatios(viewPathCountDto, total);
		HashMap<String, Double> offsets = bService.viewPathOffsets(ratios);

		ParkingDetailDto pDetailDto = pService.getParkingDetail(facilityId);
		
		if (pDetailDto == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND);
		}
		
		List<ParkingDrawingDto> drawingDtoList = pService.getDrawing(facilityId);	// getDrawing은 시설 번호로 찾는다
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
		
		String parkingId = pDetailDto.getParkingId();
        ParkingStatusDto psDto = sService.latest(parkingId);
        Object hourlyOccupancy = sService.hourlyOccupancy(parkingId);
        Object dailyOccupancy = sService.dailyOccupancy(parkingId);
        Object statusUpdates = sService.todayUpdates(parkingId);
        Long statusValidUntilMillis = null;
        Map<String, String> spaceStates = null;
        if (psDto != null && psDto.getValidUntil() != null) {
            statusValidUntilMillis = psDto.getValidUntil().getTime();
        }
        if (psDto != null && "SPACE".equals(psDto.getInputMode())) {
            Map<String, String> states = new java.util.HashMap<>();
            sService.currentSpaces(parkingId).forEach((id, state) -> states.put(id, state.getSpaceStatus()));
            spaceStates = states;
        }

        long todayViews = bService.viewTotal(facilityId, today, today);
        long yesterdayViews = bService.viewTotal(facilityId, today.minusDays(1), today.minusDays(1));
        LocalDate lastMonth = today.minusMonths(1);
        long lastMonthViews = bService.viewTotal(facilityId, lastMonth.with(TemporalAdjusters.firstDayOfMonth()), lastMonth.with(TemporalAdjusters.lastDayOfMonth()));
        HashMap<String, Integer> fluc = new HashMap<String, Integer>();
        Integer viewChange = bService.changePercent(todayViews, yesterdayViews);
        
        if (viewChange != null) {
        	fluc.put("view", viewChange);
        }
        
        Integer monthChange = bService.changePercent(total, lastMonthViews);
        Object liveFacility = facilityService.findMapFacility(parkingDto.getFacilityId());
        long todayChat = 0;
        long yesterdayChat = 0;
        long todayReport = 0;
        long verifiedReport = 0;
        List<ChatMessageDto> recentMessages = null;
        ChatRoomDto room = chatRoomService.findExistingRoomByFacility(parkingDto.getFacilityId());
        if (room != null) {
        	
            List<ChatMessageDto> messages = chatRoomService.findRecentMessages(room.getRoomId());
            
            recentMessages = bService.recentMessages(messages);
            
            Map<String, Object> activity = chatRoomService.countTodayActivity(room.getRoomId());
            
            todayChat = bService.number(activity.get("todayChat"));
            yesterdayChat = bService.number(activity.get("yesterdayChat"));
            todayReport = bService.number(activity.get("todayReport"));
            verifiedReport = bService.number(activity.get("todayVerified"));
            
        }
        Integer chatChange = bService.changePercent(todayChat, yesterdayChat);
        
        if (chatChange != null) {
        	
        	fluc.put("chat", chatChange);
        }
        if (todayReport > 0) {
        	
        	fluc.put("gpsRatio", (int) Math.round(verifiedReport * 100.0 / todayReport));
        }

        model.addAttribute("hourlyOccupancy", hourlyOccupancy);
        model.addAttribute("dailyOccupancy", dailyOccupancy);
        model.addAttribute("statusUpdates", statusUpdates);
        
        if (psDto != null) {
            model.addAttribute("publishedStatus", psDto);
        }
        
        if (statusValidUntilMillis != null) {
            model.addAttribute("statusValidUntilMillis", statusValidUntilMillis);
        }
        
        if (spaceStates != null) {
            model.addAttribute("spaceStatusByElementId", spaceStates);
        }
        
        model.addAttribute("todayViewCount", todayViews);
        model.addAttribute("fluc", fluc);
        
        if (monthChange != null) {
        	model.addAttribute("monthViewChange", monthChange);
        }
        
        model.addAttribute("liveFacility", liveFacility);
        model.addAttribute("loginMemberId", memberId);
        
        if (recentMessages != null) {
            model.addAttribute("recentMessages", recentMessages);
        }
        model.addAttribute("viewPath", viewPathCountDto);
        model.addAttribute("viewPathTotal", total);
        model.addAttribute("monthViewCount", total);
        model.addAttribute("viewPathRatios", ratios);
        model.addAttribute("viewPathOffsets", offsets);
        model.addAttribute("todayChatCount", todayChat);
        model.addAttribute("todayReportCount", todayReport);
        model.addAttribute("fdto", parkingDto);
        model.addAttribute("pdto", pDetailDto);
        model.addAttribute("drawingSpaceCount", bService.drawingSpaceCount(elementDtoList));
        model.addAttribute("mdto", aDto);
        model.addAttribute("rating", reviewRating);
        model.addAttribute("drawingDtoList", drawingDtoList);
        model.addAttribute("elementTypeDtoList", elementTypeDtoList);
        model.addAttribute("groupDtoList", groupDtoList);
        model.addAttribute("elementDtoList", elementDtoList);
        
		return "business/dashboard";
	}

	@GetMapping("/business/parking/photo/{fileName:.+}")
	public ResponseEntity<Resource> photo(
			@PathVariable("fileName") String fileName,
			@SessionAttribute(name = AuthDto.SESSION_MEMBER_ID, required = false) Long memberId,
			@SessionAttribute(name = AuthDto.SESSION_AUTH, required = false) AuthDto aDto) {
		
		requireManagedParking(memberId, aDto);
		
		Resource image = bService.loadManagedParkingPhoto(memberId, fileName);
		
		if (image == null) {
			return ResponseEntity.notFound().build();
		}
		
		MediaType type = fileName.endsWith(".png") ? MediaType.IMAGE_PNG : MediaType.IMAGE_JPEG;
		
		return ResponseEntity.ok().contentType(type).body(image);
	}

	@PostMapping("/business/parking/photo")
	public String savePhoto(
			@RequestParam("photo") MultipartFile photo,
			RedirectAttributes redirect,
			@SessionAttribute(name = AuthDto.SESSION_MEMBER_ID, required = false) Long memberId,
			@SessionAttribute(name = AuthDto.SESSION_AUTH, required = false) AuthDto aDto) {
		
		requireManagedParking(memberId, aDto);
		
		try {
			
			bService.updateManagedParkingPhoto(memberId, photo);
			
			redirect.addFlashAttribute("flash", "대표 사진을 저장했어요.");
			
		} catch (IllegalArgumentException e) {
			redirect.addFlashAttribute("error", e.getMessage());
		}
		return "redirect:/business/parking/dashboard";
	}

	@GetMapping(value = "/business/parking/info")
	public String info(
			Model model,
			@SessionAttribute(name = AuthDto.SESSION_MEMBER_ID, required = false) Long memberId,
			@SessionAttribute(name = AuthDto.SESSION_AUTH, required = false) AuthDto aDto) {
		
		FacilityDto parkingDto = requireManagedParking(memberId, aDto);
		ParkingDetailDto detail = pService.getParkingDetail(String.valueOf(parkingDto.getFacilityId()));
		
		model.addAttribute("fdto", parkingDto);
		model.addAttribute("pdto", detail);
		model.addAttribute("mdto", aDto);
		
		return "business/parking/info-edit";
	}

	@PostMapping("/business/parking/info/save")
	public String saveInfo(
			@RequestParam("facilityName") String facilityName,
			@RequestParam(value = "phone", required = false) String phone,
			@RequestParam(value = "address", required = false) String address,
			@RequestParam(value = "feeDescription", required = false) String feeDescription,
			@RequestParam(value = "description", required = false) String description,
			@RequestParam(value = "freeFlag", required = false) String freeFlag,
			@RequestParam(value = "largeCarFlag", required = false) String largeCarFlag,
			RedirectAttributes redirect,
			@SessionAttribute(name = AuthDto.SESSION_MEMBER_ID, required = false) Long memberId,
			@SessionAttribute(name = AuthDto.SESSION_AUTH, required = false) AuthDto aDto) {
		
		FacilityDto parking = requireManagedParking(memberId, aDto);
		
		try {
			
			bService.updateManagedParking(memberId, parking.getFacilityId(), facilityName, address, phone,
					feeDescription, description, "Y".equals(freeFlag), "Y".equals(largeCarFlag));
			
			redirect.addFlashAttribute("flash", "기본정보를 저장했어요.");
			
		} catch (IllegalArgumentException e) {
			redirect.addFlashAttribute("error", e.getMessage());
		}
		return "redirect:/business/parking/info";
	}

	@GetMapping("/business/parking/chat/room")
	public String chat(
			@RequestParam(value = "seq", required = false) Long seq,
			Model model,
			@SessionAttribute(name = AuthDto.SESSION_MEMBER_ID, required = false) Long memberId,
			@SessionAttribute(name = AuthDto.SESSION_AUTH, required = false) AuthDto aDto) {
		
		FacilityDto parking = requireManagedParking(memberId, aDto);
		
		if (seq != null && !seq.equals(parking.getFacilityId())) {
			
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "담당 주차장만 이용할 수 있습니다.");
		}
		
		ChatRoomDto room = chatRoomService.findExistingRoomByFacility(parking.getFacilityId());
		
		List<ChatMessageDto> messages = null;
		Object reportSummary = null;
		
		if (room != null) {
			messages = chatRoomService.findRecentMessages(room.getRoomId());
			reportSummary = chatRoomService.findRecentReportSummary(room.getRoomId());
		}
		
		ParkingDetailDto detail = pService.getParkingDetail(String.valueOf(parking.getFacilityId()));
		ParkingStatusDto publishedStatus = null;
		
		if (detail != null) {
			publishedStatus = sService.latest(detail.getParkingId());
		}
		
		Object liveFacility = facilityService.findMapFacility(parking.getFacilityId());

		model.addAttribute("fdto", parking);
		model.addAttribute("mdto", aDto);
		model.addAttribute("loginMemberId", memberId);
		model.addAttribute("room", room);
		model.addAttribute("liveFacility", liveFacility);
		
		if (room != null) {
			model.addAttribute("messages", messages);
			model.addAttribute("reportSummary", reportSummary);
		}
		
		if (publishedStatus != null) {
			model.addAttribute("publishedStatus", publishedStatus);
		}
		
		return "business/parking/chat-room";
	}

	@GetMapping("/business/parking/inquiry/list")
	public String inquiries(
			Model model,
			@SessionAttribute(name = AuthDto.SESSION_MEMBER_ID, required = false) Long memberId,
			@SessionAttribute(name = AuthDto.SESSION_AUTH, required = false) AuthDto aDto) {
		
		FacilityDto parking = requireManagedParking(memberId, aDto);
		Object inquiries = memberService.findMyPage(memberId).getInquiries();

		model.addAttribute("fdto", parking);
		model.addAttribute("mdto", aDto);
		model.addAttribute("inquiries", inquiries);
		
		return "business/parking/inquiry-list";
	}

	@PostMapping("/business/parking/inquiry/save")
	public String saveInquiry(
			InquiryWriteRequest request,
			RedirectAttributes redirect,
			@SessionAttribute(name = AuthDto.SESSION_MEMBER_ID, required = false) Long memberId,
			@SessionAttribute(name = AuthDto.SESSION_AUTH, required = false) AuthDto aDto) {
		
		requireManagedParking(memberId, aDto);
		
		try {
			
			userInquiryService.createInquiry(memberId, request);
			
			redirect.addFlashAttribute("flash", "건의를 등록했어요.");
			
		} catch (IllegalArgumentException e) {
			redirect.addFlashAttribute("error", e.getMessage());
		}
		
		return "redirect:/business/parking/inquiry/list";
	}

	@PostMapping("/business/parking/inquiry/visibility")
	public String updateInquiryVisibility(
			@RequestParam("inquiryId") Long inquiryId,
			@RequestParam("open") boolean open,
			RedirectAttributes redirect,
			@SessionAttribute(name = AuthDto.SESSION_MEMBER_ID, required = false) Long memberId,
			@SessionAttribute(name = AuthDto.SESSION_AUTH, required = false) AuthDto aDto) {
		
		requireManagedParking(memberId, aDto);
		
		UserInquiryDto current = userInquiryService.findEditableInquiry(inquiryId, memberId);
		
		if (current == null) {
			
			redirect.addFlashAttribute("error", "공개 여부를 바꿀 수 없는 건의예요.");
			
			return "redirect:/business/parking/inquiry/list";
		}
		
		if (userInquiryService.updateInquiry(memberId, inquiryId, bService.inquiryVisibilityRequest(current, open))) {
			redirect.addFlashAttribute("flash", "공개 여부를 바꿨어요.");
		} else {
			redirect.addFlashAttribute("error", "공개 여부를 바꿀 수 없는 건의예요.");
		}
		return "redirect:/business/parking/inquiry/list";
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
