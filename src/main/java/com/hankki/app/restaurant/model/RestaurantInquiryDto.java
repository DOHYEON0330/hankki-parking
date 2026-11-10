package com.hankki.app.restaurant.model;

import lombok.Data;

@Data
public class RestaurantInquiryDto {	// 내 식당 > 건의: 내가 쓴 건의 한 줄과 최신 관리자 답변

	private Long inquiryId;
	private String title;
	private String publicFlag;	// Y, N
	private String createdAt;	// yyyy-MM-dd
	private String replyText;	// 최신 답변 (없으면 null)
	private String replyAt;		// yyyy-MM-dd

	public boolean isOpen() {
		return "Y".equals(publicFlag);
	}

	public boolean isAnswered() {
		return replyText != null;
	}

}
