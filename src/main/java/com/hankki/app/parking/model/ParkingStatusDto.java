package com.hankki.app.parking.model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ParkingStatusDto {
    private String parkingStatusId;
    private String parkingId;
    private String inputMode;
    private Integer freeSpaces;
    private String spaceAvailable;
    private Integer baseSpaces;
    private BigDecimal occupiedRate;
    private String crowdLevel;
    private Timestamp checkedAt;
    private Timestamp validUntil;
    private String createdBy;
}
