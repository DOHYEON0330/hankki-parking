package com.hankki.app.review.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.hankki.app.point.service.PointGrantService;
import com.hankki.app.review.mapper.UserReviewMapper;
import com.hankki.app.review.model.UserReviewDto;
import com.hankki.app.review.model.UserReviewLastDto;
import com.hankki.app.review.model.UserReviewSummaryDto;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserReviewService {

	private static final int MAX_CONTENT = 1000;	// 내 활동의 리뷰 수정과 같은 기준

	private final UserReviewMapper userReviewMapper;
	private final ReviewPhotoStorageService reviewPhotoStorageService;
	private final PointGrantService pointGrantService;

	public List<UserReviewDto> findReviews(Long facilityId, Long memberId) {	// 식당 상세의 리뷰 목록 (F-25-01)
		return userReviewMapper.findReviews(facilityId, memberId);
	}

	@Transactional(rollbackFor = Exception.class)	// 리뷰, 사진, 포인트를 함께 저장한다
	public UserReviewSummaryDto write(Long facilityId, Long memberId, Integer score, String content, MultipartFile photo) {	// 리뷰 저장 (F-25-02)
		String text = content == null ? "" : content.replace("\r\n", "\n").replace('\r', '\n').trim();
		if (score == null || score < 1 || score > 5) throw new IllegalArgumentException("별점을 1~5점 중에서 골라 주세요.");
		if (text.isEmpty()) throw new IllegalArgumentException("리뷰 내용을 입력해 주세요.");
		if (text.length() > MAX_CONTENT) throw new IllegalArgumentException("리뷰는 1,000자까지 쓸 수 있어요.");

		UserReviewLastDto last = userReviewMapper.findLastReview(facilityId, memberId);
		if (last != null && last.getRemainDays() > 0) {
			throw new IllegalStateException(last.getRemainDays() + "일 뒤에 이 식당의 새 리뷰를 쓸 수 있어요.");
		}

		// 직전 리뷰 번호를 키로 쓴다. 같은 때 두 번 들어와도 UNIQUE 제약이 두 번째를 막는다
		String requestKey = "REVIEW:" + facilityId + ":" + (last == null ? 0 : last.getReviewId());
		String photoPath = reviewPhotoStorageService.store(photo);	// 잘못된 사진은 리뷰를 저장하기 전에 거절한다
		long earnedPoint;
		try {
			Long reviewId = userReviewMapper.nextReviewId();
			if (userReviewMapper.insertReview(reviewId, facilityId, memberId, score, text, requestKey) == 0) {
				throw new IllegalStateException("리뷰를 쓸 수 없어요. 식당과 계정 상태를 확인해 주세요.");
			}
			if (photoPath != null) {
				String fileName = photoPath.substring(photoPath.lastIndexOf('/') + 1);
				userReviewMapper.insertPhoto(userReviewMapper.nextPhotoId(), reviewId, memberId, fileName, photoPath, photo.getContentType(), photo.getSize());
			}
			earnedPoint = pointGrantService.grantForReview(memberId, reviewId);	// F-30-01
		} catch (RuntimeException e) {
			reviewPhotoStorageService.delete(photoPath);	// 저장하지 못한 리뷰의 사진 파일을 남기지 않는다
			throw e;
		}
		UserReviewSummaryDto summary = userReviewMapper.findSummary(facilityId);	// 평균 별점과 리뷰 수는 저장된 리뷰에서 다시 계산한다
		summary.setEarnedPoint(earnedPoint);
		return summary;
	}

}
