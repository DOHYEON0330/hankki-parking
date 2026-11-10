package com.hankki.app.restaurant;

import static org.junit.jupiter.api.Assertions.*;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.session.Configuration;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.hankki.app.restaurant.model.RestaurantHoursDto;
import com.hankki.app.restaurant.model.RestaurantNewsDto;

/** 음식점 업체 Mapper XML 구조와 소유 조건 확인. Oracle 실행 검사는 아니다. */
class RestaurantMappersXmlTest {
	private static final String PKG = "com.hankki.app.restaurant.mapper.";
	private static Configuration config;

	@BeforeAll static void parse() throws Exception {
		config = new Configuration();
		config.setMapUnderscoreToCamelCase(true);
		for (String name : new String[] { "RestaurantOwnerMapper", "RestaurantMenuMapper", "RestaurantInfoMapper", "RestaurantHomeMapper",
				"RestaurantReviewMapper", "RestaurantNewsMapper", "RestaurantPublicMapper" }) {
			String path = "/mappers/restaurant/" + name + ".xml";
			try (InputStream stream = RestaurantMappersXmlTest.class.getResourceAsStream(path)) {
				assertNotNull(stream, path);
				new XMLMapperBuilder(stream, config, path, config.getSqlFragments()).parse();
			}
		}
	}

	private static String sql(String id, Object param) {
		return config.getMappedStatement(PKG + id).getBoundSql(param).getSql().replaceAll("\\s+", " ");
	}

	private static Map<String, Object> args(Object... kv) {
		Map<String, Object> map = new HashMap<>();
		for (int i = 0; i < kv.length; i += 2) map.put((String) kv[i], kv[i + 1]);
		return map;
	}

	@Test void ownerLookupRequiresFoodRoleActiveMemberAndActiveLink() {
		String owner = sql("RestaurantOwnerMapper.findOwner", args("memberId", 1L));
		for (String part : new String[] { "a.role_id = 2", "bm.usable_flag = 'Y'", "f.facility_type = 'RESTAURANT'",
				"m.blocked_flag = 'N'", "m.withdrawn_flag = 'N'", "ROWNUM = 1" }) assertTrue(owner.contains(part), part);
	}

	@Test void infoWritesOnlyTouchTheSessionFacility() {
		assertTrue(sql("RestaurantInfoMapper.updateFacility", args("facilityId", 1L, "facilityName", "a", "phone", null, "operationStatus", "OPEN", "memberId", 2L))
				.contains("WHERE facility_id = ? AND usable_flag = 'Y'"));
		assertTrue(sql("RestaurantInfoMapper.updateDetail", args("restaurantId", 1L, "foodType", null, "introText", null, "parkingText", null, "memberId", 2L))
				.contains("WHERE restaurant_id = ? AND usable_flag = 'Y'"));
		RestaurantHoursDto row = RestaurantHoursDto.empty("MON");
		String update = sql("RestaurantInfoMapper.updateHours", args("facilityId", 1L, "row", row, "memberId", 2L));
		assertTrue(update.contains("facility_id = ? AND day_type = ?"));
		assertTrue(sql("RestaurantInfoMapper.insertHours", args("facilityId", 1L, "row", row, "memberId", 2L)).contains("seq_facility_hours.NEXTVAL"));
		assertTrue(sql("RestaurantInfoMapper.lockFacility", args("facilityId", 1L)).contains("FOR UPDATE WAIT 5"));
		assertFalse(sql("RestaurantInfoMapper.updateFacility", args("facilityId", 1L, "facilityName", "a", "phone", null, "operationStatus", "OPEN", "memberId", 2L))
				.contains("address"), "주소는 좌표와 묶여 있어 업체가 바꾸지 않는다");
	}

	@Test void reviewCardFiltersMatchTheSummaryCounts() {	// 요약 카드와 같은 조건으로 목록을 거른다
		String all = sql("RestaurantReviewMapper.reviews", args("facilityId", 1L, "businessManagerId", 2L, "show", null, "limit", 100));
		assertFalse(all.contains("hidden_flag = "), "전체는 숨김 리뷰도 보여 준다");
		assertTrue(sql("RestaurantReviewMapper.reviews", args("facilityId", 1L, "businessManagerId", 2L, "show", "VISIBLE", "limit", 100)).contains("AND r.hidden_flag = 'N'"));
		assertTrue(sql("RestaurantReviewMapper.reviews", args("facilityId", 1L, "businessManagerId", 2L, "show", "HIDDEN", "limit", 100)).contains("AND r.hidden_flag = 'Y'"));
		assertTrue(sql("RestaurantReviewMapper.reviews", args("facilityId", 1L, "businessManagerId", 2L, "show", "MONTH", "limit", 100)).contains("TRUNC(SYSDATE, 'MM')"));
		assertTrue(sql("RestaurantReviewMapper.requests", args("businessManagerId", 2L, "status", "PENDING")).contains("AND q.process_status = 'PENDING'"));
		assertTrue(sql("RestaurantReviewMapper.requests", args("businessManagerId", 2L, "status", "DONE")).contains("IN ('APPROVED', 'REJECTED')"));
		assertFalse(sql("RestaurantReviewMapper.requests", args("businessManagerId", 2L, "status", null)).contains("process_status ="));
	}

	@Test void reviewRequestsAreScopedToMyFacilityAndManager() {
		assertTrue(sql("RestaurantReviewMapper.lockReview", args("facilityId", 1L, "reviewId", 2L)).contains("facility_id = ?"));
		assertTrue(sql("RestaurantReviewMapper.lockReview", args("facilityId", 1L, "reviewId", 2L)).contains("FOR UPDATE WAIT 5"));
		String insert = sql("RestaurantReviewMapper.insertRequest", args("reviewId", 2L, "businessManagerId", 3L, "requestType", "DELETE", "reason", "x", "memberId", 4L));
		assertTrue(insert.contains("seq_review_action_req.NEXTVAL"));
		assertTrue(insert.contains("'PENDING'"));
		assertTrue(sql("RestaurantReviewMapper.requests", args("businessManagerId", 3L)).contains("q.business_manager_id = ?"));
		assertFalse(config.hasStatement(PKG + "RestaurantReviewMapper.updateReview"), "업체는 리뷰를 직접 바꾸지 않는다");
		String list = sql("RestaurantReviewMapper.reviews", args("facilityId", 1L, "businessManagerId", 3L, "limit", 100));
		assertTrue(list.contains("GROUP BY review_id"), "내 요청은 한 번만 모아 붙인다 (리뷰마다 하위 질의 반복 없음)");
		assertTrue(list.contains("business_manager_id = ?"));
		assertTrue(list.contains("r.facility_id = ?"));
		assertTrue(list.contains("'탈퇴 회원'"), "탈퇴한 작성자의 닉네임을 보여 주지 않는다");
		assertTrue(sql("RestaurantReviewMapper.requests", args("businessManagerId", 3L)).contains("r.usable_flag = 'Y'"), "작성자가 지운 리뷰의 내용은 보여 주지 않는다");
	}

	@Test void newsUsesItsOwnSequenceAndSoftDelete() {
		RestaurantNewsDto news = new RestaurantNewsDto();
		news.setRestaurantId(1L); news.setNewsId(2L); news.setTitle("t"); news.setContent("c"); news.setMemberId(3L);
		assertTrue(sql("RestaurantNewsMapper.insertNews", news).contains("seq_restaurant_news.NEXTVAL"));
		assertTrue(sql("RestaurantNewsMapper.updateNews", news).contains("restaurant_id = ? AND news_id = ?"));
		assertTrue(sql("RestaurantNewsMapper.disableNews", args("restaurantId", 1L, "newsId", 2L, "memberId", 3L)).contains("SET usable_flag = 'N'"));
		assertTrue(sql("RestaurantNewsMapper.sequenceReady", args()).contains("SEQ_RESTAURANT_NEWS"));
	}

	@Test void homeAndPublicQueriesAreReadOnlyAndFiltered() {
		String home = sql("RestaurantHomeMapper.summary", args("facilityId", 1L, "restaurantId", null, "businessManagerId", 3L));
		assertTrue(home.startsWith("SELECT"));
		assertTrue(home.contains("hidden_flag = 'N'"), "평균 별점은 공개 리뷰만");
		assertTrue(sql("RestaurantPublicMapper.findRestaurantId", args("facilityId", 1L)).contains("f.usable_flag = 'Y'"));
	}
}
