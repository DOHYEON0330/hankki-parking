package com.hankki.app.admin;

import com.hankki.app.admin.controller.AdminPointController;
import com.hankki.app.admin.controller.AdminServiceNoticeErrors;
import com.hankki.app.admin.security.AdminNoticeInterceptor;
import com.hankki.app.auth.controller.AuthController;
import com.hankki.app.member.mapper.MemberMapper;
import com.hankki.app.member.mapper.MyPageMapper;
import com.hankki.app.member.service.MemberService;
import com.hankki.app.point.service.PointService;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.*;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

/** The real AuthController and admin interceptor on isolated H2. Not a real Oracle or browser login. */
class AdminLoginIntegrationTest {
    private static final String ADMIN_PAGE = "/admin/points";
    private final String password = UUID.randomUUID().toString();
    AdminDatabaseIntegrationTest fixture;
    MockMvc mvc;

    @BeforeEach void setup() {
        fixture = new AdminDatabaseIntegrationTest();
        fixture.setup(Map.of("ADMIN_SESSION_MEMBER_ID_ATTRIBUTE","memberId","ADMIN_SERVICE_ROLE_ID","4"));
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(4);
        fixture.jdbc.update("UPDATE tblMember SET password_hash=?", encoder.encode(password));
        fixture.jdbc.update("UPDATE tblAuth SET role_id=4 WHERE member_id=1");
        fixture.jdbc.update("UPDATE tblAuth SET role_id=2 WHERE member_id=2");
        PointFixtureData.seed(fixture.jdbc);
        // 로그인 통합 시험은 프로필 사진 저장·즐겨찾기 기능을 호출하지 않는다.
        MemberService members = new MemberService(fixture.context.getBean(MemberMapper.class), encoder,
            fixture.context.getBean(MyPageMapper.class), null, null);
        mvc = MockMvcBuilders.standaloneSetup(new AuthController(members),
                new AdminPointController(fixture.context.getBean(PointService.class)))
            .addMappedInterceptors(new String[]{"/admin/**"}, fixture.context.getBean(AdminNoticeInterceptor.class))
            .setControllerAdvice(new AdminServiceNoticeErrors()).build();
    }
    @AfterEach void close() { fixture.close(); }

    @Test void adminLogsInAndReturnsToTheRequestedPage() throws Exception {
        MvcResult login = login("test1", password);
        assertEquals(ADMIN_PAGE, login.getResponse().getRedirectedUrl());
        MockHttpSession session = session(login);
        assertEquals(1L, session.getAttribute("memberId"));
        assertEquals(200, status(session));
    }

    @Test void wrongPasswordLeavesTheAdminClosed() throws Exception {
        MvcResult login = login("test1", "wrong-" + password);
        assertTrue(login.getResponse().getRedirectedUrl().startsWith("/auth/login?error=fail"));
        assertEquals(401, mvc.perform(get(ADMIN_PAGE)).andReturn().getResponse().getStatus());
    }

    @Test void memberWithAnotherRoleIsLoggedInButForbidden() throws Exception {
        assertEquals(403, status(session(login("test2", password))));
    }

    @Test void sharedLogoutEndsAdminAccess() throws Exception {
        MockHttpSession session = session(login("test1", password));
        assertEquals(200, status(session));
        MvcResult logout = mvc.perform(post("/auth/logout").session(session)).andReturn();
        assertEquals("/map", logout.getResponse().getRedirectedUrl());
        assertTrue(session.isInvalid());
        assertEquals(401, status(session));
    }

    @Test void anonymousErrorOffersLoginThatReturnsToAFixedAdminPath() throws Exception {
        MvcResult denied = mvc.perform(get(ADMIN_PAGE)).andReturn();
        assertEquals(401, denied.getResponse().getStatus());
        assertEquals("/auth/login?back=/admin/points", denied.getModelAndView().getModel().get("errorLoginPath"));
    }

    @Test void adminWithoutAnAdminPageToReturnToGoesToTheAdminHome() throws Exception {
        assertEquals("/admin/dashboard", login("test1", password, "").getResponse().getRedirectedUrl());
        assertEquals("/admin/dashboard", login("test1", password, "/post/list").getResponse().getRedirectedUrl());
    }

    @Test void memberReturnsToThePageTheyWereOn() throws Exception {
        assertEquals("/post/list", login("test2", password, "/post/list").getResponse().getRedirectedUrl());
    }

    @Test void blockedMemberGoesToTheMapWithTheLimitNotice() throws Exception {
        fixture.jdbc.update("UPDATE tblMember SET blocked_flag='Y' WHERE login_id='test2'");
        MvcResult login = login("test2", password, "/post/list");
        assertEquals("/map", login.getResponse().getRedirectedUrl());
        assertTrue(String.valueOf(login.getFlashMap().get("flash")).contains("조회와 건의게시판만"));
        assertNotNull(session(login).getAttribute("memberId"));
    }

    private MvcResult login(String id, String pw) throws Exception {
        return login(id, pw, ADMIN_PAGE);
    }
    private MvcResult login(String id, String pw, String back) throws Exception {
        return mvc.perform(post("/auth/login").param("id",id).param("pw",pw).param("back",back)).andReturn();
    }
    private static MockHttpSession session(MvcResult login) {
        return (MockHttpSession) login.getRequest().getSession(false);
    }
    private int status(MockHttpSession session) throws Exception {
        return mvc.perform(get(ADMIN_PAGE).session(session)).andReturn().getResponse().getStatus();
    }
}
