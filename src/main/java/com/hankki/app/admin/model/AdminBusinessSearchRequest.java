package com.hankki.app.admin.model;

import lombok.Getter;
import lombok.ToString;
import lombok.Setter;

@Getter
@Setter
@ToString(callSuper = true)
public class AdminBusinessSearchRequest extends AdminListQuery {	// page · size는 AdminListQuery가 가진다

	private String keyword;
	private String status;
	private String placeType;
	private String tab;
	private String period;	//month: 이번 달 반려 · 회수만 본다
	
}
