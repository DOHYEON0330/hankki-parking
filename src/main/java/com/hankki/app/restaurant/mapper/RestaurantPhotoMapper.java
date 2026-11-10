package com.hankki.app.restaurant.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface RestaurantPhotoMapper {	// 식당 대표 사진(tblFacility.file_path) · 메뉴 사진(tblRestaurantMenu.file_path)

	Long lockFacility(@Param("facilityId") Long facilityId);	// 대표 사진을 동시에 바꿔도 이전 사진 정리가 꼬이지 않게 잠근다. 없으면 null

	String findMainPhoto(@Param("facilityId") Long facilityId);	// 지금 대표 사진 주소. 없으면 null

	int updateMainPhoto(@Param("facilityId") Long facilityId, @Param("filePath") String filePath,
			@Param("fileName") String fileName, @Param("memberId") Long memberId);	// null이면 대표 사진을 뺀다

	Long lockMenu(@Param("restaurantId") Long restaurantId, @Param("menuId") Long menuId);	// 내 식당의 사용 중인 메뉴 행을 잠근다. 없으면 null

	String findMenuPhoto(@Param("restaurantId") Long restaurantId, @Param("menuId") Long menuId);

	int updateMenuPhoto(@Param("restaurantId") Long restaurantId, @Param("menuId") Long menuId, @Param("filePath") String filePath,
			@Param("fileName") String fileName, @Param("memberId") Long memberId);

	int countVisible(@Param("filePath") String filePath);	// 공개해도 되는 사진인지: 사용 중인 식당의 대표 사진이거나 사용 중인 메뉴의 사진

}
