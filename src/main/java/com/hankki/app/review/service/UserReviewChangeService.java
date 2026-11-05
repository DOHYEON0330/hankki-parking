package com.hankki.app.review.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.hankki.app.member.service.MemberService;
import com.hankki.app.review.mapper.UserReviewMapper;
import com.hankki.app.review.model.UserReviewSummaryDto;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserReviewChangeService {	// 식당 상세에서 본인 리뷰를 고치고 지운다

	private final UserReviewMapper userReviewMapper;
	private final ReviewPhotoStorageService reviewPhotoStorageService;
	private final MemberService memberService;	// 수정과 삭제는 내 활동과 같은 규칙을 쓴다

	@Transactional(rollbackFor = Exception.class)	// 리뷰와 사진을 함께 바꾼다
	public UserReviewSummaryDto update(Long reviewId, Long memberId, Integer score, String content, MultipartFile photo, boolean removePhoto) {	// 본인 리뷰 수정 (F-25-03)
		String photoPath = reviewPhotoStorageService.store(photo);	// 잘못된 사진은 리뷰를 고치기 전에 거절한다
		try {
			if (!memberService.updateReview(memberId, reviewId, score, content)) throw new IllegalStateException("수정할 수 없는 리뷰예요.");
			if (photoPath != null || removePhoto) userReviewMapper.hidePhotos(reviewId, memberId);
			if (photoPath != null) {
				String fileName = photoPath.substring(photoPath.lastIndexOf('/') + 1);
				userReviewMapper.insertPhoto(userReviewMapper.nextPhotoId(), reviewId, memberId, fileName, photoPath, photo.getContentType(), photo.getSize());
			}
		} catch (RuntimeException e) {
			reviewPhotoStorageService.delete(photoPath);	// 고치지 못한 리뷰의 사진 파일을 남기지 않는다
			throw e;
		}
		return findSummaryOf(reviewId);
	}

	public UserReviewSummaryDto delete(Long reviewId, Long memberId) {	// 본인 리뷰 삭제 (F-25-04)
		if (!memberService.deleteReview(memberId, reviewId)) throw new IllegalStateException("삭제할 수 없는 리뷰예요.");
		return findSummaryOf(reviewId);
	}

	public boolean isVisiblePhoto(String fileName) {	// 지금 공개된 리뷰의 사진인지
		return userReviewMapper.countVisiblePhoto(fileName) > 0;
	}

	private UserReviewSummaryDto findSummaryOf(Long reviewId) {	// 평균 별점과 리뷰 수를 다시 계산한다
		return userReviewMapper.findSummary(userReviewMapper.findFacilityId(reviewId));
	}

}
