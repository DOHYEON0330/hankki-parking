package com.hankki.app.admin;

import com.hankki.app.chat.mapper.ChatMessageMapper;
import com.hankki.app.chat.model.ChatReportSummaryDto;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/** 최근 20분 혼잡도 집계와 10분 제보 제한 SQL. GPS 인증·자동 인정된 제보 중 회원별 최신 건만 세는지 H2에서 확인한다. */
class ChatReportSummaryTest {
    AdminDatabaseIntegrationTest fixture;
    ChatMessageMapper mapper;

    @BeforeEach void setup() {
        fixture = new AdminDatabaseIntegrationTest();
        fixture.setup();
        mapper = fixture.context.getBean(ChatMessageMapper.class);
        fixture.jdbc.update("INSERT INTO tblChatRoom(room_id,facility_id,place_type) VALUES (1,1,'TEST')");
        fixture.jdbc.update("INSERT INTO tblReportCategory(report_item_id,item_code,item_name) VALUES (1,'CROWD_LEVEL','혼잡도')");
    }
    @AfterEach void close() { fixture.close(); }

    @Test void emptyRoomHasNoCrowdLevel() {
        ChatReportSummaryDto summary = mapper.findRecentReportSummary(1L);
        assertEquals(0, summary.getMemberCount());
        assertNull(summary.getCrowdLevel());
    }

    @Test void countsOnlyEachMembersLatestCrowdReport() {
        report(1, 1, "LOW", 5);
        report(2, 1, "HIGH", 1);
        report(3, 2, "HIGH", 2);
        report(4, 2, "대기 10분", 0);
        ChatReportSummaryDto summary = mapper.findRecentReportSummary(1L);
        assertEquals(2, summary.getMemberCount());
        assertEquals(0, summary.getLowCount());
        assertEquals(2, summary.getHighCount());
        assertEquals("HIGH", summary.getCrowdLevel());
    }

    @Test void ignoresReportsOlderThanTwentyMinutes() {
        report(1, 1, "HIGH", 21);
        assertEquals(0, mapper.findRecentReportSummary(1L).getMemberCount());
    }

    @Test void memberDetailCountsOneChatReportOnceEvenWithSeveralItems() {
        report(1, 1, "HIGH", 1);
        fixture.jdbc.update("UPDATE tblMemberReport SET created_by=1 WHERE report_id=1");
        fixture.jdbc.update("INSERT INTO tblMemberReport(report_id,facility_id,message_id,report_item_id,report_source,text_value,reported_at,created_by) VALUES (2,1,1,1,'CHAT','10',SYSDATE,1)");
        fixture.jdbc.update("INSERT INTO tblMemberReport(report_id,facility_id,report_item_id,report_source,reported_at,created_by) VALUES (3,1,1,'CHAT',SYSDATE,1)");
        assertEquals(2, fixture.context.getBean(com.hankki.app.admin.mapper.AdminMemberMapper.class).findById(1L).getReportCount());
    }

    @Test void countsApprovedReportsWithoutGps() {
        report(1, 1, "HIGH", 1, "APPROVED", "NOT_VERIFIED");
        assertEquals(1, mapper.findRecentReportSummary(1L).getMemberCount());
    }

    @Test void ignoresReportsNotApproved() {
        report(1, 1, "HIGH", 1, "PENDING", "NOT_VERIFIED");
        assertEquals(0, mapper.findRecentReportSummary(1L).getMemberCount());
    }

    @Test void limitsSameItemReportsForTenMinutes() {
        report(1, 1, "HIGH", 9);
        report(2, 2, "HIGH", 11);
        assertEquals(1, mapper.hasRecentApprovedReport(1L, 1L, 1L));
        assertEquals(0, mapper.hasRecentApprovedReport(2L, 1L, 1L));
    }

    private void report(long id, long member, String value, int minutesAgo) {
        report(id, member, value, minutesAgo, "APPROVED", "VERIFIED");
    }

    private void report(long id, long member, String value, int minutesAgo, String checkStatus, String gpsStatus) {
        fixture.jdbc.update("INSERT INTO tblChatMessage(message_id,room_id,member_id,message_type,content,request_key,sent_at) VALUES (?,1,?,'REPORT','제보',?,SYSDATE-(?/1440.0))", id, member, "key" + id, minutesAgo);
        fixture.jdbc.update("INSERT INTO tblMemberReport(report_id,facility_id,message_id,report_item_id,report_source,text_value,reported_at,check_status,gps_status) VALUES (?,1,?,1,'CHAT',?,SYSDATE-(?/1440.0),?,?)", id, id, value, minutesAgo, checkStatus, gpsStatus);
    }
}
