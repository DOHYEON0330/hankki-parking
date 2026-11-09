package com.hankki.app.facility.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import lombok.Getter;

@Getter
public class FacilityOpenAt {	// 영업 여부를 판단할 서버 시각. SQL이 운영시간의 요일, 시간 글자와 그대로 비교한다 (F-10-01)

	private static final String[] DAYS = { "MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN" };
	private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

	private final String today;		// 오늘 요일
	private final String yesterday;	// 어제 요일. 자정을 넘긴 영업을 찾을 때 쓴다
	private final String time;		// 지금 시각 (HH:mm)

	public FacilityOpenAt() {
		this(LocalDateTime.now());
	}

	public FacilityOpenAt(LocalDateTime at) {
		int day = at.getDayOfWeek().getValue();	// 월요일이 1, 일요일이 7
		today = DAYS[day - 1];
		yesterday = DAYS[(day + 5) % 7];
		time = at.format(TIME);
	}

}
