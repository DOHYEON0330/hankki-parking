package com.hankki.app.review.model;

import lombok.Data;

@Data
public class UserReviewLastDto {	// 같은 식당에 쓴 마지막 리뷰

	private Long reviewId;		// 리뷰 번호
	private Integer remainDays;	// 새 리뷰를 쓸 수 있을 때까지 남은 날 (0 이하면 쓸 수 있다)

}
