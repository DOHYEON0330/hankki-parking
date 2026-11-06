package com.hankki.app.facility.model;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class MapFacilityPageDto {	// 지도 화면이 한 번에 받는 시설

	private final List<FacilityDto> facilities;
	private final boolean moreFoods;	// 조건에 맞는 식당이 더 있다
	private final boolean moreParks;	// 조건에 맞는 주차장이 더 있다

}
