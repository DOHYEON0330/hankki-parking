package com.hankki.app.restaurant.model;

import java.util.Date;

import lombok.Data;

@Data
public class RestaurantNewsDto {	// tblRestaurantNews 한 행

	private Long newsId;
	private Long restaurantId;
	private String title;		// 200바이트
	private String content;		// CLOB. 화면에서 1000자까지
	private Date createdAt;
	private Date updatedAt;
	private Long memberId;		// 저장하는 회원 (created_by / updated_by)

}
