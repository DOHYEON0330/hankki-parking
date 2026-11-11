package com.hankki.app.member.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.hankki.app.member.model.MemberActivityCommentDto;
import com.hankki.app.member.model.MemberActivityInquiryDto;
import com.hankki.app.member.model.MemberActivityPostDto;
import com.hankki.app.member.model.MemberActivityReviewDto;
import com.hankki.app.member.model.MemberActivitySummaryDto;
import com.hankki.app.member.model.MemberApplyPlaceDto;
import com.hankki.app.member.model.MemberBusinessApplicationDto;
import com.hankki.app.member.model.MemberPointSummaryDto;
import com.hankki.app.member.model.MemberPointTransactionDto;

@Mapper
public interface MyPageMapper {

	MemberActivitySummaryDto findActivitySummary(Long memberId);				// 활동 건수
	MemberPointSummaryDto findPointSummary(Long memberId);						// 이번 달 포인트 합계
	List<MemberPointTransactionDto> findPointTransactionPage(@Param("memberId") Long memberId,
			@Param("fromDate") java.sql.Date fromDate, @Param("beforeId") Long beforeId, @Param("fetchSize") int fetchSize);
	List<MemberPointTransactionDto> findPointTransactions(Long memberId);		// 최근 포인트 거래
	List<MemberBusinessApplicationDto> findBusinessApplications(Long memberId);	// 업체 신청 내역
	List<MemberApplyPlaceDto> findApplyPlaces(@Param("facilityType") String facilityType,	// 업체 신청에서 고를 수 있는 시설
			@Param("keywordPatterns") List<String> keywordPatterns, @Param("fetchSize") int fetchSize);
	Long lockApplicant(@Param("memberId") Long memberId);	// 같은 회원의 동시 업체 신청을 순서대로 처리한다
	Long nextApplicationId();													// 새 업체 신청 번호
	int insertBusinessApplication(@Param("applicationId") Long applicationId, @Param("memberId") Long memberId,
									@Param("facilityId") Long facilityId, @Param("proofNote") String proofNote);	// 신청할 수 없으면 0을 돌려준다

	List<MemberActivityReviewDto> findMyReviews(Long memberId);					// 내가 쓴 리뷰 (관리자가 숨긴 리뷰 포함)
	List<MemberActivityPostDto> findMyPosts(Long memberId);						// 내가 쓴 게시글 (관리자가 숨긴 글 포함)
	List<MemberActivityCommentDto> findMyComments(Long memberId);				// 내가 쓴 댓글 (볼 수 있는 글의 댓글만)
	List<MemberActivityInquiryDto> findMyInquiries(Long memberId);				// 내가 쓴 건의와 최신 답변
	int updateMyReview(@Param("memberId") Long memberId, @Param("reviewId") Long reviewId,
						@Param("score") int score, @Param("content") String content);	// 본인 리뷰가 아니거나 숨긴 리뷰, 차단, 탈퇴 회원이면 0을 돌려준다
	int deleteMyReview(@Param("memberId") Long memberId, @Param("reviewId") Long reviewId);	// 본인 리뷰가 아니거나 숨긴 리뷰, 차단, 탈퇴 회원이면 0을 돌려준다

}
