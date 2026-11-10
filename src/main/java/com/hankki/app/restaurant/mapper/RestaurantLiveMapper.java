package com.hankki.app.restaurant.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.hankki.app.restaurant.model.RestaurantHourlyDto;

@Mapper
public interface RestaurantLiveMapper {	// 내 식당 홈의 회원 제보 집계. 읽기만 한다

	/** 오늘(pastDays = 0) 또는 최근 며칠의 시간대별 인정 제보 평균 */
	List<RestaurantHourlyDto> hourlyReports(@Param("facilityId") Long facilityId, @Param("pastDays") int pastDays);

}
