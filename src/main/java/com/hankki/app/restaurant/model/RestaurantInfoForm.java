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

	@Data
	public static class Hours {
		private String dayType;	// MON ~ SUN, HOLIDAY
		private String mode;	// OPEN, CLOSED, ALLDAY, NONE
		private String open;	// HH:MM
		private String close;	// HH:MM
	}

}
