package com.hankki.app.restaurant.model;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class RestaurantInfoForm {	// 식당 정보 저장 폼. 시설 번호는 받지 않고 세션으로 정한다

	private String facilityName;
	private String phone;
	private String operationStatus;
	private String foodType;
	private String introText;
	private String parkingText;
	private List<Hours> hours = new ArrayList<>();	// hours[0].dayType 처럼 받는다
	private List<Long> services = new ArrayList<>();	// 체크한 시설 조건 번호 (아무것도 안 고르면 빈 목록)
	private boolean servicesShown;	// 화면에 조건 칸이 있었는지. 없던 저장 요청이 조건을 모두 지우지 않게 한다
	private List<Special> specials = new ArrayList<>();	// 특별 휴무일 specials[0].from 처럼 받는다
	private boolean specialsShown;	// 화면에 특별 휴무일 칸이 있었는지. 없던 저장 요청이 휴무일을 모두 지우지 않게 한다

	@Data
	public static class Special {	// 하루면 from = to
		private String from;	// yyyy-MM-dd
		private String to;		// yyyy-MM-dd
		private String why;		// 휴무 사유 (선택)
	}

	@Data
	public static class Hours {
		private String dayType;	// MON ~ SUN, HOLIDAY
		private String mode;	// OPEN, CLOSED, ALLDAY, NONE
		private String open;	// HH:MM
		private String close;	// HH:MM
	}

}
