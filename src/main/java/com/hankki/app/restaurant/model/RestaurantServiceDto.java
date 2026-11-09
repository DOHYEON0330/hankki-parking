package com.hankki.app.restaurant.model;

import lombok.Data;

@Data
public class RestaurantServiceDto {	// 시설 조건 (단체석, 유아용 의자 …). 지도 필터에 쓰인다

	private Long serviceId;
	private String serviceName;
	private boolean selected;	// 이 식당이 고른 조건인지

}
