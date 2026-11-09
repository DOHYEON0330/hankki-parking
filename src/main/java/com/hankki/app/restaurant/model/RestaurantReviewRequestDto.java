package com.hankki.app.restaurant.model;

import java.util.Date;

import lombok.Data;

@Data
public class RestaurantReviewRequestDto {	// 내가 관리자에게 보낸 리뷰 수정 · 삭제 요청 (tblReviewActionRequest)

	private Long reviewRequestId;
	private Long reviewId;
	private String requestType;		// EDIT, DELETE
	private String reason;
	private String processStatus;	// PENDING, APPROVED, REJECTED
	private String resultNote;		// 관리자 처리 내용
	private Date createdAt;
	private Date processedAt;
	private Integer reviewScore;
	private String reviewContent;	// 대상 리뷰 앞 200자

}
