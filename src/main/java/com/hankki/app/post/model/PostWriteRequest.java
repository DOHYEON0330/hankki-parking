package com.hankki.app.post.model;

import lombok.Data;

@Data
public class PostWriteRequest {	// 글쓰기 폼에서 받는 값

	private String type;	// question, share
	private String title;	// 제목
	private String content;	// 본문

}
