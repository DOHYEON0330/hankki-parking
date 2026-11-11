package com.hankki.app.inquiry.model;

import lombok.Data;

@Data
public class UserSuggestionReplyDto {	// 이용자 화면에 보여 줄 관리자 답변

	private String content;		// 답변 내용
	private String createdAt;	// 답변일

}
