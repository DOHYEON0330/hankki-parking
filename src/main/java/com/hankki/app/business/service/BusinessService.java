package com.hankki.app.business.service;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.hankki.app.business.mapper.BusinessMapper;
import com.hankki.app.business.model.FacilityViewPathCountDto;
import com.hankki.app.chat.model.ChatMessageDto;
import com.hankki.app.facility.model.FacilityDto;
import com.hankki.app.inquiry.model.InquiryWriteRequest;
import com.hankki.app.inquiry.model.UserInquiryDto;
import com.hankki.app.parking.model.DrawingElementDto;
import com.hankki.app.review.model.ReviewRating;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BusinessService {

	private final BusinessMapper bmapper;
	private final BusinessPhotoStorage photoStorage;
	
	public FacilityDto getManagedParkingDetail(String facilityId) {
		
		return bmapper.getManagedParkingDetail(facilityId);
	}

	public FacilityViewPathCountDto getViewPathCount(HashMap<String, String> viewPathMap) {
		
		return bmapper.getViewPathCount(viewPathMap);
	}

	public ReviewRating getReviewRating(String facilityId) {
		
		return bmapper.getReviewRating(facilityId);
	}

	@Transactional(rollbackFor = Exception.class)
	public void updateManagedParking(Long memberId, Long facilityId, String facilityName, String address, String phone,
			String feeText, String guideText, boolean free, boolean largeCar) {
		
		String name = requireText(facilityName, "주차장 이름을 입력해 주세요.", 200, "주차장 이름이 너무 길어요.");
		String savedAddress = optionalText(address, 300, "주소가 너무 길어요.");
		String savedPhone = optionalText(phone, 30, "연락처가 너무 길어요.");
		String savedFee = optionalText(feeText, 1000, "요금 안내가 너무 길어요.");
		String savedGuide = optionalText(guideText, 1000, "이용 안내가 너무 길어요.");
		
		if (bmapper.updateManagedFacility(memberId, facilityId, name, savedAddress, savedPhone) != 1
				|| bmapper.updateManagedParkingDetail(memberId, facilityId, savedFee, savedGuide, free ? "Y" : "N", largeCar ? "Y" : "N") != 1) {
			
			throw new IllegalArgumentException("담당 주차장 정보를 저장할 수 없습니다.");
		}
	}

	@Transactional(rollbackFor = Exception.class)
	public void updateManagedParkingPhoto(Long memberId, MultipartFile photo) {
		
		FacilityDto parking = bmapper.getManagedParkingDetail(String.valueOf(memberId));
		
		if (parking == null || !"PARKING".equals(parking.getFacilityType())) {
			throw new IllegalArgumentException("담당 주차장만 이용할 수 있습니다.");
		}
		
		String newPath = photoStorage.store(photo);
		
		if (newPath == null) {
			throw new IllegalArgumentException("사진을 선택해 주세요.");
		}
		
		String fileName = newPath.substring(newPath.lastIndexOf('/') + 1);
		
		if (bmapper.updateManagedFacilityPhoto(memberId, parking.getFacilityId(), fileName, newPath) != 1) {
			
			photoStorage.delete(newPath);
			
			throw new IllegalArgumentException("대표 사진을 저장할 수 없습니다.");
		}
		
		if (parking.getFilePath() != null && !parking.getFilePath().equals(newPath)) {
			photoStorage.delete(parking.getFilePath());
		}
		
	}

	public Resource loadManagedParkingPhoto(Long memberId, String fileName) {
		
		FacilityDto parking = bmapper.getManagedParkingDetail(String.valueOf(memberId));
		
		if (parking == null || fileName == null || !fileName.equals(parking.getFileName())) return null;
		
		return photoStorage.load(fileName);
	}

	public long viewPathTotal(FacilityViewPathCountDto viewPathCountDto) {
		
		return viewPathCountDto.getMap()
		           + viewPathCountDto.getNearby()
		           + viewPathCountDto.getSearch()
		           + viewPathCountDto.getEtc();
	}

	public HashMap<String, Double> viewPathRatios(FacilityViewPathCountDto viewPathCountDto, long total) {
		
		double mapRatio = total == 0 ? 0 : viewPathCountDto.getMap() * 100.0 / total;
		double nearbyRatio = total == 0 ? 0 : viewPathCountDto.getNearby() * 100.0 / total;
		double searchRatio = total == 0 ? 0 : viewPathCountDto.getSearch() * 100.0 / total;
		double etcRatio = total == 0 ? 0 : viewPathCountDto.getEtc() * 100.0 / total;

		HashMap<String, Double> ratios = new LinkedHashMap<>();
		
		ratios.put("map", mapRatio);
		ratios.put("nearby", nearbyRatio);
		ratios.put("search", searchRatio);
		ratios.put("etc", etcRatio);
		
		return ratios;
	}

	public HashMap<String, Double> viewPathOffsets(HashMap<String, Double> ratios) {
		
		double mapRatio = ratios.get("map");
		double nearbyRatio = ratios.get("nearby");
		double searchRatio = ratios.get("search");
		
		HashMap<String, Double> offsets = new LinkedHashMap<>();
		
		offsets.put("map", 0.0);
		offsets.put("nearby", -mapRatio);
		offsets.put("search", -(mapRatio + nearbyRatio));
		offsets.put("etc", -(mapRatio + nearbyRatio + searchRatio));
		
		return offsets;
	}

	public long viewTotal(String facilityId, LocalDate from, LocalDate to) {
		
		HashMap<String, String> viewPathMap = new HashMap<String, String>();
		
		viewPathMap.put("facilityId", facilityId);
		viewPathMap.put("monthStart", from.toString());
		viewPathMap.put("nextMonthStart", to.toString());
		
		FacilityViewPathCountDto count = getViewPathCount(viewPathMap);
		
		if (count == null) {
			return 0;
		}
		
		return count.getMap() + count.getNearby() + count.getSearch() + count.getEtc();
	}

	public long number(Object value) {
		
		return value instanceof Number ? ((Number) value).longValue() : 0;
	}

	public Integer changePercent(long current, long previous) {
		
		if (previous == 0) return null;
		
		return (int) Math.round((current - previous) * 100.0 / previous);
	}

	public long drawingSpaceCount(List<DrawingElementDto> elementDtoList) {
		
		return elementDtoList.stream().filter(element -> element.getSpaceType() != null && !element.getSpaceType().isEmpty()).count();
	}

	public List<ChatMessageDto> recentMessages(List<ChatMessageDto> messages) {
		
		int from = Math.max(0, messages.size() - 5);
		
		List<ChatMessageDto> recent = new ArrayList<ChatMessageDto>(messages.subList(from, messages.size()));
		Collections.reverse(recent);
		return recent;
	}

	public InquiryWriteRequest inquiryVisibilityRequest(UserInquiryDto current, boolean open) {
		
		InquiryWriteRequest request = new InquiryWriteRequest();
		
		request.setTitle(current.getTitle());
		request.setContent(current.getContent());
		request.setOpen(open);
		
		return request;
	}

	private String requireText(String value, String emptyMessage, int maxBytes, String longMessage) {
		
		String text = value == null ? "" : value.trim();
		
		if (text.isEmpty()) {
			throw new IllegalArgumentException(emptyMessage);
		}
		
		if (text.getBytes(StandardCharsets.UTF_8).length > maxBytes) {
			throw new IllegalArgumentException(longMessage);
		}
		
		return text;
	}

	private String optionalText(String value, int maxBytes, String longMessage) {
		
		String text = value == null ? "" : value.trim();
		
		if (text.isEmpty()) {
			return null;
		}
		
		if (text.getBytes(StandardCharsets.UTF_8).length > maxBytes) {
			throw new IllegalArgumentException(longMessage);
		}
		
		return text;
	}

}
