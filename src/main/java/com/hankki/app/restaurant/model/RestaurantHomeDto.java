package com.hankki.app.restaurant.model;

import java.math.BigDecimal;
import java.util.Date;

import lombok.Data;

@Data
public class RestaurantHomeDto {	// 내 식당 홈 숫자. 모두 실제 DB 집계이며 시연용 값을 넣지 않는다

	private String foodType;		// 업종
	private BigDecimal avgScore;	// 공개 리뷰 평균 별점
	private long reviewCount;		// 공개 리뷰 수
	private long monthReviews;		// 이번 달 새 리뷰
	private long monthViews;		// 이번 달 상세 조회
	private long lastMonthViews;	// 지난달 상세 조회
	private long todayViews;		// 오늘 상세 조회
	private long todayChats;		// 오늘 그룹톡 메시지
	private long todayReports;		// 오늘 회원 현장 제보
	private long menuCount;			// 사용 중인 메뉴
	private Date menuUpdatedAt;		// 메뉴를 마지막으로 바꾼 때
	private long newsCount;			// 공개 소식
	private Date newsLatestAt;		// 최근 소식
	private long pendingRequests;	// 관리자 검토 대기 중인 리뷰 요청

	/** 지난달 대비 증감 % (지난달이 0이면 null) */
	public Integer getViewChange() {
		if (lastMonthViews == 0) return null;
		return (int) Math.round((monthViews - lastMonthViews) * 100.0 / lastMonthViews);
	}

}
