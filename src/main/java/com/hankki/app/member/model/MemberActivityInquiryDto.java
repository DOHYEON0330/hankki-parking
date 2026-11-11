package com.hankki.app.member.model;

import lombok.Data;

@Data
public class MemberActivityInquiryDto {	// 내 활동의 건의 한 줄

	private Long inquiryId;		// 건의 번호
	private String title;		// 제목
	private boolean open;		// 공개 여부
	private String answer;		// 최신 관리자 답변 (없으면 null)
	private String createdAt;	// 작성일
	private String updatedAt;	// 수정일

}
