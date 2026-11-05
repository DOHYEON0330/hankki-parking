package com.hankki.app.admin.support;

//tblAuth.role_id (팀 규칙 2026-11-04). 일반 회원은 tblAuth에 행이 없음
public final class AdminRoles {

	public static final int RESTAURANT = 2;		//음식점 업체
	public static final int PARKING = 3;		//주차장 업체
	public static final int SERVICE_ADMIN = 4;	//서비스 관리자

	private AdminRoles() {
	}

	//업체 신청의 업체 종류(place_type)로 줄 역할 번호. 모르는 종류면 null
	public static Integer forPlaceType(String placeType) {

		if ("RESTAURANT".equals(placeType)) {
			return RESTAURANT;
		}
		if ("PARKING".equals(placeType)) {
			return PARKING;
		}
		return null;
	}

}
