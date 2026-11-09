package com.hankki.app.restaurant.model;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class RestaurantReviewStatsDto {	// 리뷰 화면 위 숫자

	private long visibleCount;		// 공개 리뷰
	private BigDecimal avgScore;	// 공개 리뷰 평균
	private long monthNew;			// 이번 달 새 리뷰
	private long hiddenCount;		// 숨김 리뷰
	private long pending;			// 검토 중인 내 요청
	private long approved;			// 승인(숨김)된 요청
	private long rejected;			// 반려된 요청

}
