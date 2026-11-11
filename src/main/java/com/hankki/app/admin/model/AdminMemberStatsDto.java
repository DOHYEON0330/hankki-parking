package com.hankki.app.admin.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class AdminMemberStatsDto {

	private Long totalCount;
	private Long generalCount;
	private Long businessCount;
	private Long blockedCount;

}
