package com.hankki.app.admin;

import com.hankki.app.admin.model.AdminFacilityOperationRequest;
import com.hankki.app.admin.model.AdminFacilityUpdateRequest;
import com.hankki.app.admin.service.AdminFacilityService;
import com.hankki.app.admin.service.AdminMemberService;
import com.hankki.app.common.model.AdminPageQuery;
import java.util.List;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/** 시설 기본정보 수정, 운영 상태, 일괄 처리를 실제 서비스와 SQL로 H2에서 확인한다. */
class AdminFacilityEditAndBatchTest {
    AdminDatabaseIntegrationTest fixture;
    AdminFacilityService facilities;
    AdminMemberService members;

    @BeforeEach void setup() {
        fixture = new AdminDatabaseIntegrationTest();
        fixture.setup();
        facilities = fixture.context.getBean(AdminFacilityService.class);
        members = fixture.context.getBean(AdminMemberService.class);
        fixture.jdbc.update("INSERT INTO tblFacility(facility_id,facility_type,facility_name) VALUES (2,'RESTAURANT','둘째 식당')");
    }
    @AfterEach void close() { fixture.close(); }

    private AdminFacilityUpdateRequest form(String lat, String lng) {
        AdminFacilityUpdateRequest request = new AdminFacilityUpdateRequest();
        request.setFacilityId(2L);
        request.setFacilityName(" 고친 이름 ");
        request.setAddress("서울시 강남구");
        request.setPhone("02-000-0000");
        request.setLatitude(lat);
        request.setLongitude(lng);
        request.setAdminMemberId(1L);
        return request;
    }
    private String text(String sql) { return fixture.jdbc.queryForObject(sql, String.class); }

    @Test void savesBasicInfoWithTrimmedName() {
        assertTrue(facilities.updateInfo(form("37.5", "127.0")));
        assertEquals("고친 이름", text("SELECT facility_name FROM tblFacility WHERE facility_id=2"));
        assertEquals("1", text("SELECT updated_by FROM tblFacility WHERE facility_id=2"));
    }
    @Test void rejectsWrongCoordinatesWithoutSaving() {
        assertThrows(IllegalArgumentException.class, () -> facilities.updateInfo(form("91", "127.0")));
        assertThrows(IllegalArgumentException.class, () -> facilities.updateInfo(form("abc", "127.0")));
        assertThrows(IllegalArgumentException.class, () -> facilities.updateInfo(form("37.5", null)));
        assertEquals("둘째 식당", text("SELECT facility_name FROM tblFacility WHERE facility_id=2"));
    }
    @Test void rejectsEmptyName() {
        AdminFacilityUpdateRequest request = form(null, null);
        request.setFacilityName("  ");
        assertThrows(IllegalArgumentException.class, () -> facilities.updateInfo(request));
    }
    @Test void savesOnlyKnownOperationStatus() {
        AdminFacilityOperationRequest request = new AdminFacilityOperationRequest();
        request.setFacilityId(2L);
        request.setOperationStatus("CLOSED");
        request.setAdminMemberId(1L);
        assertTrue(facilities.updateOperation(request));
        assertEquals("CLOSED", text("SELECT operation_status FROM tblFacility WHERE facility_id=2"));
        assertFalse(facilities.updateOperation(request));
        request.setOperationStatus("WRONG");
        assertThrows(IllegalArgumentException.class, () -> facilities.updateOperation(request));
    }
    @Test void batchChangesOnlyRowsThatDiffer() {
        fixture.jdbc.update("UPDATE tblFacility SET usable_flag='N' WHERE facility_id=2");
        assertEquals(1, facilities.updateUsableBatch(List.of(1L, 2L), "N", 1L));
        assertEquals("N", text("SELECT usable_flag FROM tblFacility WHERE facility_id=1"));
    }
    @Test void batchNeedsSelectionAndValidFlag() {
        assertThrows(IllegalArgumentException.class, () -> facilities.updateUsableBatch(List.of(), "N", 1L));
        assertThrows(IllegalArgumentException.class, () -> facilities.updateUsableBatch(List.of(1L), "X", 1L));
    }
    @Test void memberBatchSkipsSelfAndCountsChanges() {
        assertEquals(1, members.blockBatch(List.of(1L, 2L), "광고", 1L));
        assertEquals("N", text("SELECT blocked_flag FROM tblMember WHERE member_id=1"));
        assertEquals("Y", text("SELECT blocked_flag FROM tblMember WHERE member_id=2"));
        assertEquals(1, members.unblockBatch(List.of(1L, 2L), "소명 확인", 1L));
        assertEquals("N", text("SELECT blocked_flag FROM tblMember WHERE member_id=2"));
    }
    @Test void serviceAdminCannotBeBlocked() {
        fixture.jdbc.update("UPDATE tblAuth SET role_id=4 WHERE member_id=2");
        com.hankki.app.admin.model.AdminMemberBlockRequest request = new com.hankki.app.admin.model.AdminMemberBlockRequest();
        request.setMemberId(2L);
        request.setBlockReason("광고");
        request.setAdminMemberId(1L);
        assertThrows(IllegalArgumentException.class, () -> members.block(request));
        assertEquals(0, members.blockBatch(List.of(1L, 2L), "광고", 1L));
        assertEquals("N", text("SELECT blocked_flag FROM tblMember WHERE member_id=2"));
    }
    @Test void memberBatchNeedsReason() {
        assertThrows(IllegalArgumentException.class, () -> members.blockBatch(List.of(2L), " ", 1L));
        assertEquals("N", text("SELECT blocked_flag FROM tblMember WHERE member_id=2"));
    }
    @Test void blockAndUnblockKeepHistoryWithReasonAndActor() {
        members.blockBatch(List.of(2L), "광고", 1L);
        members.unblockBatch(List.of(2L), "소명 확인", 1L);
        java.util.List<com.hankki.app.admin.model.AdminMemberBlockHistoryDto> history = members.findBlockHistory(2L);
        assertEquals(2, history.size());
        assertEquals("UNBLOCK", history.get(0).getActionType());
        assertEquals("소명 확인", history.get(0).getReason());
        assertEquals("BLOCK", history.get(1).getActionType());
        assertEquals("광고", history.get(1).getReason());
        assertEquals(2, fixture.jdbc.queryForObject("SELECT COUNT(*) FROM tblMemberBlockHistory WHERE member_id=2 AND created_by=1", Integer.class));
    }
    @Test void unblockNeedsReasonAndKeepsBlock() {
        members.blockBatch(List.of(2L), "광고", 1L);
        assertThrows(IllegalArgumentException.class, () -> members.unblockBatch(List.of(2L), " ", 1L));
        assertEquals("Y", text("SELECT blocked_flag FROM tblMember WHERE member_id=2"));
        assertEquals(1, members.findBlockHistory(2L).size());
    }
    @Test void unblockOfNormalMemberLeavesNoHistory() {
        assertEquals(0, members.unblockBatch(List.of(2L), "소명 확인", 1L));
        assertEquals(0, members.findBlockHistory(2L).size());
    }
    @Test void missingHistoryTableKeepsDetailReadableAndRollsBackBlock() {
        fixture.jdbc.execute("DROP TABLE tblMemberBlockHistory");
        org.junit.jupiter.api.Assertions.assertNull(members.findBlockHistory(2L));
        assertThrows(org.springframework.dao.DataAccessException.class, () -> members.blockBatch(List.of(2L), "광고", 1L));
        assertEquals("N", text("SELECT blocked_flag FROM tblMember WHERE member_id=2"));
    }
    @Test void suggestionListLeavesOutDeletedRows() {
        fixture.jdbc.update("INSERT INTO tblInquiry(inquiry_id,member_id,inquiry_type,title,content,public_flag,usable_flag) VALUES (2,2,'TEST_SUGGESTION','지운 건의','내용','Y','N')");
        assertEquals(1, fixture.inquiries.list(1, new AdminPageQuery()).getRows().size());
    }
}
