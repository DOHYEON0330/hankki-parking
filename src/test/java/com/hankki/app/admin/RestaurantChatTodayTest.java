package com.hankki.app.admin;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.hankki.app.chat.mapper.ChatMessageMapper;
import com.hankki.app.restaurant.mapper.RestaurantChatMapper;

/** 식당 업체 그룹톡 관리 현황: 오늘 메시지 수는 이 방에서 화면에 보이는 오늘 메시지만 센다 (H2, 시험 메시지는 공유 DB에 남기지 않는다) */
class RestaurantChatTodayTest {
	AdminDatabaseIntegrationTest fixture;
	RestaurantChatMapper mapper;

	@BeforeEach void setup() {
		fixture = new AdminDatabaseIntegrationTest();
		fixture.setup();
		mapper = fixture.context.getBean(RestaurantChatMapper.class);
		fixture.jdbc.update("INSERT INTO tblFacility(facility_id,facility_type,facility_name) VALUES (2,'TEST_RESTAURANT','다른 식당')");
		fixture.jdbc.update("INSERT INTO tblChatRoom(room_id,facility_id,place_type) VALUES (1,1,'TEST')");
		fixture.jdbc.update("INSERT INTO tblChatRoom(room_id,facility_id,place_type) VALUES (2,2,'TEST')");
		message(1, 1, "CHAT", "SYSDATE", "N", "Y");
		message(2, 1, "REPORT", "SYSDATE", "N", "Y");
		message(3, 1, "CHAT", "SYSDATE", "Y", "Y");	// 숨긴 메시지
		message(4, 1, "CHAT", "SYSDATE", "N", "N");	// 지운 메시지
		message(5, 1, "CHAT", "SYSDATE - 2", "N", "Y");	// 그저께
		message(6, 2, "CHAT", "SYSDATE", "N", "Y");	// 다른 식당 방
	}
	@AfterEach void close() { fixture.close(); }

	@Test void todayCountsOnlyVisibleMessagesOfThisRoom() {
		assertEquals(2, mapper.countTodayMessages(1L), "오늘 보이는 대화와 제보만 센다");
		assertEquals(1, mapper.countTodayMessages(2L));
		assertEquals(0, mapper.countTodayMessages(99L));
	}

	@Test void listShownOnTheScreenMatchesTheCount() {	// 화면은 그룹톡 목록을 그대로 쓴다. 숨김 · 삭제 메시지는 목록에도 없다
		ChatMessageMapper messages = fixture.context.getBean(ChatMessageMapper.class);
		assertEquals(3, messages.findRecentMessages(1L).size(), "오늘 2건 + 그저께 1건");
		assertTrue(messages.findRecentMessages(1L).stream().noneMatch(m -> m.getMessageId() == 3L || m.getMessageId() == 4L));
	}

	private void message(long id, long roomId, String type, String sentAt, String hidden, String usable) {
		fixture.jdbc.update("INSERT INTO tblChatMessage(message_id,room_id,member_id,message_type,content,request_key,sent_at,hidden_flag,usable_flag) "
			+ "VALUES (?,?,1,?,'내용',?," + sentAt + ",?,?)", id, roomId, type, "today-key" + id, hidden, usable);
	}
}
