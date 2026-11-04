package com.hankki.app.admin.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString(callSuper = true)
public class AdminFacilitySearchRequest extends AdminListQuery {

	private String facilityType;	//탭: RESTAURANT(맛집) · PARKING(주차장). 비면 RESTAURANT
	private String districtName;	//구
	private String usableFlag;		//서비스 노출: Y · N
	private String manager;			//담당 업체: linked(연결됨) · unlinked(미연결)
	private String keyword;			//이름 · 주소 · 시설 번호
	private String dataStatus;		//운영 상태: normal(운영 중) · check(운영 확인 필요)
	private String fresh;			//주차 현황: valid · expired · empty(도면만 있음) · none(도면 없음)

}
