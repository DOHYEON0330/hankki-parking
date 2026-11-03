package com.hankki.app.admin.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class AdminBusinessReviewRequest {

	private Long applicationId;
	private String reviewNote;
	
}
