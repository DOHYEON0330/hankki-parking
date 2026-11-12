package com.hankki.app.admin;

import java.util.List;
import org.junit.jupiter.api.*;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MvcResult;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

/** Member, business, facility and data menus behind the shared admin guard, on isolated H2. */
class AdminTeamMenuIntegrationTest {
    private static final List<String> PAGES = List.of("/admin/member/list", "/admin/member/view?memberId=2",
        "/admin/member/list?role=admin&from=2020-01-01&to=2030-01-01&field=loginId&keyword=test&sort=point&size=50&page=1",
        "/admin/business/application/list", "/admin/business/application/list?tab=done", "/admin/business/manager/list",
        "/admin/facility/list", "/admin/facility/list?facilityType=PARKING&fresh=none", "/admin/facility/list?dataStatus=check",
        "/admin/facility/view?facilityId=1", "/admin/data/list");
    private static final List<String> WRITES = List.of("/admin/member/block", "/admin/member/unblock",
        "/admin/business/application/approve", "/admin/business/application/reject",
        "/admin/business/application/revoke", "/admin/facility/usable");
    AdminDatabaseIntegrationTest fixture;

    @BeforeEach void setup() { fixture = new AdminDatabaseIntegrationTest(); fixture.setup(); }
    @AfterEach void close() { fixture.close(); }

    @Test void adminOpensEveryMenuPage() throws Exception {
        for (String page : PAGES) assertEquals(200, open(page, session(1)).getResponse().getStatus(), page);
    }

    @Test void anonymousAndOtherRolesCannotOpenAnyMenuPage() throws Exception {
        for (String page : PAGES) {
            assertEquals(401, fixture.mvc.perform(get(page)).andReturn().getResponse().getStatus(), page);
            assertEquals(403, open(page, session(2)).getResponse().getStatus(), page);
        }
    }

    @Test void browserGoesToLoginOrMapInsteadOfAdminErrorPage() throws Exception {
        MvcResult anonymous = fixture.mvc.perform(get("/admin/member/view?memberId=2").accept("text/html")).andReturn();
        assertEquals(302, anonymous.getResponse().getStatus());
        assertEquals("/auth/login?back=/admin/member/list", anonymous.getResponse().getRedirectedUrl());
        MvcResult member = fixture.mvc.perform(get("/admin/member/list").session(session(2)).accept("text/html")).andReturn();
        assertEquals(302, member.getResponse().getStatus());
        assertEquals("/map", member.getResponse().getRedirectedUrl());
        assertEquals("서비스 관리자만 이용할 수 있어요.", member.getFlashMap().get("flash"));
        // Ajax 요청은 화면 스크립트가 처리하도록 상태 코드를 그대로 받는다
        assertEquals(401, fixture.mvc.perform(get("/admin/member/list").accept("text/html")
            .header("X-Requested-With", "XMLHttpRequest")).andReturn().getResponse().getStatus());
        assertEquals(403, fixture.mvc.perform(get("/admin/member/list").session(session(2)))
            .andReturn().getResponse().getStatus());
    }

    @Test void otherRolesAndMissingCsrfCannotWrite() throws Exception {
        for (String write : WRITES) {
            assertEquals(403, fixture.mvc.perform(post(write).session(session(2)).param("memberId","1")
                .param("blockReason","차단")).andReturn().getResponse().getStatus(), write);
            assertEquals(403, fixture.mvc.perform(post(write).session(session(1)).param("memberId","2")
                .param("blockReason","차단")).andReturn().getResponse().getStatus(), write);
        }
        assertEquals(0, fixture.jdbc.queryForObject("SELECT COUNT(*) FROM tblMember WHERE blocked_flag='Y'", Integer.class));
    }

    @Test void adminBlockRecordsTheSessionMemberAsActor() throws Exception {
        assertEquals(302, adminPost("/admin/member/block", "memberId","2", "blockReason","시험 차단", "adminMemberId","2"));
        assertEquals("Y", fixture.jdbc.queryForObject("SELECT blocked_flag FROM tblMember WHERE member_id=2", String.class));
        assertEquals(1L, fixture.jdbc.queryForObject("SELECT updated_by FROM tblMember WHERE member_id=2", Long.class));
    }

    @Test void adminUnblockNeedsReasonAndRecordsIt() throws Exception {
        adminPost("/admin/member/block", "memberId","2", "blockReason","시험 차단");
        assertEquals(302, adminPost("/admin/member/unblock", "memberId","2"));
        assertEquals("Y", fixture.jdbc.queryForObject("SELECT blocked_flag FROM tblMember WHERE member_id=2", String.class));
        assertEquals(302, adminPost("/admin/member/unblock", "memberId","2", "unblockReason","소명 확인"));
        assertEquals("N", fixture.jdbc.queryForObject("SELECT blocked_flag FROM tblMember WHERE member_id=2", String.class));
        assertEquals("소명 확인", fixture.jdbc.queryForObject("SELECT reason FROM tblMemberBlockHistory WHERE member_id=2 AND action_type='UNBLOCK'", String.class));
    }

    @Test void adminCannotBlockItself() throws Exception {
        adminPost("/admin/member/block", "memberId","1", "blockReason","시험 차단");
        assertEquals("N", fixture.jdbc.queryForObject("SELECT blocked_flag FROM tblMember WHERE member_id=1", String.class));
    }

    @Test void approvalGrantsRoleAndFacilityThenRevocationRemovesThem() throws Exception {
        seedApplication();
        fixture.jdbc.execute("CREATE SEQUENCE seq_auth START WITH 100");
        fixture.jdbc.execute("CREATE SEQUENCE seq_business_manager START WITH 100");
        adminPost("/admin/business/application/approve", "applicationId","7");
        assertEquals("APPROVED", status());
        assertEquals(2, fixture.jdbc.queryForObject("SELECT role_id FROM tblAuth WHERE member_id=3", Integer.class));
        assertEquals(1, count("tblBusinessManager WHERE member_id=3 AND facility_id=2 AND usable_flag='Y'"));
        adminPost("/admin/business/application/revoke", "applicationId","7", "revokedReason","시험 회수");
        assertEquals("REVOKED", status());
        assertEquals(0, count("tblAuth WHERE member_id=3"));
        assertEquals(0, count("tblBusinessManager WHERE member_id=3 AND usable_flag='Y'"));
    }

    @Test void approvalRollsBackWhenAStepFails() throws Exception {
        seedApplication();
        fixture.jdbc.execute("CREATE SEQUENCE seq_auth START WITH 100");
        adminPost("/admin/business/application/approve", "applicationId","7");   // seq_business_manager is missing
        assertEquals("PENDING", status());
        assertEquals(0, count("tblAuth WHERE member_id=3"));
    }

    private void seedApplication() {
        fixture.jdbc.update("INSERT INTO tblMember(member_id,login_id,password_hash,nickname,member_name,email) VALUES (3,'test3','unused','회원3','테스트','test3@example.invalid')");
        fixture.jdbc.update("INSERT INTO tblFacility(facility_id,facility_type,facility_name) VALUES (2,'RESTAURANT','신청 식당')");
        fixture.jdbc.update("INSERT INTO tblBusinessApplication(application_id,facility_id,member_id,place_type) VALUES (7,2,3,'RESTAURANT')");
    }
    private String status() {
        return fixture.jdbc.queryForObject("SELECT approval_status FROM tblBusinessApplication WHERE application_id=7", String.class);
    }
    private int count(String from) {
        return fixture.jdbc.queryForObject("SELECT COUNT(*) FROM " + from, Integer.class);
    }
    private int adminPost(String url, String... params) throws Exception {
        MockHttpSession admin = session(1);
        String csrf = (String) open("/admin/member/list", admin).getRequest().getAttribute("csrfToken");
        var request = post(url).session(admin).param("_csrf", csrf);
        for (int i = 0; i < params.length; i += 2) request.param(params[i], params[i+1]);
        return fixture.mvc.perform(request).andReturn().getResponse().getStatus();
    }

    private MvcResult open(String page, MockHttpSession session) throws Exception {
        return fixture.mvc.perform(get(page).session(session)).andReturn();
    }
    private static MockHttpSession session(long memberId) {
        MockHttpSession session = new MockHttpSession(); session.setAttribute("TEST_MEMBER_ID", memberId);
        session.setAttribute("memberId", memberId); return session;
    }
}
