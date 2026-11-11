package com.hankki.app.facility.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class FacilityHoursDto {
	private String hoursId;           // NUMBER(19) - 시설 운영시간 번호
    private String facilityId;        // NUMBER(19) - 시설 번호
    private String dayType;         // VARCHAR2(10) - 요일 구분
    private String startTime;       // VARCHAR2(5) - 시작 시간
    private String endTime;         // VARCHAR2(5) - 종료 시간
    private String endDayOffset;   // NUMBER(1) - 종료일 차이
    private String closedFlag;      // CHAR(1) - 휴무 여부
    private String allDayFlag;      // CHAR(1) - 24시간 여부
    private String createdAt;         // DATE - 등록일
    private String updatedAt;         // DATE - 수정일
    private String usableFlag;      // CHAR(1) - 사용 여부
    private String createdBy;         // NUMBER(19) - 등록자
    private String updatedBy;         // NUMBER(19) - 수정자
}
