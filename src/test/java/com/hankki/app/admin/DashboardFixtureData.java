package com.hankki.app.admin;
import org.springframework.jdbc.core.JdbcTemplate;

/** Isolated read-only browser fixture only. Never inserted into the shared Oracle service. */
final class DashboardFixtureData {
    static void seed(JdbcTemplate jdbc) {
        java.time.LocalDate today=jdbc.queryForObject("SELECT SYSDATE FROM dual",java.sql.Timestamp.class).toLocalDateTime().toLocalDate();
        jdbc.update("INSERT INTO tblChatRoom(room_id,facility_id,place_type) VALUES (1,1,'TEST_ROOM')");
        jdbc.update("INSERT INTO tblChatMessage(message_id,room_id,member_id,message_type,content,request_key,sent_at) VALUES (1,1,2,'TEST_MESSAGE','화면 검증 메시지','fixture-message',TRUNC(SYSDATE))");
        jdbc.update("INSERT INTO tblReportCategory(report_item_id,item_code,item_name) VALUES (1,'TEST_ITEM','화면 검증 항목')");
        for(int id=1;id<=12;id++) jdbc.update("INSERT INTO tblMemberReport(report_id,facility_id,report_item_id,report_source,reported_at) VALUES (?,1,1,'TEST_SOURCE',?)",id,java.sql.Timestamp.valueOf(today.minusDays(id).atTime(9,0)));
        jdbc.update("INSERT INTO tblMemberReport(report_id,facility_id,report_item_id,report_source,reported_at) VALUES (20,1,1,'TEST_SOURCE',TRUNC(SYSDATE))");
        jdbc.update("INSERT INTO tblBusinessApplication(application_id,facility_id,member_id,place_type,approved_at) VALUES (101,1,2,'TEST_TYPE',TRUNC(SYSDATE)-2)");
        jdbc.update("INSERT INTO tblBusinessApplication(application_id,facility_id,member_id,place_type,approved_at,revoked_at) VALUES (102,1,2,'TEST_TYPE',TRUNC(SYSDATE)-35,TRUNC(SYSDATE)-1)");
        jdbc.update("INSERT INTO tblFacility(facility_id,facility_type,facility_name,api_source_type,api_source_id,created_at) VALUES (2,'TEST_TYPE','원본 연결 화면 검증','RESTAURANT_API','fixture-api-2',TRUNC(SYSDATE))");
        jdbc.update("INSERT INTO tblFacility(facility_id,facility_type,facility_name,api_source_type,api_source_id,created_at) VALUES (3,'TEST_TYPE','원본 연결 화면 검증','PARKING_API','fixture-api-3',TRUNC(SYSDATE)-1)");
    }
}
