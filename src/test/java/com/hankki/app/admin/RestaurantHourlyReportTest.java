package com.hankki.app.admin;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.hankki.app.restaurant.mapper.RestaurantLiveMapper;
import com.hankki.app.restaurant.model.RestaurantHourlyDto;

/** 내 식당 홈 시간대별 대기시간 · 혼잡도: 지도와 같은 인정 제보만, 시간마다 평균 (H2) */
class RestaurantHourlyReportTest {
	AdminDatabaseIntegrationTest fixture;
	RestaurantLiveMapper mapper;
	long nextId = 1;

	@BeforeEach void setup() {
		fixture = new AdminDatabaseIntegrationTest();
		fixture.setup();
		mapper = fixture.context.getBean(RestaurantLiveMapper.class);
		fixture.jdbc.update("INSERT INTO tblFacility(facility_id,facility_type,facility_name) VALUES (2,'TEST_RESTAURANT','다른 식당')");
		fixture.jdbc.update("INSERT INTO tblChatRoom(room_id,facility_id,place_type) VALUES (1,1,'TEST')");
		fixture.jdbc.update("INSERT INTO tblReportCategory(report_item_id,item_code,item_name) VALUES (1,'CROWD_LEVEL','혼잡도')");
		fixture.jdbc.update("INSERT INTO tblReportCategory(report_item_id,item_code,item_name) VALUES (2,'WAIT_TIME','대기 상황')");
		fixture.jdbc.update("INSERT INTO tblReportCategory(report_item_id,item_code,item_name) VALUES (3,'PARKING_STATUS','주차 가능 여부')");
		// 오늘 12시: 혼잡 · 보통 → 평균 2.5 (혼잡), 대기 10 · 20 → 15분
		report(1, 1, "HIGH", "TRUNC(SYSDATE) + 12/24.0", "APPROVED", "N");
		report(1, 1, "MEDIUM", "TRUNC(SYSDATE) + 12.5/24.0", "APPROVED", "N");
		report(1, 2, "10", "TRUNC(SYSDATE) + 12/24.0", "APPROVED", "N");
		report(1, 2, "20", "TRUNC(SYSDATE) + 12.2/24.0", "APPROVED", "N");
		// 오늘 18시: 혼잡도만
		report(1, 1, "LOW", "TRUNC(SYSDATE) + 18/24.0", "APPROVED", "N");
		// 세지 않는 제보: 인정 전 · 숨긴 메시지 · 주차 항목 · 다른 식당
		report(1, 1, "HIGH", "TRUNC(SYSDATE) + 19/24.0", "PENDING", "N");
		report(1, 1, "HIGH", "TRUNC(SYSDATE) + 19/24.0", "APPROVED", "Y");
		report(1, 3, "YES", "TRUNC(SYSDATE) + 19/24.0", "APPROVED", "N");
		report(2, 1, "HIGH", "TRUNC(SYSDATE) + 19/24.0", "APPROVED", "N");
		// 사흘 전 12시: 7일 평균에만
		report(1, 2, "30", "TRUNC(SYSDATE) - 3 + 12/24.0", "APPROVED", "N");
		// 열흘 전: 어디에도 없음
		report(1, 2, "40", "TRUNC(SYSDATE) - 10 + 12/24.0", "APPROVED", "N");
	}
	@AfterEach void close() { fixture.close(); }

	@Test void todayAveragesOnlyApprovedVisibleReportsOfThisRestaurant() {
		Map<Integer, RestaurantHourlyDto> today = byHour(mapper.hourlyReports(1L, 0));
		assertEquals(List.of(12, 18), List.copyOf(today.keySet()), "인정 · 공개 제보가 있는 시간만");
		assertEquals(15, today.get(12).getWaitMinutes());
		assertEquals("HIGH", today.get(12).getLevel(), "혼잡 3 · 보통 2 평균 2.5는 혼잡");
		assertEquals(4, today.get(12).getReports());
		assertNull(today.get(18).getWaitMinutes(), "대기시간 제보가 없으면 비워 둔다");
		assertEquals("LOW", today.get(18).getLevel());
	}

	@Test void weekIncludesTheLastSevenDays() {
		Map<Integer, RestaurantHourlyDto> week = byHour(mapper.hourlyReports(1L, 6));
		assertEquals(20, week.get(12).getWaitMinutes(), "10 · 20 · 30분 평균");
		assertTrue(mapper.hourlyReports(2L, 6).stream().allMatch(h -> h.getHour() == 19), "다른 식당 제보는 그 식당에만");
	}

	private Map<Integer, RestaurantHourlyDto> byHour(List<RestaurantHourlyDto> list) {
		return list.stream().collect(Collectors.toMap(RestaurantHourlyDto::getHour, h -> h, (a, b) -> a, java.util.TreeMap::new));
	}

	private void report(long facilityId, long itemId, String value, String at, String status, String hidden) {
		long id = nextId++;
		fixture.jdbc.update("INSERT INTO tblChatMessage(message_id,room_id,member_id,message_type,content,request_key,sent_at,hidden_flag) VALUES (?,1,1,'REPORT','제보',?," + at + ",?)",
			id, "hourly-" + id, hidden);
		fixture.jdbc.update("INSERT INTO tblMemberReport(report_id,facility_id,message_id,report_item_id,report_source,text_value,reported_at,check_status) VALUES (?,?,?,?,'CHAT',?," + at + ",?)",
			id, facilityId, id, itemId, value, status);
	}
}
