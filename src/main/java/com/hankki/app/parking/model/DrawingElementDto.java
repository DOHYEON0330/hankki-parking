package com.hankki.app.parking.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class DrawingElementDto {
	private String elementId; //pk
	private String drawingId; //도면 번호
	private String drawingGroupId; //배치 요소 그룹 번호
	private String elementTypeId; //요소 종류 번호
	private String spaceType;
	private String angle;
	private String spaceNumber;
	private String height;
	private String width;
	private String displayName;
	private String posX;
	private String posY;
}
