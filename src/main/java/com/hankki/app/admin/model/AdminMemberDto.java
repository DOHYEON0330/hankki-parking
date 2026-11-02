package com.hankki.app.admin.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class AdminMemberDto {

	private Long memberId; 
	private String loginId;
	private String nickname;
	private String memberName;
	private String email;
	private String phone;
	private String profilePath;
	private String blockedFlag;
	private String blockReason;
	private String blockedAt;
	private String withdrawnFlag;
	private String withdrawnAt;
	private Long pointBalance;
	private String createdAt;
	private String updatedAt;
	private String usableFlag;
	private Long createdBy;
	private Long updatedBy;
	
}
