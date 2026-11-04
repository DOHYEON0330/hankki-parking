package com.hankki.app.admin;

import com.hankki.app.common.model.AdminPageQuery;
import com.hankki.app.point.model.PointQuery;
import com.hankki.app.point.service.PointService;
import com.hankki.app.servicenotice.model.ServiceNoticeQuery;
import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MvcResult;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

/** Cross-menu regression against real controllers/services/SQL in an isolated test database. */
class AdminSixMenuRegressionTest {
    private AdminDatabaseIntegrationTest fixture;
    @BeforeEach void setup() {
        fixture=new AdminDatabaseIntegrationTest();fixture.setup();PointFixtureData.seed(fixture.jdbc);
    }
    @AfterEach void close() {fixture.close();}

    @Test void inputErrorsKeepTheirOwnMenuAndSafeReturnLink() throws Exception {
        String[][] cases={
            {"/admin/dashboard?businessPeriod=INVALID","dashboard","/admin/dashboard"},
            {"/admin/community?status=INVALID","community","/admin/community"},
            {"/admin/reviews?status=INVALID","reviews","/admin/reviews"},
            {"/admin/reviews/requests?status=INVALID","reviews","/admin/reviews/requests"},
            {"/admin/suggestions?status=INVALID","suggestions","/admin/suggestions"},
            {"/admin/notices?status=INVALID","notices","/admin/notices"},
            {"/admin/points/settings?policyId=invalid","point-settings","/admin/points/settings"},
            {"/admin/points?from=2026-02-30","points","/admin/points"}
        };
        for(String[] row:cases) {
            MvcResult result=fixture.mvc.perform(get(row[0]).session(session(1))
                .param("returnUrl","https://example.invalid/")).andReturn();
            assertEquals(400,result.getResponse().getStatus(),row[0]);
            assertErrorContext(result,row[1],row[2]);
        }
    }
    @Test void authenticationFailuresKeepAllSixMenuContextsWithoutData() throws Exception {
        String[][] cases={{"/admin/dashboard","dashboard"},{"/admin/community","community"},
            {"/admin/suggestions","suggestions"},{"/admin/notices","notices"},
            {"/admin/points/settings","point-settings"},{"/admin/points","points"}};
        for(String[] row:cases) {
            MvcResult result=fixture.mvc.perform(get(row[0])).andReturn();
            assertEquals(401,result.getResponse().getStatus());
            assertErrorContext(result,row[1],row[0]);
            for(String key:List.of("rows","stats","inquiry","notices","policies","summary"))
                assertFalse(result.getModelAndView().getModel().containsKey(key),key);
            assertEquals("no-store",result.getResponse().getHeader("Cache-Control"));
        }
    }
    @Test void everyMutationRejectsMissingSessionCsrfAndOrdinaryMember() throws Exception {
        MockHttpSession admin=session(1),ordinary=session(2);
        MvcResult deniedRead=fixture.mvc.perform(get("/admin/dashboard").session(ordinary)).andReturn();
        String ordinaryCsrf=(String)deniedRead.getRequest().getAttribute("csrfToken");
        for(String path:mutationPaths()) {
            assertEquals(401,fixture.mvc.perform(post(path)).andReturn().getResponse().getStatus(),path);
            assertEquals(403,fixture.mvc.perform(post(path).session(admin)).andReturn().getResponse().getStatus(),path);
            assertEquals(403,fixture.mvc.perform(post(path).session(ordinary).param("_csrf",ordinaryCsrf)
                .param("hidden","Y").param("reason","검토").param("revision","stale")
                .param("usableFlag","Y").param("content","답변").param("decision","APPROVE")
                .param("note","검토").param("reviewRevision","stale")).andReturn().getResponse().getStatus(),path);
        }
        assertNoWrites();
    }
    @Test void everyMutationRechecksRoleRevokedAfterOpeningPage() throws Exception {
        MockHttpSession admin=session(1);
        String csrf=(String)fixture.mvc.perform(get("/admin/dashboard").session(admin)).andReturn().getRequest().getAttribute("csrfToken");
        fixture.jdbc.update("UPDATE tblAuth SET role_id=9002 WHERE member_id=1");
        for(String path:mutationPaths()) {
            assertEquals(403,fixture.mvc.perform(post(path).session(admin).param("_csrf",csrf)
                .param("hidden","Y").param("reason","검토").param("revision","stale")
                .param("usableFlag","Y").param("content","답변").param("decision","APPROVE")
                .param("note","검토").param("reviewRevision","stale")).andReturn().getResponse().getStatus(),path);
        }
        assertNoWrites();
    }
    @Test void malformedUnicodeRepliesAreRejectedBeforeWriting() {
        String revision=fixture.inquiries.detail(1,1).getRevision();
        for(String text:List.of("답변\uD800","답변\uDC00","답변\0")) {
            assertThrows(IllegalArgumentException.class,()->fixture.inquiries.reply(1,1,text,revision));
            assertEquals(0,fixture.jdbc.queryForObject("SELECT COUNT(*) FROM tblSuggestionReply",Integer.class));
        }
    }
    @Test void supplementaryUnicodeReplyRoundTripsAtCodePointLimit() {
        String text="🍚".repeat(5000);
        fixture.inquiries.reply(1,1,text,fixture.inquiries.detail(1,1).getRevision());
        assertEquals(text,fixture.inquiries.replies(1,1).get(0).getContent());
    }
    @Test void malformedUnicodeSearchesAreRejectedAcrossAllLists() {
        for(String text:List.of("검색\uD800","검색\uDC00","검색\0")) {
            AdminPageQuery query=new AdminPageQuery();query.setQ(text);
            assertThrows(IllegalArgumentException.class,()->fixture.posts.list(1,query,false));
            assertThrows(IllegalArgumentException.class,()->fixture.reviews.list(1,query));
            assertThrows(IllegalArgumentException.class,()->fixture.reviews.requests(1,query));
            assertThrows(IllegalArgumentException.class,()->fixture.inquiries.list(1,query));
            ServiceNoticeQuery notices=new ServiceNoticeQuery();notices.setQ(text);
            assertThrows(IllegalArgumentException.class,()->fixture.notices.list(1,notices));
            PointQuery points=new PointQuery();points.setQ(text);
            assertThrows(IllegalArgumentException.class,()->fixture.context.getBean(PointService.class).transactions(1,points));
        }
    }
    private static MockHttpSession session(long actor) {
        MockHttpSession session=new MockHttpSession();session.setAttribute("TEST_MEMBER_ID",actor);return session;
    }
    private static void assertErrorContext(MvcResult result,String active,String path) {
        assertEquals("admin/error",result.getModelAndView().getViewName());
        Map<String,Object> model=result.getModelAndView().getModel();
        assertEquals(active,model.get("activeMenu"));assertEquals(path,model.get("errorReturnPath"));
        assertNotNull(model.get("errorReturnLabel"));
    }
    private static List<String> mutationPaths() {
        return List.of("/admin/notices","/admin/notices/1","/admin/notices/1/visibility",
            "/admin/community/posts/1/visibility","/admin/community/comments/1/visibility",
            "/admin/reviews/1/visibility","/admin/reviews/requests/1/decision","/admin/suggestions/1/reply",
            "/admin/points/settings/1","/admin/points/transactions/100/cancel","/admin/points/adjustments");
    }
    private void assertNoWrites() {
        assertEquals(0,fixture.jdbc.queryForObject("SELECT COUNT(*) FROM tblServiceNotice",Integer.class));
        assertEquals(0,fixture.jdbc.queryForObject("SELECT COUNT(*) FROM tblSuggestionReply",Integer.class));
        assertEquals(0,fixture.jdbc.queryForObject("SELECT COUNT(*) FROM tblPost WHERE hidden_flag='Y'",Integer.class));
        assertEquals(0,fixture.jdbc.queryForObject("SELECT COUNT(*) FROM tblComment WHERE hidden_flag='Y'",Integer.class));
        assertEquals(0,fixture.jdbc.queryForObject("SELECT COUNT(*) FROM tblReview WHERE hidden_flag='Y'",Integer.class));
        assertEquals("PENDING",fixture.jdbc.queryForObject("SELECT process_status FROM tblReviewActionRequest WHERE review_request_id=1",String.class));
        assertEquals(2,fixture.jdbc.queryForObject("SELECT COUNT(*) FROM tblPointTransaction",Integer.class));
        assertNull(fixture.jdbc.queryForObject("SELECT updated_by FROM tblPointPolicy WHERE policy_id=1",Long.class));
    }
}
