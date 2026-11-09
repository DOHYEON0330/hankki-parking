package com.hankki.app.facility.model;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class MapFacilityFilter {	// 지도 화면에서 고른 필터. SQL에서 200곳을 고르기 전에 적용한다

	private final boolean openOnly;				// 영업 중, 지금 운영 중
	private final boolean highRate;				// 평점 4.5 이상
	private final List<String> serviceNames;	// 단체석 같은 식당 서비스 이름
	private final boolean freeOnly;				// 무료 주차
	private final boolean largeCarOnly;			// 대형차

}
