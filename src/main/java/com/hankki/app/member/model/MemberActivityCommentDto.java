package com.hankki.app.member.model;

import lombok.Data;

@Data
public class MemberActivityCommentDto {	// 내 활동의 댓글 한 줄

	private Long commentId;		// 댓글 번호
	private Long postId;		// 원글 번호
	private String postTitle;	// 원글 제목
	private String content;		// 내용
	private boolean hidden;		// 관리자가 숨긴 댓글인지
	private String createdAt;	// 작성일
	private String updatedAt;	// 수정일

}
