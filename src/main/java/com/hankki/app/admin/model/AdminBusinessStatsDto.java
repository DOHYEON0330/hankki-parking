package com.hankki.app.admin.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class AdminBusinessStatsDto {

	private Long pendingCount;			//승인 대기
	private Long sameFacilityCount;		//대기 중 같은 시설에 겹친 신청
	private Long restaurantCount;		//연결된 식당 업체
	private Long parkingCount;			//연결된 주차장 업체
	private Long rejectedCount;			//이번 달 반려
	private Long revokedCount;			//이번 달 회수
	private Long managerCount;			//업체 계정 목록 전체

}
