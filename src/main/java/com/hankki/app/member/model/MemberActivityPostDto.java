package com.hankki.app.member.model;

import lombok.Data;

@Data
public class MemberActivityPostDto {	// 내 활동의 게시글 한 줄

	private Long postId;		// 게시글 번호
	private String postType;	// QUESTION, SHARE
	private String title;		// 제목
	private Long commentCount;	// 보이는 댓글 수
	private boolean hidden;		// 관리자가 숨긴 글인지
	private String createdAt;	// 작성일
	private String updatedAt;	// 수정일

}
