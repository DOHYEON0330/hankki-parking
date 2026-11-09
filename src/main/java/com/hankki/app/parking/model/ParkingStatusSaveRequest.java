package com.hankki.app.parking.model;

import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ParkingStatusSaveRequest {
    private String parkingId;
    private String inputMode;
    private Integer freeSpaces;
    private String hasFreeSpace;
    private List<ParkingSpaceStatusRequest> spaces;

}
