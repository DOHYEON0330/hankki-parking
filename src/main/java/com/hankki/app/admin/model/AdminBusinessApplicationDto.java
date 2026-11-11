package com.hankki.app.admin.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class AdminBusinessApplicationDto {

	private Long applicationId;
	private Long facilityId;
	private Long memberId;
	private String placeType;
	private String proofNote;
	private String approvalStatus;
	private String reviewNote;
	private String reviewedAt;
	private String approvedAt;
	private String revokedReason;
	private String revokedAt;
	private String createdAt;
	
	private String loginId;
	private String nickname;
	private String withdrawnFlag;
	private String facilityName; 
	private String address;
	
	private String memberName;
	private String blockedFlag;
	private String facilityUsableFlag;
	private Integer facilityManagerCount;
	private String facilityManagerLoginId;
	private String memberFacilityName;
	private Integer samePendingCount;

	private String processedAt;
	private String processorLoginId;

	private Integer memberRoleId;	//신청자의 지금 역할(tblAuth). 없으면 null = 일반 회원
}
