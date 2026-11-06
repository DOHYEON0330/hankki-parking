package com.hankki.app.admin.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class AdminFacilityOperationRequest {

	private Long facilityId;
	private String operationStatus;	//OPEN(운영) · UNKNOWN(확인 필요) · CLOSED(폐업)
	private Long adminMemberId;	//처리한 관리자 번호(세션). 폼으로 받지 않고
}
