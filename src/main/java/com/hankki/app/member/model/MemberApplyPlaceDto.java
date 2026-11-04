package com.hankki.app.member.model;

import lombok.Data;

@Data
public class MemberApplyPlaceDto {	// 업체 신청에서 고를 수 있는 시설

	private Long facilityId;		// 시설 번호
	private String facilityType;	// RESTAURANT, PARKING
	private String facilityName;	// 시설 이름
	private String address;			// 주소
	private boolean linked;			// 이미 다른 계정과 연결된 시설인지

}
