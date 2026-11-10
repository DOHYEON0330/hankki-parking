package com.hankki.app.restaurant.model;

import lombok.Data;

@Data
public class RestaurantServiceDto {	// 시설 조건 (단체석, 유아용 의자 …). 지도 필터에 쓰인다

	private Long serviceId;
	private String serviceName;
	private boolean selected;	// 이 식당이 고른 조건인지

	/** 업체 화면에 보이는 이름 (시안 food/info.do 글자). DB 이름은 지도 필터가 찾는 값이라 그대로 둔다 */
	private static final java.util.Map<String, String> LABELS = java.util.Map.of(
			"개별 룸", "룸", "유아용 의자", "아기 의자", "유모차", "유모차 진입", "반려동물", "반려동물 동반");

	public String getLabel() {
		return serviceName == null ? null : LABELS.getOrDefault(serviceName, serviceName);
	}

}
