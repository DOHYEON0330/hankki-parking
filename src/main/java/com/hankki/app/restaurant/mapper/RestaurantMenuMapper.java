package com.hankki.app.restaurant.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.hankki.app.restaurant.model.RestaurantMenuDto;
import com.hankki.app.restaurant.model.RestaurantOwnerDto;

@Mapper
public interface RestaurantMenuMapper {

	RestaurantOwnerDto findOwner(@Param("memberId") Long memberId);	// 회원이 담당하는 사용 중인 식당 (음식점 업체 역할만)

	Long lockRestaurant(@Param("restaurantId") Long restaurantId);	// 순서 계산이 겹치지 않게 식당 행을 잠근다

	List<RestaurantMenuDto> findMenus(@Param("restaurantId") Long restaurantId);	// 사용 중인 메뉴를 표시 순서대로

	RestaurantMenuDto findMenu(@Param("restaurantId") Long restaurantId, @Param("menuId") Long menuId);	// 내 식당의 메뉴 한 개

	int insertMenu(RestaurantMenuDto menu);	// 새 메뉴를 맨 아래에 넣는다

	int updateMenu(RestaurantMenuDto menu);	// 내 식당 메뉴의 이름 · 가격 · 설명

	int disableMenu(@Param("restaurantId") Long restaurantId, @Param("menuId") Long menuId, @Param("memberId") Long memberId);	// 삭제는 사용 여부만 N으로

	int updateSortOrder(@Param("restaurantId") Long restaurantId, @Param("menuId") Long menuId, @Param("sortOrder") int sortOrder, @Param("memberId") Long memberId);

}
