package com.hankki.app.inquiry.model;

import lombok.Data;

@Data
public class InquiryWriteRequest {	// 건의 폼에서 받는 값

	private String title;	// 제목
	private String content;	// 내용
	private boolean open;	// 공개 여부

}
