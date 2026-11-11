package com.hankki.app.parking.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class ParkingDetailDto {
	private String parkingId;
	private String facilityId;
	private String parkingType;
	private String totalSpaces;
	private String feeText;
	private String baseMinutes;
	private String baseFee;
	private String extraMinutes;
	private String extraFee;
	private String dailyFee;
	private String freeFlag;
	private String largeCarFlag;
	private String guideText;
	private String createdAt;
	private String updatedAt;
	private String usableFlag;
	private String createdBy;
	private String updatedBy;
}
