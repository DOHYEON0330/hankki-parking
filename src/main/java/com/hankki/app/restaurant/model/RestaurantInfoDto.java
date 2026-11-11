package com.hankki.app.restaurant.model;

import java.util.Date;

import lombok.Data;

@Data
public class RestaurantInfoDto {	// 식당 정보 관리 화면 (tblFacility + tblRestaurantDetail)

	private String facilityName;	// 식당 이름 (200바이트)
	private String phone;			// 연락처 (30바이트)
	private String address;			// 주소. 좌표와 묶여 있어 업체가 바꾸지 않는다
	private String operationStatus;	// OPEN, UNKNOWN, CLOSED
	private Date updatedAt;			// 최종 수정 (시설 · 상세 중 늦은 쪽)
	private String foodType;		// 업종 (50바이트)
	private String introText;		// 식당 소개 (1000바이트)
	private String parkingText;		// 주차 안내 (500바이트)

}
