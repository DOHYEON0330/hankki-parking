package com.hankki.app.restaurant.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

}
