package com.hankki.app.admin.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class AdminMemberBlockRequest {

	private Long memberId;
	private String blockReason;
	private String unblockReason;
	private Long adminMemberId;		//처리한 관리자 번호(세션). 폼으로 받지 않고 Controller가 넣음
	
}
