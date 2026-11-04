package com.hankki.app.admin.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class AdminBusinessManagerDto {

	private Long businessManagerId;
	private Long facilityId;
	private Long memberId;
	private String usableFlag;
	private String createdAt;
	private String loginId;
	private String memberName;
	private String blockedFlag;
	private String withdrawnFlag;
	private String facilityName;
	private String facilityType;
	private Long applicationId;
	private String reviewNote;
	private String approvedAt;
	private String processorLoginId;
	private String nickname;		//이 연결을 만든 신청(승인 · 회수). 권한 회수는 신청 상세에서 함

}
