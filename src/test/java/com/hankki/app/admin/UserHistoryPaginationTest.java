package com.hankki.app.admin;

import com.hankki.app.auth.model.AuthDto;
import com.hankki.app.chat.controller.ChatRoomController;
import com.hankki.app.chat.mapper.ChatMessageMapper;
import com.hankki.app.chat.mapper.ChatRoomMapper;
import com.hankki.app.chat.model.ChatMessageDto;
import com.hankki.app.chat.service.ChatRoomService;
import com.hankki.app.member.controller.MemberController;
import com.hankki.app.member.mapper.MyPageMapper;
import com.hankki.app.member.model.MemberPointPageDto;
import com.hankki.app.member.service.MemberService;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.LongStream;
import org.junit.jupiter.api.*;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserHistoryPaginationTest {
    AdminDatabaseIntegrationTest fixture;
    MemberService members;
    ChatRoomService rooms;

    @BeforeEach void setup() {
        fixture = new AdminDatabaseIntegrationTest();
        fixture.setup();
        members = new MemberService(null, null, fixture.context.getBean(MyPageMapper.class), null, null);
        rooms = new ChatRoomService(fixture.context.getBean(ChatRoomMapper.class), fixture.context.getBean(ChatMessageMapper.class));
        fixture.jdbc.update("INSERT INTO tblChatRoom(room_id,facility_id,place_type) VALUES (1,1,'TEST')");
        fixture.jdbc.update("INSERT INTO tblChatRoom(room_id,facility_id,place_type) VALUES (2,1,'TEST')");
    }
    @AfterEach void close() { fixture.close(); }

    @Test void pointPagesReachAllRowsWithoutRepeatsWhenANewTransactionArrives() {
        Timestamp time = Timestamp.from(Instant.now().minusSeconds(3600));
        for (long id = 100; id < 165; id++) point(id, 1, time);
        point(900, 2, time);
        point(901, 1, time);
        fixture.jdbc.update("UPDATE tblPointTransaction SET usable_flag='N' WHERE transaction_id=901");
        MemberPointPageDto first = members.findPointPage(1L, 0, null);
        assertEquals(30, first.getTransactions().size());
        assertTrue(first.isHasMore());
        point(999, 1, Timestamp.from(Instant.now()));
        List<Long> ids = new ArrayList<>(pointIds(first));
        MemberPointPageDto second = members.findPointPage(1L, 0, first.getNextBeforeId());
        ids.addAll(pointIds(second));
        MemberPointPageDto third = members.findPointPage(1L, 0, second.getNextBeforeId());
        ids.addAll(pointIds(third));
        assertFalse(third.isHasMore());
        assertNull(third.getNextBeforeId());
        assertEquals(LongStream.range(100, 165).map(i -> 264 - i).boxed().collect(Collectors.toList()), ids);
    }

    @Test void pointPeriodIsAppliedBeforeThePageLimitIncludingTheBoundaryDay() {
        LocalDate boundary = LocalDate.now().minusMonths(1);
        point(100, 1, Timestamp.valueOf(boundary.atStartOfDay()));
        point(101, 1, Timestamp.valueOf(boundary.atStartOfDay().minusSeconds(1)));
        point(102, 1, Timestamp.valueOf(LocalDate.now().minusMonths(4).atStartOfDay()));
        for (long id = 200; id < 235; id++) point(id, 1, Timestamp.from(Instant.now().minusSeconds(60)));
        MemberPointPageDto first = members.findPointPage(1L, 1, null);
        List<Long> month = new ArrayList<>(pointIds(first));
        month.addAll(pointIds(members.findPointPage(1L, 1, first.getNextBeforeId())));
        assertEquals(36, month.size());
        assertTrue(month.contains(100L));
        assertFalse(month.contains(101L));
        assertEquals(31, fixture.context.getBean(MyPageMapper.class).findPointTransactionPage(1L, null, null, 31).size());
        List<Long> quarter = new ArrayList<>();
        MemberPointPageDto page = members.findPointPage(1L, 3, null);
        quarter.addAll(pointIds(page));
        quarter.addAll(pointIds(members.findPointPage(1L, 3, page.getNextBeforeId())));
        assertTrue(quarter.contains(101L));
        assertFalse(quarter.contains(102L));
    }

    @Test void pointOrderUsesActualSecondsAndCursorCannotComeFromAnotherMember() {
        LocalDate day = LocalDate.now();
        point(100, 1, Timestamp.valueOf(day.atTime(9, 0, 50)));
        point(101, 1, Timestamp.valueOf(day.atTime(9, 0, 10)));
        point(900, 2, Timestamp.valueOf(day.atTime(9, 0, 30)));
        assertEquals(List.of(100L, 101L), pointIds(members.findPointPage(1L, 0, null)));
        assertTrue(members.findPointPage(1L, 0, 900L).getTransactions().isEmpty());
    }

    @Test void pointsApiUsesSessionMemberAndRejectsInvalidQueries() throws Exception {
        point(100, 1, Timestamp.from(Instant.now()));
        point(900, 2, Timestamp.from(Instant.now()));
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new MemberController(members)).build();
        mvc.perform(get("/member/mypage/points")).andExpect(status().isUnauthorized());
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(AuthDto.SESSION_MEMBER_ID, 1L);
        String json = mvc.perform(get("/member/mypage/points").session(session).param("months", "0").param("memberId", "2"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertTrue(json.contains("\"transactionId\":100"));
        assertFalse(json.contains("\"transactionId\":900"));
        mvc.perform(get("/member/mypage/points").session(session).param("months", "12")).andExpect(status().isBadRequest());
        mvc.perform(get("/member/mypage/points").session(session).param("before", "0")).andExpect(status().isBadRequest());
    }

    @Test void pointRowsNameTheFacilityTheyCameFrom() {
        fixture.jdbc.update("INSERT INTO tblReview(review_id,facility_id,member_id,score,content) VALUES (7001,1,1,5,'좋아요')");
        fixture.jdbc.update("INSERT INTO tblReportCategory(report_item_id,item_code,item_name) VALUES (1,'CROWD_LEVEL','혼잡도')");
        fixture.jdbc.update("INSERT INTO tblMemberReport(report_id,facility_id,report_item_id,report_source,reported_at) VALUES (7002,1,1,'CHAT',SYSDATE)");
        sourcedPoint(301, "REVIEW", 7001L, null);
        sourcedPoint(302, "REPORT", 7002L, null);
        sourcedPoint(303, "ADMIN_CANCEL", null, 301L);
        sourcedPoint(304, "TEST", 999L, null);
        java.util.Map<Long, String> names = new java.util.HashMap<>();
        members.findPointPage(1L, 0, null).getTransactions().forEach(row -> names.put(row.getTransactionId(), row.getTargetName()));
        assertEquals("테스트 식당", names.get(301L));
        assertEquals("테스트 식당", names.get(302L));
        assertEquals("테스트 식당", names.get(303L));
        assertNull(names.get(304L));
        fixture.context.getBean(MyPageMapper.class).findPointTransactions(1L).stream().filter(row -> row.getTransactionId() == 301L)
            .forEach(row -> assertEquals("테스트 식당", row.getTargetName()));
    }

    private void sourcedPoint(long id, String sourceType, Long sourceId, Long original) {
        fixture.jdbc.update("INSERT INTO tblPointTransaction(transaction_id,member_id,original_transaction_id,transaction_type,point_amount,balance_after,source_type,source_id,request_key,processed_at) VALUES (?,1,?,'EARN',10,10,?,?,?,?)",
                id, original, sourceType, sourceId, "history-source-" + id, Timestamp.from(Instant.now()));
    }

    @Test void chatPagesReachOlderMessagesWithStableTimeAndIdOrdering() {
        Timestamp time = Timestamp.from(Instant.now().minusSeconds(3600));
        for (long id = 100; id < 305; id++) message(id, 1, time);
        message(900, 1, time);
        message(901, 1, time);
        message(902, 1, Timestamp.from(Instant.now().minusSeconds(31L * 86400)));
        message(903, 2, time);
        fixture.jdbc.update("UPDATE tblChatMessage SET hidden_flag='Y' WHERE message_id=900");
        fixture.jdbc.update("UPDATE tblChatMessage SET usable_flag='N' WHERE message_id=901");
        List<ChatMessageDto> first = rooms.findRecentMessages(1L);
        assertEquals(100, first.size());
        List<ChatMessageDto> second = rooms.findEarlierMessages(1L, first.get(0).getMessageId());
        List<ChatMessageDto> third = rooms.findEarlierMessages(1L, second.get(0).getMessageId());
        assertEquals(100, second.size());
        assertEquals(5, third.size());
        List<Long> ids = new ArrayList<>(messageIds(third));
        ids.addAll(messageIds(second)); ids.addAll(messageIds(first));
        assertEquals(LongStream.range(100, 305).boxed().collect(Collectors.toList()), ids);
        assertTrue(rooms.findEarlierMessages(1L, third.get(0).getMessageId()).isEmpty());
        assertTrue(rooms.findEarlierMessages(1L, 903L).isEmpty());
    }

    @Test void chatCursorUsesActualTimeAndHidesWithdrawnMembersNickname() throws Exception {
        LocalDate day = LocalDate.now();
        message(100, 1, Timestamp.valueOf(day.atTime(8, 0, 10)));
        message(101, 1, Timestamp.valueOf(day.atTime(8, 0, 50)));
        message(102, 1, Timestamp.valueOf(day.atTime(8, 0, 30)));
        fixture.jdbc.update("UPDATE tblMember SET withdrawn_flag='Y' WHERE member_id=1");
        assertEquals(List.of(100L, 102L), messageIds(rooms.findEarlierMessages(1L, 101L)));
        assertTrue(rooms.findEarlierMessages(1L, 101L).stream().allMatch(m -> "탈퇴 회원".equals(m.getNickname())));
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new ChatRoomController(rooms, null)).build();
        mvc.perform(get("/chat/api/rooms/1/messages").param("before", "0")).andExpect(status().isBadRequest());
        mvc.perform(get("/chat/api/rooms/999/messages")).andExpect(status().isNotFound());
    }

    private List<Long> pointIds(MemberPointPageDto page) {
        return page.getTransactions().stream().map(p -> p.getTransactionId()).collect(Collectors.toList());
    }
    private List<Long> messageIds(List<ChatMessageDto> rows) {
        return rows.stream().map(m -> m.getMessageId()).collect(Collectors.toList());
    }
    private void point(long id, long member, Timestamp time) {
        fixture.jdbc.update("INSERT INTO tblPointTransaction(transaction_id,member_id,transaction_type,point_amount,balance_after,source_type,request_key,processed_at) VALUES (?,?,'EARN',10,10,'TEST',?,?)",
                id, member, "history-point-" + id, time);
    }
    private void message(long id, long room, Timestamp time) {
        fixture.jdbc.update("INSERT INTO tblChatMessage(message_id,room_id,member_id,message_type,content,request_key,sent_at) VALUES (?,?,1,'CHAT',?,?,?)",
                id, room, "메시지 " + id, "history-message-" + id, time);
    }
}
