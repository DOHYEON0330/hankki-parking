package com.hankki.app.restaurant.model;

import java.util.Date;

import lombok.Data;

@Data
public class RestaurantReviewDto {	// 내 식당 리뷰 한 개와 내가 보낸 마지막 요청

	private Long reviewId;
	private String nickname;
	private int score;
	private String content;			// 앞 1000자
	private String hiddenFlag;		// 관리자가 숨겼으면 Y
	private Date createdAt;
	private String requestType;		// 내 마지막 요청 종류 (없으면 null)
	private String requestStatus;	// PENDING, APPROVED, REJECTED

	public boolean isRequestable() {	// 공개 중이고 검토 대기 요청이 없을 때만 새 요청
		return "N".equals(hiddenFlag) && !"PENDING".equals(requestStatus);
	}

}
