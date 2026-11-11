package com.hankki.app.restaurant.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.hankki.app.restaurant.model.RestaurantHolidayDto;
import com.hankki.app.restaurant.model.RestaurantHoursDto;
import com.hankki.app.restaurant.model.RestaurantInfoDto;
import com.hankki.app.restaurant.model.RestaurantServiceDto;

@Mapper
public interface RestaurantInfoMapper {

	RestaurantInfoDto findInfo(@Param("facilityId") Long facilityId, @Param("restaurantId") Long restaurantId);

	List<RestaurantHoursDto> findHours(@Param("facilityId") Long facilityId);	// 요일마다 가장 최근 행 하나

	List<RestaurantServiceDto> findServices(@Param("restaurantId") Long restaurantId);	// 전체 조건과 이 식당의 선택 여부

	Long lockFacility(@Param("facilityId") Long facilityId);	// 같은 식당을 동시에 저장하지 않게

	int updateFacility(@Param("facilityId") Long facilityId, @Param("facilityName") String facilityName, @Param("phone") String phone,
			@Param("operationStatus") String operationStatus, @Param("memberId") Long memberId);

	int updateDetail(@Param("restaurantId") Long restaurantId, @Param("foodType") String foodType, @Param("introText") String introText,
			@Param("parkingText") String parkingText, @Param("memberId") Long memberId);

	int updateHours(@Param("facilityId") Long facilityId, @Param("row") RestaurantHoursDto row, @Param("memberId") Long memberId);

	int insertHours(@Param("facilityId") Long facilityId, @Param("row") RestaurantHoursDto row, @Param("memberId") Long memberId);

	/* ---------- 시설 조건 (지도 필터) ---------- */

	List<Long> lockServices();	// 쓰는 조건 번호. 새 선택 번호(MAX + 1)가 겹치지 않게 조건 목록을 잠근다

	List<RestaurantServiceDto> findSelections(@Param("restaurantId") Long restaurantId);	// 이 식당의 선택 행 (꺼 둔 행 포함, selected = 사용 중)

	int updateSelection(@Param("restaurantId") Long restaurantId, @Param("serviceId") Long serviceId,
			@Param("usableFlag") String usableFlag, @Param("memberId") Long memberId);

	int insertSelection(@Param("restaurantId") Long restaurantId, @Param("serviceId") Long serviceId, @Param("memberId") Long memberId);

	/* ---------- 특별 휴무일 (tblFacilityHoursException, 휴무 행만) ---------- */

	List<RestaurantHolidayDto> findHolidays(@Param("facilityId") Long facilityId);	// 오늘부터의 휴무일, 날짜 순

	int insertHoliday(@Param("facilityId") Long facilityId, @Param("day") String day, @Param("why") String why, @Param("memberId") Long memberId);

	int updateHolidayNote(@Param("facilityId") Long facilityId, @Param("id") Long id, @Param("why") String why, @Param("memberId") Long memberId);

	int removeHoliday(@Param("facilityId") Long facilityId, @Param("id") Long id, @Param("memberId") Long memberId);	// 지우지 않고 사용 안 함으로

}
