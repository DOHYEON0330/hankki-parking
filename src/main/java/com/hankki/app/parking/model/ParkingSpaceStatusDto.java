package com.hankki.app.parking.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ParkingSpaceStatusDto {
    private String elementId;
    private String spaceStatus;
    private Long changeNo;
    private String spaceStatusId;
}
