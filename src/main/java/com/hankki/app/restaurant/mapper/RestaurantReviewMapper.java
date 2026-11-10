package com.hankki.app.restaurant.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.hankki.app.restaurant.model.RestaurantReviewDto;
import com.hankki.app.restaurant.model.RestaurantReviewRequestDto;
import com.hankki.app.restaurant.model.RestaurantReviewStatsDto;

@Mapper
public interface RestaurantReviewMapper {

	RestaurantReviewStatsDto stats(@Param("facilityId") Long facilityId, @Param("businessManagerId") Long businessManagerId);

	List<RestaurantReviewDto> reviews(@Param("facilityId") Long facilityId, @Param("businessManagerId") Long businessManagerId,
			@Param("show") String show,	// null 전체 · VISIBLE 공개 · MONTH 이번 달 새 리뷰 · HIDDEN 숨김 (요약 카드와 같은 조건)
			@Param("limit") int limit);	// 최신순

	List<RestaurantReviewRequestDto> requests(@Param("businessManagerId") Long businessManagerId,
			@Param("status") String status);	// 내가 보낸 요청, 최신순. null 전체 · PENDING 검토 중 · DONE 처리됨

	RestaurantReviewDto lockReview(@Param("facilityId") Long facilityId, @Param("reviewId") Long reviewId);	// 내 식당 리뷰만. 같은 리뷰 요청이 겹치지 않게 잠근다

	int countPending(@Param("reviewId") Long reviewId, @Param("businessManagerId") Long businessManagerId);	// 검토 대기 중인 내 요청

	int insertRequest(@Param("reviewId") Long reviewId, @Param("businessManagerId") Long businessManagerId,
			@Param("requestType") String requestType, @Param("reason") String reason, @Param("memberId") Long memberId);

}
