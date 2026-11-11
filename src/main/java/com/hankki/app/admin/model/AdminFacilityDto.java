package com.hankki.app.admin.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class AdminFacilityDto {

	//tblFacility
	private Long facilityId;
	private String facilityType;
	private String facilityName;
	private String address;
	private String addressDetail;
	private String districtName;
	private Double latitude;
	private Double longitude;
	private String phone;
	private String operationStatus;
	private String usableFlag;
	private String apiSourceType;
	private String apiSourceId;
	private String createdAt;
	private String updatedAt;

	//JOIN · 하위 쿼리
	private String managerLoginId;
	private String updaterLoginId;

	//tblParkingDetail (주차장일 때)
	private String parkingType;
	private Integer totalSpaces;
	private String feeText;
	private Integer baseMinutes;
	private Long baseFee;			//요금은 NUMBER(12)라 Long
	private Integer extraMinutes;
	private Long extraFee;
	private Long dailyFee;
	private String freeFlag;
	private String largeCarFlag;
	private String guideText;

	//tblRestaurantDetail (식당일 때)
	private String foodType;
	private String introText;
	private String parkingText;

	//tblReview 요약 (숨김 · 미사용 리뷰는 빼고 셈)
	private Integer reviewCount;
	private Double reviewAvg;
	private Long viewCount;

	//주차장 업체 현황: tblParkingDrawing · tblParkingStatus (가장 최근 현황 1건)
	private Integer drawingCount;
	private String drawingSavedAt;
	private String statusInputMode;
	private Integer statusFreeSpaces;
	private Integer statusBaseSpaces;
	private Integer statusOccupiedRate;
	private String statusCheckedAt;
	private String statusValidUntil;
	private String statusValid;
	private String statusCrowdLevel;
	private Integer menuCount;		//Y(유효) · N(만료) · null(현황 없음)
}
