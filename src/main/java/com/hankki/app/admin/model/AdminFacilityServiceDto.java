package com.hankki.app.admin.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

//맛집 필터 속성 한 줄: 서비스 항목(tblRestaurantService)과 이 식당이 골랐는지
@Getter
@Setter
@ToString
public class AdminFacilityServiceDto {

	private String serviceName;
	private String selectedFlag;	//Y면 이 식당이 고른 서비스

}
