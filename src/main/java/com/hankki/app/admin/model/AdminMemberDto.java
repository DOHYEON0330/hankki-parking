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
	private String blockedFlag;
	private String blockReason;
	private String blockedAt;
	private String withdrawnFlag;
	private String withdrawnAt;
	private Long pointBalance;
	private Integer roleId;
	private Integer postCount;
	private Integer commentCount;
	private Integer reviewCount;
	private Integer reportCount;
	private String lastGrant;
	private String lastUse;
	private String createdAt;
	private String updatedAt;
	
}
