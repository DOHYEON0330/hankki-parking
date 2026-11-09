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
    private String operationStatus;
    private BigDecimal averageRating;
    private Long reviewCount;
    private String operationHours;
    private String feeText;
    private String freeFlag;
    private String largeCarFlag;
    private String restaurantServices;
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
    private java.util.Date parkingUpdatedAt;
    private java.util.Date parkingValidUntil;
    private Long parkingUpdatedMinutes;
    private Long parkingExpiresAt;
    private boolean parkingStatusExpired;
}
