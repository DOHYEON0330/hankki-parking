package com.hankki.app.restaurant.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.hankki.app.restaurant.model.RestaurantOwnerDto;

@Mapper
public interface RestaurantOwnerMapper {

	RestaurantOwnerDto findOwner(@Param("memberId") Long memberId);	// 회원이 담당하는 사용 중인 식당 (음식점 업체 역할만)

}
