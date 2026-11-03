package com.hankki.app.admin.model;

import lombok.Getter;
import lombok.ToString;
import lombok.Setter;

@Getter
@Setter
@ToString
public class AdminBusinessSearchRequest {

	private String keyword;
	private String status;
	private String placeType;
	private String tab;
	
}
