package com.hankki.app.facility.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.hankki.app.facility.mapper.FacilityMapper;
import com.hankki.app.facility.model.FacilityDto;
import com.hankki.app.facility.model.MapFacilityPageDto;
import com.hankki.app.facility.model.NearFacilityPageDto;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FacilityService {

	private static final int MAP_LIMIT = 200;	// 종류별로 한 번에 보내는 수. 마커가 화면 요소라 이보다 많으면 지도가 느려진다
	private static final int NEAR_LIMIT = 40;	// 지도 마커 수와 같다. 주변 탭은 이 중 앞쪽만 보여 준다
	private static final int NEAR_MAX_RADIUS = 1000;
	private static final int KEYWORD_MAX_LENGTH = 50;
	private static final int KEYWORD_MAX_WORDS = 5;

	private final FacilityMapper fMapper;

	public String test() {

		return fMapper.test();
	}

	public MapFacilityPageDto findMapFacilities(BigDecimal swLat, BigDecimal swLng, BigDecimal neLat, BigDecimal neLng, String keyword) {	// 지도 영역이나 검색어에 맞는 시설
		boolean hasArea = swLat != null && swLng != null && neLat != null && neLng != null;
		boolean partArea = !hasArea && (swLat != null || swLng != null || neLat != null || neLng != null);
		String text = keyword == null ? "" : keyword.trim();
		if (partArea || (!hasArea && text.isEmpty())) throw new IllegalArgumentException("지도 영역이나 검색어가 필요해요.");
		if (hasArea && (swLat.compareTo(neLat) > 0 || swLng.compareTo(neLng) > 0)) throw new IllegalArgumentException("지도 영역이 올바르지 않아요.");
		List<String> patterns = keywordPatterns(text);

		List<FacilityDto> foods = fMapper.findMapFacilities("RESTAURANT", swLat, swLng, neLat, neLng, patterns, MAP_LIMIT + 1);
		List<FacilityDto> parks = fMapper.findMapFacilities("PARKING", swLat, swLng, neLat, neLng, patterns, MAP_LIMIT + 1);
		List<FacilityDto> facilities = new ArrayList<>(firstOf(foods));
		facilities.addAll(firstOf(parks));
		facilities.forEach(this::applyParkingExpiry);
		return new MapFacilityPageDto(facilities, foods.size() > MAP_LIMIT, parks.size() > MAP_LIMIT);
	}

	public NearFacilityPageDto findNearFacilities(BigDecimal lat, BigDecimal lng, int radius, String kind) {	// 고른 시설 반경 안의 시설을 가까운 순으로
		if (lat == null || lng == null || radius < 1 || radius > NEAR_MAX_RADIUS) throw new IllegalArgumentException("주변 장소를 찾을 위치가 올바르지 않아요.");
		String facilityType = "food".equals(kind) ? "RESTAURANT" : "PARKING";
		BigDecimal lngMeters = BigDecimal.valueOf(111195 * Math.cos(Math.toRadians(lat.doubleValue())));	// 위도에 따라 경도 1도의 길이가 달라진다
		List<FacilityDto> facilities = fMapper.findNearFacilities(facilityType, lat, lng, lngMeters, radius, NEAR_LIMIT);
		facilities.forEach(this::applyParkingExpiry);
		return new NearFacilityPageDto(facilities,
				fMapper.countNearFacilities(facilityType, lat, lng, lngMeters, radius));
	}

	public FacilityDto findMapFacility(Long facilityId) {	// 주소로 바로 연 시설과 지도 밖에서 고른 시설
		return applyParkingExpiry(fMapper.findMapFacility(facilityId));
	}

	private FacilityDto applyParkingExpiry(FacilityDto facility) {
		if (facility == null || !"PARKING".equals(facility.getFacilityType())) return facility;
		long now = System.currentTimeMillis();
		if (facility.getParkingUpdatedAt() != null) {
			long updatedAt = facility.getParkingUpdatedAt().getTime();
			long expiresAt = updatedAt + 20 * 60 * 1000L;
			if (facility.getParkingValidUntil() != null) expiresAt = Math.min(expiresAt, facility.getParkingValidUntil().getTime());
			facility.setParkingUpdatedMinutes(Math.max(0L, (now - updatedAt) / 60000L));
			facility.setParkingExpiresAt(expiresAt);
			facility.setParkingStatusExpired(now >= expiresAt);
		}
		// 시각을 모르는 현황도 최신 정보로 보여 주지 않는다. 전체 주차 면수는 유지한다.
		if (facility.getParkingUpdatedAt() == null || facility.isParkingStatusExpired()) {
			facility.setParkingSpaceAvailable(null);
			facility.setParkingFreeSpaces(null);
			facility.setParkingCrowdLevel(null);
		}
		return facility;
	}

	private List<FacilityDto> firstOf(List<FacilityDto> list) {
		return list.size() > MAP_LIMIT ? list.subList(0, MAP_LIMIT) : list;
	}

	public static List<String> keywordPatterns(String keyword) {	// 검색어를 낱말별 LIKE 값으로 나눈다. 시설을 찾는 화면이 함께 쓴다
		String text = keyword == null ? "" : keyword.trim();
		if (text.length() > KEYWORD_MAX_LENGTH) text = text.substring(0, KEYWORD_MAX_LENGTH);
		List<String> patterns = new ArrayList<>();
		for (String word : text.split("\\s+")) {
			if (!word.isEmpty() && patterns.size() < KEYWORD_MAX_WORDS) patterns.add("%" + escapeLike(word.toUpperCase()) + "%");
		}
		return patterns;
	}

	private static String escapeLike(String text) {	// 검색어의 %, _를 글자 그대로 찾는다
		return text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
	}

}
