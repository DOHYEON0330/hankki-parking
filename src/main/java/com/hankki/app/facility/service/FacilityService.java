package com.hankki.app.facility.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.hankki.app.facility.mapper.FacilityMapper;
import com.hankki.app.facility.model.FacilityDto;
import com.hankki.app.facility.model.FacilityOpenAt;
import com.hankki.app.facility.model.MapFacilityFilter;
import com.hankki.app.facility.model.MapFacilityPageDto;
import com.hankki.app.facility.model.NearFacilityPageDto;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FacilityService {

	private static final int MAP_LIMIT = 200;	// 종류별로 한 번에 보내는 수. 마커가 화면 요소라 이보다 많으면 지도가 느려진다
	private static final int NEAR_LIMIT = 1000;	// 1km 반경에서도 먼 쪽 후보가 앞의 가까운 시설에 밀리지 않도록 넉넉히 읽는다
	private static final int NEAR_MAX_RADIUS = 1000;
	private static final int KEYWORD_MAX_LENGTH = 50;
	private static final int KEYWORD_MAX_WORDS = 5;
	private static final Map<String, String> SERVICE_FILTERS = Map.of("group", "단체석", "room", "개별 룸", "baby", "유아용 의자", "stroller", "유모차", "pet", "반려동물");	// 화면의 필터 값과 DB의 서비스 이름
	private static final Set<String> OTHER_FILTERS = Set.of("open", "rate", "free", "large", "now");

	private final FacilityMapper fMapper;

	public MapFacilityPageDto findMapFacilities(BigDecimal swLat, BigDecimal swLng, BigDecimal neLat, BigDecimal neLng, String keyword) {	// 필터 없이 읽는다
		return findMapFacilities(swLat, swLng, neLat, neLng, keyword, null);
	}

	public MapFacilityPageDto findMapFacilities(BigDecimal swLat, BigDecimal swLng, BigDecimal neLat, BigDecimal neLng, String keyword, List<String> filters) {	// 지도 영역이나 검색어에 맞는 시설
		boolean hasArea = swLat != null && swLng != null && neLat != null && neLng != null;
		boolean partArea = !hasArea && (swLat != null || swLng != null || neLat != null || neLng != null);
		String text = keyword == null ? "" : keyword.trim();
		if (partArea || (!hasArea && text.isEmpty())) throw new IllegalArgumentException("지도 영역이나 검색어가 필요해요.");
		if (hasArea && (swLat.compareTo(neLat) > 0 || swLng.compareTo(neLng) > 0)) throw new IllegalArgumentException("지도 영역이 올바르지 않아요.");
		List<String> patterns = keywordPatterns(text);

		Set<String> chosen = checkedFilters(filters);
		FacilityOpenAt openAt = new FacilityOpenAt();	// 식당과 주차장을 같은 시각으로 판단한다
		List<FacilityDto> foods = fMapper.findMapFacilities("RESTAURANT", swLat, swLng, neLat, neLng, patterns, foodFilter(chosen), openAt, MAP_LIMIT + 1);
		List<FacilityDto> parks = fMapper.findMapFacilities("PARKING", swLat, swLng, neLat, neLng, patterns, parkFilter(chosen), openAt, MAP_LIMIT + 1);
		List<FacilityDto> facilities = new ArrayList<>(firstOf(foods));
		facilities.addAll(firstOf(parks));
		facilities.forEach(this::applyParkingExpiry);
		return new MapFacilityPageDto(facilities, foods.size() > MAP_LIMIT, parks.size() > MAP_LIMIT);
	}

	public NearFacilityPageDto findNearFacilities(BigDecimal lat, BigDecimal lng, int radius, String kind) {	// 고른 시설 반경 안의 시설을 가까운 순으로
		if (lat == null || lng == null || radius < 1 || radius > NEAR_MAX_RADIUS) throw new IllegalArgumentException("주변 장소를 찾을 위치가 올바르지 않아요.");
		String facilityType = "food".equals(kind) ? "RESTAURANT" : "PARKING";
		BigDecimal lngMeters = BigDecimal.valueOf(111195 * Math.cos(Math.toRadians(lat.doubleValue())));	// 위도에 따라 경도 1도의 길이가 달라진다
		List<FacilityDto> facilities = fMapper.findNearFacilities(facilityType, lat, lng, lngMeters, radius, new FacilityOpenAt(), NEAR_LIMIT);
		facilities.forEach(this::applyParkingExpiry);
		return new NearFacilityPageDto(facilities,
				fMapper.countNearFacilities(facilityType, lat, lng, lngMeters, radius));
	}

	public FacilityDto findMapFacility(Long facilityId) {	// 주소로 바로 연 시설과 지도 밖에서 고른 시설
		return applyParkingExpiry(fMapper.findMapFacility(facilityId, new FacilityOpenAt()));
	}

	public boolean recordFacilityView(Long facilityId, String viewPath) {
		if (facilityId == null || facilityId < 1) throw new IllegalArgumentException("시설 번호가 올바르지 않아요.");
		if (!Set.of("MAP", "NEARBY", "SEARCH", "ETC").contains(viewPath)) throw new IllegalArgumentException("조회 경로가 올바르지 않아요.");
		return fMapper.recordFacilityView(facilityId, viewPath) == 1;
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
			facility.setParkingOccupiedRate(null);
		}
		return facility;
	}

	private Set<String> checkedFilters(List<String> filters) {	// 모르는 값은 조회에 쓰지 않는다
		Set<String> chosen = filters == null ? new HashSet<>() : new HashSet<>(filters);
		for (String key : chosen) {
			if (!SERVICE_FILTERS.containsKey(key) && !OTHER_FILTERS.contains(key)) throw new IllegalArgumentException("필터 값이 올바르지 않아요.");
		}
		return chosen;
	}

	private MapFacilityFilter foodFilter(Set<String> chosen) {
		List<String> services = new ArrayList<>();
		SERVICE_FILTERS.forEach((key, name) -> {
			if (chosen.contains(key)) services.add(name);
		});
		return new MapFacilityFilter(chosen.contains("open"), chosen.contains("rate"), services, false, false);
	}

	private MapFacilityFilter parkFilter(Set<String> chosen) {
		return new MapFacilityFilter(chosen.contains("now"), false, List.of(), chosen.contains("free"), chosen.contains("large"));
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
