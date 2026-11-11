package com.hankki.app.member.model;

import java.util.List;

import com.hankki.app.favorite.model.FacilityFavoriteDto;

import lombok.Data;

@Data
public class MyPageDto {	// 마이페이지 화면이 읽는 내 활동, 포인트, 업체 신청 내역

	private MemberActivitySummaryDto activity;						// 활동 건수
	private MemberPointSummaryDto pointSummary;						// 이번 달 포인트 합계
	private List<MemberPointTransactionDto> pointTransactions;		// 최근 포인트 거래
	private List<MemberBusinessApplicationDto> applications;		// 업체 신청 내역
	private List<MemberActivityReviewDto> reviews;					// 내가 쓴 리뷰
	private List<MemberActivityPostDto> posts;						// 내가 쓴 게시글
	private List<MemberActivityCommentDto> comments;				// 내가 쓴 댓글
	private List<MemberActivityInquiryDto> inquiries;				// 내가 쓴 건의
	private List<FacilityFavoriteDto> favorites;						// 내가 저장한 시설

}
