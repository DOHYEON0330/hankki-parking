package com.hankki.app.parking.model;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ParkingDrawingSaveRequest {
    private String parkingId;					//저장할 도면의 주차장 PK
    private List<String> deletedDrawingIds;		//저장할 도면에서 삭제된 층
    private List<DrawingSaveRequest> drawings;	//저장할 도면의 층 리스트
}
