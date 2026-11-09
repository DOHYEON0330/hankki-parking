package com.hankki.app.parking.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class ParkingDrawingDto {
	private String drawingId;
	private String parkingId;
	private String floorName;
	private String floorOrder;
	private String drawingName;
	private String width;
	private String height;
}
