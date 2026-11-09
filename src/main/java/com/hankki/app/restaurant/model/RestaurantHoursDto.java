package com.hankki.app.restaurant.model;

import java.util.LinkedHashMap;
import java.util.Map;

import lombok.Data;

@Data
public class RestaurantHoursDto {	// tblFacilityHours 한 줄 (요일 하나)

	/** 화면 순서와 이름. DB의 day_type 값을 그대로 쓴다 */
	public static final Map<String, String> DAYS = new LinkedHashMap<>();
	static {
		DAYS.put("MON", "월요일"); DAYS.put("TUE", "화요일"); DAYS.put("WED", "수요일"); DAYS.put("THU", "목요일");
		DAYS.put("FRI", "금요일"); DAYS.put("SAT", "토요일"); DAYS.put("SUN", "일요일"); DAYS.put("HOLIDAY", "공휴일");
	}

	private String dayType;		// MON ~ SUN, HOLIDAY
	private String startTime;	// HH:MM
	private String endTime;		// HH:MM
	private Integer endDayOffset;	// 다음 날 새벽에 끝나면 1
	private String closedFlag;	// 휴무 Y
	private String allDayFlag;	// 24시간 Y

	public String getLabel() {
		return DAYS.getOrDefault(dayType, dayType);
	}

	/** 화면 선택값: OPEN(시간 입력) · CLOSED(휴무) · ALLDAY(24시간) · NONE(정보 없음) */
	public String getMode() {
		if ("Y".equals(allDayFlag)) return "ALLDAY";
		if ("Y".equals(closedFlag)) return "CLOSED";
		if (startTime != null || endTime != null) return "OPEN";
		return "NONE";
	}

	/** 이용자에게 보이는 글 (예: 11:30 ~ 22:00, 휴무, 24시간) */
	public String getText() {
		switch (getMode()) {
			case "ALLDAY": return "24시간";
			case "CLOSED": return "휴무";
			case "OPEN": return (startTime == null ? "?" : startTime) + " ~ " + (endTime == null ? "?" : endTime)
					+ (endDayOffset != null && endDayOffset > 0 ? " (다음 날)" : "");
			default: return "정보 없음";
		}
	}

	public static RestaurantHoursDto empty(String dayType) {
		RestaurantHoursDto row = new RestaurantHoursDto();
		row.setDayType(dayType);
		row.setEndDayOffset(0);
		row.setAllDayFlag("N");
		return row;
	}

}
