package com.hankki.app.restaurant.model;

import lombok.Data;

@Data
public class RestaurantOwnerDto {	// 로그인한 음식점 업체 계정이 담당하는 식당. 업체 화면 사이드바(fdto)도 이 값을 쓴다

	private Long memberId;			// 회원 번호 (세션 값)
	private Long businessManagerId;	// 업체 관리자 정보 번호
	private Long facilityId;		// 시설 번호
	private String facilityType;	// RESTAURANT
	private String facilityName;	// 식당 이름
	private String address;			// 주소
	private String phone;			// 연락처
	private Long restaurantId;		// 식당 상세 번호. 없으면 메뉴를 등록할 수 없다

}
