package com.hankki.app.admin.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

//업체 권한 회수 요청 (F-03-03: 입력은 계정, 회수 사유)
@Getter
@Setter
@ToString
public class AdminBusinessRevokeRequest {

	private Long applicationId;		//승인된 신청 번호 (어느 계정 · 시설의 권한인지)
	private String revokedReason;
	private Long adminMemberId;		//처리한 관리자 번호(세션). 폼으로 받지 않고 Controller가 넣음

}
