package com.hankki.app.admin.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

//데이터 수집 관리: API 출처 하나의 요약 (TestMain admin/api/list.jsp의 출처 카드)
@Getter
@Setter
@ToString
public class AdminDataSourceDto {

	private String sourceType;			//RESTAURANT_API · PARKING_API
	private Integer rawCount;			//원천 자료(tblRestaurantApi · tblParkingApi) 건수
	private Integer facilityCount;		//그 출처로 등록된 시설(tblFacility) 수
	private String lastRegisteredAt;	//그 출처의 시설이 마지막으로 등록된 시각. 없으면 null
	private Integer unregisteredCount;	//원천에는 있지만 시설로 등록되지 않은 건수

}
