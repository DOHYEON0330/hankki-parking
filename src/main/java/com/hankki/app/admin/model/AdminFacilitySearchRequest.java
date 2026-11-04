package com.hankki.app.admin.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class AdminFacilitySearchRequest {

	private String facilityType;	//탭: RESTAURANT(맛집) · PARKING(주차장). 비면 RESTAURANT
	private String districtName;	//구
	private String usableFlag;		//서비스 노출: Y · N
	private String manager;			//담당 업체: linked(연결됨) · unlinked(미연결)
	private String keyword;			//이름 · 주소 · 시설 번호

}
