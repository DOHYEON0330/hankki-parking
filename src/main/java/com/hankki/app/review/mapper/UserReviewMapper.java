package com.hankki.app.review.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.hankki.app.review.model.UserReviewDto;
import com.hankki.app.review.model.UserReviewLastDto;
import com.hankki.app.review.model.UserReviewSummaryDto;

@Mapper
public interface UserReviewMapper {

	List<UserReviewDto> findReviews(@Param("facilityId") Long facilityId, @Param("memberId") Long memberId);	// 비회원이면 memberId는 null이다
	UserReviewLastDto findLastReview(@Param("facilityId") Long facilityId, @Param("memberId") Long memberId);	// 쓴 적이 없으면 null을 돌려준다
	UserReviewSummaryDto findSummary(@Param("facilityId") Long facilityId);
	Long findFacilityId(@Param("reviewId") Long reviewId);
	int countVisiblePhoto(@Param("fileName") String fileName);	// 지우거나 숨긴 리뷰의 사진은 세지 않는다

	Long nextReviewId();
	int insertReview(@Param("reviewId") Long reviewId, @Param("facilityId") Long facilityId, @Param("memberId") Long memberId,
			@Param("score") Integer score, @Param("content") String content, @Param("requestKey") String requestKey);	// 쓸 수 없는 시설이나 회원이면 0을 돌려준다

	Long nextPhotoId();
	int insertPhoto(@Param("photoId") Long photoId, @Param("reviewId") Long reviewId, @Param("memberId") Long memberId,
			@Param("fileName") String fileName, @Param("filePath") String filePath,
			@Param("fileType") String fileType, @Param("fileSize") Long fileSize);
	int hidePhotos(@Param("reviewId") Long reviewId, @Param("memberId") Long memberId);	// 파일과 기록은 남기고 쓰지 않음으로 바꾼다

}
