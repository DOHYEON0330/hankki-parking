package com.hankki.app.admin.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class AdminBusinessManagerSearchRequest {

	private String keyword;
	private String status;
	private String facilityType;
	
}
