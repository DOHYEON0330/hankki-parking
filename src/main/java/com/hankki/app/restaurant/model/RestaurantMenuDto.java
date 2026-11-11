package com.hankki.app.restaurant.model;

import java.util.Date;

import lombok.Data;

@Data
public class RestaurantMenuDto {	// tblRestaurantMenu 한 행

	private Long menuId;			// 메뉴 번호
	private Long restaurantId;		// 식당 번호
	private String menuName;		// 메뉴 이름 (필수, 100바이트)
	private Long price;				// 가격 (선택, 모르면 비워 둔다)
	private String description;		// 설명 (선택, 500바이트)
	private String filePath;		// 메뉴 사진 주소 (/uploads/restaurants/...). 없으면 null
	private Integer sortOrder;		// 표시 순서. 작을수록 위
	private Date createdAt;			// 등록일
	private Date updatedAt;			// 수정일
	private Long memberId;			// 저장하는 회원 번호 (created_by / updated_by)

}
