package com.hankki.app.restaurant.model;

import lombok.Data;

@Data
public class RestaurantOwnerDto {	// 로그인한 음식점 업체 계정이 담당하는 식당. 업체 화면 사이드바(fdto)도 이 값을 쓴다

	private Long memberId;			// 회원 번호 (세션 값)
	private String nickname;		// 회원 닉네임 (홈 인사말)
	private Long businessManagerId;	// 업체 관리자 정보 번호 (리뷰 요청에 쓴다)
	private Long facilityId;		// 시설 번호
	private String facilityType;	// RESTAURANT
	private String facilityName;	// 식당 이름
	private String address;			// 주소
	private String phone;			// 연락처
	private String operationStatus;	// OPEN, UNKNOWN, CLOSED
	private String filePath;		// 대표 사진 위치 (없으면 이름 첫 글자)
	private Long restaurantId;		// 식당 상세 번호. 없으면 메뉴 · 소식 · 소개를 저장할 수 없다

	/** 사진이 없을 때 보이는 첫 글자. '#다모토리'처럼 기호로 시작하면 처음 나오는 글자 · 숫자를 쓴다 */
	public String getInitial() {
		if (facilityName == null) return "";
		int fallback = -1;
		for (int i = 0; i < facilityName.length(); ) {
			int cp = facilityName.codePointAt(i);
			if (Character.isLetterOrDigit(cp)) return new String(Character.toChars(cp));
			if (fallback < 0 && !Character.isWhitespace(cp)) fallback = cp;
			i += Character.charCount(cp);
		}
		return fallback < 0 ? "" : new String(Character.toChars(fallback));
	}

}
