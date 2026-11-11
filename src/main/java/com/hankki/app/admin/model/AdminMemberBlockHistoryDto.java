package com.hankki.app.admin.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class AdminMemberBlockHistoryDto {

	private Long historyId;
	private String actionType;		//BLOCK 또는 UNBLOCK
	private String reason;
	private String createdAt;
	private String adminLoginId;	//처리한 관리자 아이디
	
}
