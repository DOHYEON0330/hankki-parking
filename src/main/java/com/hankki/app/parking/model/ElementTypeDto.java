package com.hankki.app.parking.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class ElementTypeDto {
	private String elementTypeId;
	private String elementName;
	private String elementCode;
	private String baseWidth;
	private String baseHeight;
	private String sortOrder;
}
