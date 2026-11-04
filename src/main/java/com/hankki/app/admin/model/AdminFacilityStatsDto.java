package com.hankki.app.admin.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

//시설 관리 위쪽 숫자 카드
@Getter
@Setter
@ToString
public class AdminFacilityStatsDto {

	private Integer restaurantTotal;
	private Integer restaurantUsable;
	private Integer parkingTotal;
	private Integer parkingUsable;
	private Integer linkedCount;
	private Integer checkCount;	//담당 업체가 연결된 시설 수

}
