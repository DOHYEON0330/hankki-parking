package com.hankki.app.restaurant.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface RestaurantPublicMapper {

	Long findRestaurantId(@Param("facilityId") Long facilityId);	// 지도에 보이는(사용 중) 식당의 상세 번호. 없으면 null

}
