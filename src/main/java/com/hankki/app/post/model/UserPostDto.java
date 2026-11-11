package com.hankki.app.post.model;

import lombok.Data;

@Data
public class UserPostDto {	// 이용자 화면에서 쓰는 게시글 (관리자 화면은 PostDto를 쓴다)

	private Long postId;		// 게시글 번호
	private String loginId;		// 작성자 아이디 (본인 글 확인용)
	private String nickname;	// 작성자 닉네임 (탈퇴하면 '탈퇴 회원')
	private String authorBlockedFlag;	// 작성자가 지금 차단 상태면 Y (탈퇴 회원은 N)
	private String postType;	// QUESTION, SHARE
	private String title;		// 제목
	private String content;		// 본문
	private Long viewCount;		// 조회 수
	private Long commentCount;	// 댓글 수
	private String createdAt;	// 작성일
	private String updatedAt;	// 수정일

	public String getBoardType() {	// 주소에 쓰는 게시판 값
		return "SHARE".equals(postType) ? "share" : "question";
	}

	public String getTypeName() {	// 화면에 보여 줄 게시판 이름
		return "SHARE".equals(postType) ? "공유" : "질문";
	}

}
