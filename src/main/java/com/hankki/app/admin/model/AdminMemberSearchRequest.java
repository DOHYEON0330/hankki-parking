package com.hankki.app.admin.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString(callSuper = true)
public class AdminMemberSearchRequest extends AdminListQuery {

	private String keyword;
	private String status;
	private String role;	//member(일반) · food · park · admin
	private String from;	//가입일 시작
	private String to;		//가입일 끝
	private String field;	//검색 항목: loginId · name · email. 비면 셋 다
	private String sort;	//point(포인트 많은순). 비면 최근 가입순

	public void normalize() {
		normalizePage();
		from = normalizeDate(from);
		to = normalizeDate(to);
	}

}
