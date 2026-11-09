package com.hankki.app.restaurant.model;

import lombok.Data;

@Data
public class RestaurantViewPathDto {	// 이번 달 상세 조회 유입 경로 (tblFacilityViewLogs.view_path)

	private String viewPath;	// MAP, SEARCH, NEARBY, ETC
	private long views;
	private int percent;		// 서비스가 채운다

	public String getLabel() {
		if ("MAP".equals(viewPath)) return "지도";
		if ("SEARCH".equals(viewPath)) return "검색";
		if ("NEARBY".equals(viewPath)) return "주변 장소";
		return "기타";
	}

}
