package com.hankki.app.point.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hankki.app.point.mapper.PointGrantMapper;
import com.hankki.app.point.model.PointGrantPolicyDto;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PointGrantService {	// 포인트 자동 지급 (F-30-01)

	private static final Logger log = LoggerFactory.getLogger(PointGrantService.class);

	private static final String TYPE_EARN = "EARN";		// 지급 거래 종류. 관리자의 지급 취소가 이 값으로 원지급을 찾는다
	private static final String REVIEW = "REVIEW";		// 리뷰의 지급 종류이자 원인 종류
	private static final String REPORT = "REPORT";		// 제보의 지급 종류이자 원인 종류
	private static final String REPORT_GPS = "REPORT_GPS";	// GPS 통과 제보의 추가 지급 종류
	private static final String PERIOD_DAILY = "DAILY";	// 지금 정책에 있는 한도 기간

	private final PointGrantMapper pointGrantMapper;

	@Transactional(rollbackFor = Exception.class)
	public long grantForReview(Long memberId, Long reviewId) {	// 리뷰를 저장한 트랜잭션 안에서 부른다. 지급한 포인트를 돌려준다
		return grant(memberId, REVIEW, REVIEW, reviewId);
	}

	@Transactional(rollbackFor = Exception.class)
	public long grantForReport(Long memberId, Long reportId, boolean gpsVerified) {	// 인정된 제보를 저장한 트랜잭션 안에서 부른다
		long amount = grant(memberId, REPORT, REPORT, reportId);
		if (gpsVerified) amount += grant(memberId, REPORT_GPS, REPORT, reportId);	// 같은 원인에 추가 포인트를 한 번 더 지급한다
		return amount;
	}

	private long grant(Long memberId, String rewardType, String sourceType, Long sourceId) {
		Long balance = pointGrantMapper.lockBalance(memberId);
		if (balance == null) return 0;

		String requestKey = "POINT:" + sourceType + ":" + sourceId + ":" + rewardType;
		if (pointGrantMapper.countByRequestKey(requestKey) > 0) return 0;	// 같은 원인으로는 한 번만 지급한다

		PointGrantPolicyDto policy = pointGrantMapper.findPolicy(rewardType);
		if (policy == null || policy.getPointAmount() <= 0) {	// 설정 전에는 임의 값으로 지급하지 않는다 (F-30-02)
			log.info("포인트 미지급: 정책 없음 rewardType={} sourceId={}", rewardType, sourceId);
			return 0;
		}
		if (!PERIOD_DAILY.equals(policy.getLimitPeriod())) {	// 모르는 기간이면 한도를 확인할 수 없으니 지급하지 않는다
			log.warn("포인트 미지급: 알 수 없는 한도 기간 {} policyId={}", policy.getLimitPeriod(), policy.getPolicyId());
			return 0;
		}

		long amount = policy.getPointAmount();
		if (pointGrantMapper.sumEarnedToday(memberId, rewardType) + amount > policy.getLimitAmount()) {
			log.info("포인트 미지급: 한도 초과 memberId={} rewardType={} sourceId={}", memberId, rewardType, sourceId);
			return 0;
		}

		long balanceAfter = balance + amount;
		pointGrantMapper.insertGrant(pointGrantMapper.nextTransactionId(), memberId, policy.getPolicyId(), TYPE_EARN, amount, balanceAfter,
				sourceType, sourceId, rewardType, requestKey);
		pointGrantMapper.updateBalance(memberId, balanceAfter);
		return amount;
	}

}
