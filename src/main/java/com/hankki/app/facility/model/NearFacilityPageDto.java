package com.hankki.app.facility.model;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class NearFacilityPageDto {	// 고른 시설 주변의 시설

	private final List<FacilityDto> facilities;	// 가까운 순
	private final int total;					// 반경 안 전체 수

}
