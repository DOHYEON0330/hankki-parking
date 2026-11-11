package com.hankki.app.post.model;

import lombok.Data;

@Data
public class UserCommentDto {	// 게시글 상세에서 쓰는 댓글과 답글

	private Long commentId;			// 댓글 번호
	private Long postId;			// 게시글 번호
	private Long parentCommentId;	// 부모 댓글 번호 (답글일 때만)
	private String loginId;			// 작성자 아이디 (본인 댓글 확인용)
	private String nickname;		// 작성자 닉네임 (탈퇴하면 '탈퇴 회원')
	private String authorBlockedFlag;	// 작성자가 지금 차단 상태면 Y (탈퇴 회원은 N)
	private String content;			// 내용 (지워진 댓글이면 null)
	private String createdAt;		// 작성일
	private String updatedAt;		// 수정일
	private String deletedFlag;		// 지워졌지만 답글 때문에 자리만 남은 댓글인지 (Y, N)

	public int getDepth() {			// 화면에서 들여쓸 단계. 답글은 한 단계만 있다
		return parentCommentId == null ? 0 : 1;
	}

	public boolean isDeleted() {
		return "Y".equals(deletedFlag);
	}

}
