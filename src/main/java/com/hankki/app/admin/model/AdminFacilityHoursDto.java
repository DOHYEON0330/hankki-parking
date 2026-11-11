package com.hankki.app.admin.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

//시설 운영시간 한 줄 (tblFacilityHours)
@Getter
@Setter
@ToString
public class AdminFacilityHoursDto {

	private String dayType;			//MON ~ SUN, HOLIDAY
	private String startTime;		//HH:MI
	private String endTime;
	private Integer endDayOffset;	//1이면 다음 날 끝남
	private String closedFlag;		//Y면 휴무
	private String allDayFlag;		//Y면 24시간

}
