package com.hankki.app.point.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.hankki.app.point.model.PointGrantPolicyDto;

@Mapper
public interface PointGrantMapper {

	Long lockBalance(@Param("memberId") Long memberId);										// 회원 행을 잠그고 지금 잔액을 읽는다
	int countByRequestKey(@Param("requestKey") String requestKey);							// 같은 원인으로 이미 지급했는지
	PointGrantPolicyDto findPolicy(@Param("rewardType") String rewardType);					// 지금 쓸 수 있는 정책. 없으면 null
	long sumEarnedToday(@Param("memberId") Long memberId, @Param("rewardType") String rewardType);	// 오늘 이 종류로 받은 합계

	Long nextTransactionId();
	int insertGrant(@Param("transactionId") Long transactionId, @Param("memberId") Long memberId, @Param("policyId") Long policyId,
			@Param("transactionType") String transactionType, @Param("pointAmount") Long pointAmount, @Param("balanceAfter") Long balanceAfter,
			@Param("sourceType") String sourceType, @Param("sourceId") Long sourceId, @Param("rewardType") String rewardType,
			@Param("requestKey") String requestKey);
	int updateBalance(@Param("memberId") Long memberId, @Param("balanceAfter") Long balanceAfter);

}
