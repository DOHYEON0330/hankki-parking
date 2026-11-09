package com.hankki.app.restaurant.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.hankki.app.restaurant.model.RestaurantHomeDto;
import com.hankki.app.restaurant.model.RestaurantViewPathDto;

@Mapper
public interface RestaurantHomeMapper {

	RestaurantHomeDto summary(@Param("facilityId") Long facilityId, @Param("restaurantId") Long restaurantId,
			@Param("businessManagerId") Long businessManagerId);

	List<RestaurantViewPathDto> viewPaths(@Param("facilityId") Long facilityId);	// 이번 달 유입 경로별 조회 수

}
