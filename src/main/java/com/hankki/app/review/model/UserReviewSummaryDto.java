package com.hankki.app.review.model;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class UserReviewSummaryDto {	// 리뷰를 저장한 뒤 화면에 다시 보여 줄 값

	private BigDecimal averageRating;	// 평균 별점
	private Long reviewCount;			// 리뷰 수

}
