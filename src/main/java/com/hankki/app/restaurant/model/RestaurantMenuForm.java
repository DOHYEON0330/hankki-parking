package com.hankki.app.restaurant.model;

import org.springframework.web.multipart.MultipartFile;

import lombok.Data;

@Data
public class RestaurantMenuForm {	// 메뉴 등록 · 수정 폼에서 받는 값. 식당 번호는 받지 않고 세션으로 정한다

	private String menuName;	// 메뉴 이름
	private String price;		// 가격. 빈칸을 허용하려고 글자로 받아 서버에서 확인한다
	private String description;	// 설명
	private MultipartFile photo;	// 메뉴 사진 (선택, JPG · PNG 2MB)
	private boolean removePhoto;	// 수정할 때 지금 사진을 뺀다

}
