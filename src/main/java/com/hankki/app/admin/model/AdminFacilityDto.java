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
}
