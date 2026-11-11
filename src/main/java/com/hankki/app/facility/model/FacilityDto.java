package com.hankki.app.facility.model;

import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FacilityDto {
    private Long facilityId;
    private String facilityType;
    private String facilityName;
    private String address;
    private String phone;
    private String districtName;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String fileName;		// 주차장 업체가 올린 대표 사진 원래 이름
    private String filePath;		// 대표 사진 주소
    private String operationStatus;
    private String openNow;			// 지금 영업 중이면 Y, 아니면 N, 운영시간을 모르면 null
    private BigDecimal averageRating;
    private Long reviewCount;
    private String operationHours;
    private String feeText;
    private String freeFlag;
    private String largeCarFlag;
    private String restaurantServices;
    private String foodType;		// 업체가 저장한 업종
    private String introText;		// 업체가 저장한 식당 소개
    private String parkingText;		// 업체가 저장한 주차 안내
    private String reportCrowdLevel;
    private Long reportMemberCount;
    private Long reportWaitMinutes;
    private Long reportSeatYes;
    private Long reportSeatNo;
    private String reportLastTime;
    private String parkingSpaceAvailable;
    private Long parkingFreeSpaces;
    private Long parkingBaseSpaces;
    private String parkingCrowdLevel;
    private BigDecimal parkingOccupiedRate;	// 서버가 업체 현황으로 계산한 점유율
    private java.util.Date parkingUpdatedAt;
    private java.util.Date parkingValidUntil;
    private Long parkingUpdatedMinutes;
    private Long parkingExpiresAt;
    private boolean parkingStatusExpired;
}
