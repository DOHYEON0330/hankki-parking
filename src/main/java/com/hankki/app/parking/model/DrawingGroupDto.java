package com.hankki.app.parking.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class DrawingGroupDto {
	private String drawingGroupId;
	private String drawingId;
	private String groupName;
	private String posX;
	private String posY;
	private String width;
	private String height;
	private String angle;
}
