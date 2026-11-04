package com.hankki.app.member.model;

import java.util.List;

import lombok.Data;

@Data
public class MyPageDto {	// 마이페이지 화면이 읽는 내 활동, 포인트, 업체 신청 내역

	private MemberActivitySummaryDto activity;						// 활동 건수
	private MemberPointSummaryDto pointSummary;						// 이번 달 포인트 합계
	private List<MemberPointTransactionDto> pointTransactions;		// 최근 포인트 거래
	private List<MemberBusinessApplicationDto> applications;		// 업체 신청 내역
	private List<MemberApplyPlaceDto> places;						// 업체 신청에서 고를 수 있는 시설

}
