package com.hankki.app.review.model;

import lombok.Data;

@Data
public class UserReviewDto {	// 식당 상세에 보여 줄 리뷰 한 줄 (F-25-01)

	private Long reviewId;		// 리뷰 번호
	private Integer score;		// 별점
	private String content;		// 내용
	private String nickname;	// 작성자 표시 이름 (탈퇴하면 '탈퇴 회원')
	private String authorBlockedFlag;	// 작성자가 지금 차단 상태면 Y (탈퇴 회원은 N)
	private String createdAt;	// 작성일
	private String updatedAt;	// 수정일
	private String photoPath;	// 사진 주소
	private boolean mine;		// 지금 보는 회원이 쓴 리뷰인지

}
