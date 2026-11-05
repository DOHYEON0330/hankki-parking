package com.hankki.app.point.model;

import lombok.Data;

@Data
public class PointGrantPolicyDto {	// 지급할 때 읽는 포인트 정책 (관리자의 포인트 설정에서 고친다)

	private Long policyId;		// 정책 번호
	private Long pointAmount;	// 한 번에 줄 포인트
	private Long limitAmount;	// 기간 안에 줄 수 있는 합계
	private String limitPeriod;	// 한도 기간

}
