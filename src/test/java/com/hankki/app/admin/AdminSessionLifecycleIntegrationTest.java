package com.hankki.app.admin;

import com.hankki.app.admin.controller.*;
import com.hankki.app.admin.security.*;
import com.hankki.app.admin.service.AdminDashboardService;
import com.hankki.app.inquiry.model.InquiryDto;
import com.hankki.app.point.service.PointService;
import java.math.BigDecimal;
import java.util.*;
import javax.servlet.http.HttpSession;
import org.junit.jupiter.api.*;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.*;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

/** Real controllers/advice and isolated DB: expired sessions expose no menu data or writes. */
class AdminSessionLifecycleIntegrationTest {
    private AdminDatabaseIntegrationTest fixture;
    private MockMvc raced;
    @BeforeEach void setup() {
        fixture=new AdminDatabaseIntegrationTest();fixture.setup();PointFixtureData.seed(fixture.jdbc);
        AdminSessionIdentity identity=new ConfiguredSessionIdentity("TEST_MEMBER_ID");
        raced=MockMvcBuilders.standaloneSetup(new AdminWorkspaceController(fixture.context.getBean(AdminDashboardService.class)),
            new AdminCommunityController(fixture.posts,fixture.reviews),new AdminContentController(fixture.reviews),
            new AdminReviewActionRequestController(fixture.reviews),new AdminInquiryController(fixture.inquiries),
            new AdminServiceNoticeController(fixture.notices),new AdminPointController(fixture.context.getBean(PointService.class)))
            .addInterceptors(new AdminNoticeInterceptor(request->{long actor=identity.memberId(request);HttpSession session=request.getSession(false);session.invalidate();return actor;},id->{}))
            .setControllerAdvice(new AdminServiceNoticeErrors()).build();
    }
    @AfterEach void close(){fixture.close();}
    @Test void sessionExpiryAcrossAllSixMenusReturns401AndNoPrivateModel() throws Exception {
        String[][] cases={{"/admin/dashboard","dashboard"},{"/admin/community","community"},
            {"/admin/reviews","reviews"},{"/admin/reviews/requests","reviews"},
            {"/admin/suggestions?selectedId=1","suggestions"},{"/admin/notices","notices"},
            {"/admin/notices/new","notices"},{"/admin/points/settings","point-settings"},{"/admin/points","points"}};
        for(String[] row:cases) {
            MvcResult result=raced.perform(get(row[0]).session(admin())).andReturn();
            assertEquals(401,result.getResponse().getStatus(),row[0]);assertEquals("admin/error",result.getModelAndView().getViewName());
            Map<String,Object> model=result.getModelAndView().getModel();assertEquals(row[1],model.get("activeMenu"));
            for(String key:List.of("rows","stats","inquiry","replies","notices","policies","summary","form"))assertFalse(model.containsKey(key),key);
            assertNull(result.getRequest().getAttribute(AdminNoticeInterceptor.MEMBER));assertNull(result.getRequest().getAttribute("csrfToken"));
        }
    }
    @Test void sessionExpiryBeforeAllMutationHandlersPreventsAnyWrites() throws Exception {
        for(String route:List.of("/admin/notices","/admin/notices/1","/admin/notices/1/visibility",
            "/admin/community/posts/1/visibility","/admin/community/comments/1/visibility","/admin/reviews/1/visibility",
            "/admin/reviews/requests/1/decision","/admin/suggestions/1/reply","/admin/points/settings/1",
            "/admin/points/transactions/100/cancel","/admin/points/adjustments")) {
            assertEquals(401,raced.perform(post(route).session(admin()).param("_csrf","old-token")).andReturn().getResponse().getStatus(),route);
        }
        assertEquals(0,fixture.jdbc.queryForObject("SELECT COUNT(*) FROM tblServiceNotice",Integer.class));
        assertEquals(0,fixture.jdbc.queryForObject("SELECT COUNT(*) FROM tblSuggestionReply",Integer.class));
        for(String table:List.of("tblPost","tblComment","tblReview"))assertEquals(0,fixture.jdbc.queryForObject("SELECT COUNT(*) FROM "+table+" WHERE hidden_flag='Y'",Integer.class));
        assertEquals("PENDING",fixture.jdbc.queryForObject("SELECT process_status FROM tblReviewActionRequest WHERE review_request_id=1",String.class));
        assertEquals(2,fixture.jdbc.queryForObject("SELECT COUNT(*) FROM tblPointTransaction",Integer.class));
        assertEquals(new BigDecimal("150"),fixture.jdbc.queryForObject("SELECT point_balance FROM tblMember WHERE member_id=2",BigDecimal.class));
        assertNull(fixture.jdbc.queryForObject("SELECT updated_by FROM tblPointPolicy WHERE policy_id=1",Long.class));
    }
    @Test void administratorCanReadAnotherMembersPrivateSuggestionAndOfficialReply() throws Exception {
        fixture.inquiries.reply(1,1,"비공개 건의의 공식 답변",fixture.inquiries.detail(1,1).getRevision());
        String route="/admin/suggestions?selectedId=1&q=&status=ALL&publicFlag=ALL&page=1";
        MvcResult result=fixture.mvc.perform(get(route).session(admin())).andReturn();
        assertEquals(200,result.getResponse().getStatus());
        InquiryDto inquiry=(InquiryDto)result.getModelAndView().getModel().get("inquiry");
        assertEquals("N",inquiry.getPublicFlag());assertEquals("비공개 원문",inquiry.getContent());
        assertEquals(2L,fixture.jdbc.queryForObject("SELECT member_id FROM tblInquiry WHERE inquiry_id=1",Long.class));
        assertEquals(1,((List<?>)result.getModelAndView().getModel().get("replies")).size());
        MockHttpSession ordinary=new MockHttpSession();ordinary.setAttribute("TEST_MEMBER_ID",2L);
        MvcResult denied=fixture.mvc.perform(get(route).session(ordinary)).andReturn();assertEquals(403,denied.getResponse().getStatus());
        assertFalse(denied.getModelAndView().getModel().containsKey("inquiry"));assertFalse(denied.getModelAndView().getModel().containsKey("replies"));
        fixture.jdbc.update("UPDATE tblAuth SET role_id=9002 WHERE member_id=1");
        assertEquals(403,fixture.mvc.perform(get(route).session(admin())).andReturn().getResponse().getStatus());
    }
    private static MockHttpSession admin(){MockHttpSession session=new MockHttpSession();session.setAttribute("TEST_MEMBER_ID",1L);return session;}
}
