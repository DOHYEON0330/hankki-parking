package com.hankki.app.admin.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

//시설 기본정보 수정 폼 (F-30-01). 좌표는 잘못된 값도 안내하려고 문자열로 받아 서비스에서 검사
@Getter
@Setter
@ToString
public class AdminFacilityUpdateRequest {

	private Long facilityId;
	private String facilityName;
	private String address;
	private String addressDetail;
	private String phone;
	private String latitude;
	private String longitude;
	private Long adminMemberId;	//처리한 관리자 번호(세션). 폼으로 받지 않고
}
