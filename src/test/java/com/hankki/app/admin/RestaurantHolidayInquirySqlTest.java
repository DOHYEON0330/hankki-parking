package com.hankki.app.admin;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.hankki.app.restaurant.mapper.RestaurantInfoMapper;
import com.hankki.app.restaurant.mapper.RestaurantInquiryMapper;
import com.hankki.app.restaurant.model.RestaurantHolidayDto;
import com.hankki.app.restaurant.model.RestaurantInquiryDto;

/** 식당 정보 관리의 특별 휴무일 · 업체 건의 목록 SQL을 H2에서 실행한다 (공유 DB에는 시험 값을 남기지 않는다) */
class RestaurantHolidayInquirySqlTest {
	AdminDatabaseIntegrationTest fixture;

	@BeforeEach void setup() {
		fixture = new AdminDatabaseIntegrationTest();
		fixture.setup();
	}
	@AfterEach void close() { fixture.close(); }

	@Test void holidaysAreFutureClosedRowsOfThisFacilityOnly() {
		RestaurantInfoMapper mapper = fixture.context.getBean(RestaurantInfoMapper.class);
		String today = LocalDate.now().toString(), later = LocalDate.now().plusDays(7).toString();
		// 다른 식당 · 지난 날짜 · 휴무가 아닌 예외 시간 · 사용 안 함은 보이지 않는다
		fixture.jdbc.update("INSERT INTO tblFacilityHoursException(hours_exception_id,facility_id,apply_date,closed_flag) VALUES (500,9,CURRENT_DATE,'Y')");
		fixture.jdbc.update("INSERT INTO tblFacilityHoursException(hours_exception_id,facility_id,apply_date,closed_flag) VALUES (501,5,DATEADD('DAY',-1,CURRENT_DATE),'Y')");
		fixture.jdbc.update("INSERT INTO tblFacilityHoursException(hours_exception_id,facility_id,apply_date,closed_flag,start_time,end_time) VALUES (502,5,CURRENT_DATE,'N','10:00','12:00')");
		fixture.jdbc.update("INSERT INTO tblFacilityHoursException(hours_exception_id,facility_id,apply_date,closed_flag,usable_flag) VALUES (503,5,CURRENT_DATE,'Y','N')");

		assertEquals(1, mapper.insertHoliday(5L, later, "설날", 100L));
		assertEquals(1, mapper.insertHoliday(5L, today, null, 100L));
		List<RestaurantHolidayDto> rows = mapper.findHolidays(5L);
		assertEquals(List.of(today, later), rows.stream().map(RestaurantHolidayDto::getApplyDay).collect(Collectors.toList()), "날짜 순");
		assertEquals(504L, rows.get(1).getHoursExceptionId(), "번호는 지금 가장 큰 번호 다음");
		assertEquals("설날", rows.get(1).getNoticeText());

		assertEquals(1, mapper.updateHolidayNote(5L, 504L, "설 연휴", 100L));
		assertEquals(0, mapper.updateHolidayNote(9L, 504L, "남의 식당", 100L), "다른 식당의 행은 바꾸지 않는다");
		assertEquals(1, mapper.removeHoliday(5L, 505L, 100L));
		assertEquals(List.of(later), mapper.findHolidays(5L).stream().map(RestaurantHolidayDto::getApplyDay).collect(Collectors.toList()));
		assertEquals("설 연휴", mapper.findHolidays(5L).get(0).getNoticeText());
		assertEquals(6, fixture.jdbc.queryForObject("SELECT COUNT(*) FROM tblFacilityHoursException", Integer.class), "행은 지우지 않는다");
		assertEquals("Y", fixture.jdbc.queryForObject("SELECT closed_flag FROM tblFacilityHoursException WHERE hours_exception_id=504", String.class));
	}

	@Test void myInquiriesComeWithTheLatestReplyNewestFirst() {
		RestaurantInquiryMapper mapper = fixture.context.getBean(RestaurantInquiryMapper.class);
		fixture.jdbc.update("INSERT INTO tblInquiry(inquiry_id,member_id,inquiry_type,title,content,public_flag,created_at) VALUES (9001,1,'SERVICE','위치 확인','내용','N',DATEADD('DAY',-2,CURRENT_TIMESTAMP))");
		fixture.jdbc.update("INSERT INTO tblInquiry(inquiry_id,member_id,inquiry_type,title,content,public_flag,created_at) VALUES (9002,1,'SERVICE','메뉴 사진','내용','Y',DATEADD('DAY',-1,CURRENT_TIMESTAMP))");
		fixture.jdbc.update("INSERT INTO tblInquiry(inquiry_id,member_id,inquiry_type,title,content,public_flag,usable_flag) VALUES (9003,1,'SERVICE','지운 건의','내용','Y','N')");
		fixture.jdbc.update("INSERT INTO tblInquiry(inquiry_id,member_id,inquiry_type,title,content,public_flag) VALUES (9004,2,'SERVICE','남의 건의','내용','Y')");
		fixture.jdbc.update("INSERT INTO tblSuggestionReply(reply_id,inquiry_id,admin_member_id,content) VALUES (9010,9001,2,'처음 답변')");
		fixture.jdbc.update("INSERT INTO tblSuggestionReply(reply_id,inquiry_id,admin_member_id,content) VALUES (9011,9001,2,'좌표를 고쳤어요')");
		fixture.jdbc.update("INSERT INTO tblSuggestionReply(reply_id,inquiry_id,admin_member_id,content,usable_flag) VALUES (9012,9001,2,'지운 답변','N')");

		List<RestaurantInquiryDto> mine = mapper.findMine(1L, 20);
		assertEquals(List.of("메뉴 사진", "위치 확인"), mine.stream().map(RestaurantInquiryDto::getTitle).collect(Collectors.toList()));
		assertFalse(mine.get(0).isAnswered());
		assertTrue(mine.get(0).isOpen());
		assertEquals("좌표를 고쳤어요", mine.get(1).getReplyText(), "사용 중인 최신 답변");
		assertEquals(LocalDate.now().toString(), mine.get(1).getReplyAt());
		assertEquals(1, mapper.findMine(1L, 1).size());
	}
}
