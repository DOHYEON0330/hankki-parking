package com.hankki.app.admin.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

//서비스 노출(사용 상태) 바꾸기
@Getter
@Setter
@ToString
public class AdminFacilityUsableRequest {

	private Long facilityId;
	private String usableFlag;	//Y(사용) · N(미사용)
	private Long adminMemberId;	//처리한 관리자 번호(세션). 폼으로 받지 않고 Controller가 넣음

}
