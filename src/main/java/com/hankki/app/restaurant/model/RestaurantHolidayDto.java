package com.hankki.app.restaurant.model;

import lombok.Data;

@Data
public class RestaurantHolidayDto {	// tblFacilityHoursException의 휴무 한 줄 (날짜 하나)

	private Long hoursExceptionId;
	private String applyDay;	// yyyy-MM-dd
	private String noticeText;	// 휴무 사유 (없으면 null)

}
