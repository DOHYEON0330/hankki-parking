package com.hankki.app.restaurant.model;

import lombok.Data;

@Data
public class RestaurantHourlyDto {	// 시간대별 회원 제보 (홈 그래프). 제보가 없는 시간은 행이 없다

	private Integer reportHour;		// 0 ~ 23 (H2에서 hour가 예약어라 이름을 바꿨다)
	private Double crowdScore;		// 혼잡도 평균 (여유 1 · 보통 2 · 혼잡 3). 혼잡도 제보가 없으면 null
	private Integer waitMinutes;	// 대기시간 평균(분). 대기시간 제보가 없으면 null
	private Integer reports;		// 그 시간 인정 제보 수

	public Integer getHour() { return reportHour; }

	/** 지도와 같은 경계로 대표값을 정한다 (facility.xml reportCrowdLevel) */
	public String getLevel() {
		if (crowdScore == null) return null;
		return crowdScore <= 1.66 ? "LOW" : crowdScore <= 2.33 ? "MEDIUM" : "HIGH";
	}

}
