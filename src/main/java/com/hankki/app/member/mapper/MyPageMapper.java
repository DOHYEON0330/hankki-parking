package com.hankki.app.member.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.hankki.app.member.model.MemberActivitySummaryDto;
import com.hankki.app.member.model.MemberApplyPlaceDto;
import com.hankki.app.member.model.MemberBusinessApplicationDto;
import com.hankki.app.member.model.MemberPointSummaryDto;
import com.hankki.app.member.model.MemberPointTransactionDto;

@Mapper
public interface MyPageMapper {

	MemberActivitySummaryDto findActivitySummary(Long memberId);				// 활동 건수
	MemberPointSummaryDto findPointSummary(Long memberId);						// 이번 달 포인트 합계
	List<MemberPointTransactionDto> findPointTransactions(Long memberId);		// 최근 포인트 거래
	List<MemberBusinessApplicationDto> findBusinessApplications(Long memberId);	// 업체 신청 내역
	List<MemberApplyPlaceDto> findApplyPlaces();								// 업체 신청에서 고를 수 있는 시설
	Long nextApplicationId();													// 새 업체 신청 번호
	int insertBusinessApplication(@Param("applicationId") Long applicationId, @Param("memberId") Long memberId,
									@Param("facilityId") Long facilityId, @Param("proofNote") String proofNote);	// 신청할 수 없으면 0을 돌려준다

}
