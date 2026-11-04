package com.hankki.app.member.model;

import lombok.Data;

@Data
public class MemberActivityReviewDto {	// 내 활동의 리뷰 한 줄

	private Long reviewId;			// 리뷰 번호
	private String facilityName;	// 식당 이름
	private String foodType;		// 음식 종류
	private Integer score;			// 별점
	private String content;			// 내용
	private boolean hidden;			// 관리자가 숨긴 리뷰인지
	private String createdAt;		// 작성일
	private String updatedAt;		// 수정일

}
