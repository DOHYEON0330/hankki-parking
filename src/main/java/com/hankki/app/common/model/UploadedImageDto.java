package com.hankki.app.common.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UploadedImageDto {	// DB에 저장한 사진 한 장
	private String filePath;	// 화면에서 부르는 사진 주소
	private String contentType;	// 파일 형식
	private Long fileSize;		// 파일 크기
	private byte[] imageData;	// 사진 내용
}
