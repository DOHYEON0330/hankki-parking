package com.hankki.app.restaurant.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hankki.app.common.OracleVarchar;
import com.hankki.app.restaurant.mapper.RestaurantReviewMapper;
import com.hankki.app.restaurant.model.RestaurantOwnerDto;
import com.hankki.app.restaurant.model.RestaurantReviewDto;
import com.hankki.app.restaurant.model.RestaurantReviewRequestDto;
import com.hankki.app.restaurant.model.RestaurantReviewStatsDto;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RestaurantReviewService {	// 내 식당 > 리뷰 · 요청 (F-26-05). 업체는 리뷰를 고치지 않고 관리자에게 요청만 한다

	/** 관리자 화면(ADMIN_REVIEW_REQUEST_TYPES)이 받는 종류 중 업체가 고를 수 있는 것 */
	public static final Map<String, String> TYPES;
	static {
		Map<String, String> types = new java.util.LinkedHashMap<>();	// JSP에서 null 키로 읽어도 안전한 맵
		types.put("DELETE", "삭제 요청");
		types.put("EDIT", "수정 요청");
		TYPES = java.util.Collections.unmodifiableMap(types);
	}
	static final int REASON_BYTES = 1000;	// tblReviewActionRequest.reason VARCHAR2(1000)
	static final int LIST_LIMIT = 100;

	private final RestaurantReviewMapper mapper;

	public RestaurantReviewStatsDto stats(RestaurantOwnerDto owner) {
		return mapper.stats(owner.getFacilityId(), owner.getBusinessManagerId());
	}

	/** 요약 카드를 누르면 고르는 리뷰 보기. 키는 주소 값, 값은 화면 이름 */
	public static final Map<String, String> SHOWS = ordered("visible", "공개 리뷰", "month", "이번 달 새 리뷰", "hidden", "숨김 리뷰");
	/** 요청 보기: 검토 중 · 처리 완료(승인 · 반려) */
	public static final Map<String, String> STATUSES = ordered("pending", "검토 중", "done", "처리 완료");

	private static Map<String, String> ordered(String... pairs) {
		Map<String, String> map = new java.util.LinkedHashMap<>();
		for (int i = 0; i < pairs.length; i += 2) map.put(pairs[i], pairs[i + 1]);
		return java.util.Collections.unmodifiableMap(map);
	}

	/** 모르는 값은 전체(null)로 본다 */
	public static String show(String value) { return SHOWS.containsKey(value) ? value : null; }
	public static String status(String value) { return STATUSES.containsKey(value) ? value : null; }

	public List<RestaurantReviewDto> reviews(RestaurantOwnerDto owner, int limit) {
		return reviews(owner, null, limit);
	}

	public List<RestaurantReviewDto> reviews(RestaurantOwnerDto owner, String show, int limit) {
		String key = show(show);
		return mapper.reviews(owner.getFacilityId(), owner.getBusinessManagerId(), key == null ? null : key.toUpperCase(), Math.min(limit, LIST_LIMIT));
	}

	public List<RestaurantReviewRequestDto> requests(RestaurantOwnerDto owner) {
		return requests(owner, null);
	}

	public List<RestaurantReviewRequestDto> requests(RestaurantOwnerDto owner, String status) {
		String key = status(status);
		return mapper.requests(owner.getBusinessManagerId(), key == null ? null : key.toUpperCase());
	}

	@Transactional
	public void request(RestaurantOwnerDto owner, Long reviewId, String type, String reason) {
		if (!TYPES.containsKey(type)) throw new IllegalArgumentException("요청 종류를 골라 주세요.");
		String clean = reason == null ? "" : reason.strip();
		if (clean.length() < 5 || !OracleVarchar.fitsUtf8Bytes(clean, REASON_BYTES))
			throw new IllegalArgumentException("요청 사유를 5자 이상, " + REASON_BYTES + "바이트 이내로 적어 주세요. 한글은 글자당 3바이트예요.");

		RestaurantReviewDto review = reviewId == null ? null : mapper.lockReview(owner.getFacilityId(), reviewId);	// 같은 리뷰에 요청이 겹치지 않게 잠근다
		if (review == null) throw new IllegalStateException("내 식당 리뷰가 아니거나 이미 삭제된 리뷰예요.");
		if (!"N".equals(review.getHiddenFlag())) throw new IllegalStateException("이미 숨겨진 리뷰예요.");
		if (mapper.countPending(reviewId, owner.getBusinessManagerId()) > 0) throw new IllegalStateException("이 리뷰는 이미 관리자가 검토 중이에요.");
		if (mapper.insertRequest(reviewId, owner.getBusinessManagerId(), type, clean, owner.getMemberId()) != 1)
			throw new IllegalStateException("요청을 보내지 못했어요. 잠시 후 다시 시도해 주세요.");
	}

}
