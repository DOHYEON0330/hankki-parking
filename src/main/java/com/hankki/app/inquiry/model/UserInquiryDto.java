package com.hankki.app.inquiry.model;

import lombok.Data;

@Data
public class UserInquiryDto {	// 이용자 화면에서 쓰는 건의 (관리자 화면은 InquiryDto를 쓴다)

	private Long inquiryId;		// 건의 번호
	private Long memberId;		// 작성자 회원 번호 (본인 확인용)
	private String loginId;		// 작성자 아이디 (화면의 본인 확인용)
	private String nickname;	// 작성자 닉네임 (탈퇴하면 '탈퇴 회원')
	private String title;		// 제목
	private String content;		// 내용
	private String publicFlag;	// 공개 여부 (Y, N)
	private String createdAt;	// 작성일
	private String updatedAt;	// 수정일
	private String answerStatus;	// ANSWERED, WAITING
	private UserSuggestionReplyDto officialReply;	// 관리자 답변

	public boolean isOpen() {
		return "Y".equals(publicFlag);
	}

	public boolean isAnswered() {
		return "ANSWERED".equals(answerStatus);
	}

}
