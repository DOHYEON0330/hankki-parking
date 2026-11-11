package com.hankki.app.restaurant.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hankki.app.facility.model.FacilityOpenAt;
import com.hankki.app.restaurant.mapper.RestaurantHomeMapper;
import com.hankki.app.restaurant.model.RestaurantHomeDto;
import com.hankki.app.restaurant.model.RestaurantHoursDto;
import com.hankki.app.restaurant.model.RestaurantOwnerDto;
import com.hankki.app.restaurant.model.RestaurantViewPathDto;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RestaurantHomeService {	// 내 식당 홈 (F-38): 실제 DB 집계만 보여 준다

	private final RestaurantHomeMapper mapper;

	public RestaurantHomeDto summary(RestaurantOwnerDto owner) {
		return mapper.summary(owner.getFacilityId(), owner.getRestaurantId(), owner.getBusinessManagerId());
	}

	/** 이번 달 유입 경로. 막대 길이를 위해 비율(%)을 채운다 */
	public List<RestaurantViewPathDto> viewPaths(RestaurantOwnerDto owner) {
		List<RestaurantViewPathDto> paths = mapper.viewPaths(owner.getFacilityId());
		long total = paths.stream().mapToLong(RestaurantViewPathDto::getViews).sum();
		for (RestaurantViewPathDto path : paths) path.setPercent(total == 0 ? 0 : (int) Math.round(path.getViews() * 100.0 / total));
		return paths;
	}

	/** 오늘 요일의 운영시간 글 (공휴일 여부는 알 수 없어 요일로만) */
	public static String todayHours(List<RestaurantHoursDto> hours, LocalDate today) {
		String day = today.getDayOfWeek() == DayOfWeek.SUNDAY ? "SUN" : today.getDayOfWeek().name().substring(0, 3);
		for (RestaurantHoursDto row : hours) {
			if (day.equals(row.getDayType())) return "NONE".equals(row.getMode()) ? "오늘 운영시간 정보 없음" : "오늘 " + row.getText();
		}
		return "오늘 운영시간 정보 없음";
	}

	/**
	 * 지금 영업 중인지. 지도(facility.xml의 openNow · today_known)와 같은 기준이라 두 화면 문구가 같다.
	 * true 영업 중 · false 영업 전 (오늘 운영시간은 있음) · null 영업 정보 없음 (운영 상태가 OPEN이 아니거나 오늘 줄을 모름)
	 */
	public static Boolean openNow(String operationStatus, List<RestaurantHoursDto> hours, FacilityOpenAt at) {
		if (!"OPEN".equals(operationStatus)) return null;
		boolean known = false;
		for (RestaurantHoursDto h : hours) {
			if (isOpenRow(h, at)) return true;
			if (at.getToday().equals(h.getDayType())
					&& ("Y".equals(h.getAllDayFlag()) || "Y".equals(h.getClosedFlag()) || (h.getStartTime() != null && h.getEndTime() != null))) known = true;
		}
		return known ? Boolean.FALSE : null;
	}

	/** SQL openNow를 옮긴 것. 자정을 넘기는 영업은 어제 줄이 이어 주고, HOLIDAY 줄은 쓰지 않는다 */
	private static boolean isOpenRow(RestaurantHoursDto h, FacilityOpenAt at) {
		if ("Y".equals(h.getClosedFlag())) return false;
		String start = h.getStartTime(), end = h.getEndTime(), now = at.getTime();
		boolean overnight = Integer.valueOf(1).equals(h.getEndDayOffset()) || (start != null && end != null && end.compareTo(start) <= 0);
		if (at.getToday().equals(h.getDayType())) {
			if ("Y".equals(h.getAllDayFlag())) return true;
			return start != null && start.compareTo(now) <= 0 && ((end != null && now.compareTo(end) < 0) || overnight);
		}
		if (at.getYesterday().equals(h.getDayType())) {
			return h.getAllDayFlag() != null && !"Y".equals(h.getAllDayFlag()) && overnight && end != null && now.compareTo(end) < 0;
		}
		return false;
	}

}
