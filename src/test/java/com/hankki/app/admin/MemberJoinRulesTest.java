package com.hankki.app.admin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.hankki.app.auth.model.AuthDto;
import com.hankki.app.member.controller.MemberController;
import com.hankki.app.member.mapper.MemberMapper;
import com.hankki.app.member.mapper.MyPageMapper;
import com.hankki.app.member.service.MemberService;
import com.hankki.app.member.service.ProfileImageStorageService;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

/** 회원가입 화면의 실행 조건과, DB 제약에 걸렸을 때의 안내를 실제 SQL로 H2에서 확인한다 (F-02-01, F-02-04). */
class MemberJoinRulesTest {
    AdminDatabaseIntegrationTest fixture;
    MockMvc mvc;

    @BeforeEach void setup(@TempDir Path uploads) {
        fixture = new AdminDatabaseIntegrationTest();
        fixture.setup();
        fixture.jdbc.execute("CREATE SEQUENCE IF NOT EXISTS seq_member START WITH 5000");
        MemberService members = new MemberService(fixture.context.getBean(MemberMapper.class), new BCryptPasswordEncoder(4),
            fixture.context.getBean(MyPageMapper.class), new ProfileImageStorageService(fixture.context.getBean(com.hankki.app.common.mapper.UploadedImageMapper.class), uploads.toString()), null);
        mvc = MockMvcBuilders.standaloneSetup(new MemberController(members))
            .setViewResolvers(new InternalResourceViewResolver("/WEB-INF/views/", ".jsp")).build();
    }
    @AfterEach void close() { fixture.close(); }

    private MockHttpServletRequestBuilder join(String id, String nickname, String email) {
        return post("/member/join").param("loginId", id).param("password", "pw-for-test").param("nickname", nickname)
            .param("memberName", "시험").param("email", email).param("phone", "010-1234-5678");
    }
    private MockHttpSession loggedIn(long memberId) {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(AuthDto.SESSION_MEMBER_ID, memberId);
        return session;
    }
    private int count(String id) {
        return fixture.jdbc.queryForObject("SELECT COUNT(*) FROM tblMember WHERE login_id=?", Integer.class, id);
    }

    @Test void guestSeesTheJoinForm() throws Exception {
        assertEquals("member/join", mvc.perform(get("/member/join")).andReturn().getModelAndView().getViewName());
    }

    @Test void loggedInMemberCannotOpenOrSubmitTheJoinForm() throws Exception {
        assertEquals("/map", mvc.perform(get("/member/join").session(loggedIn(1))).andReturn().getResponse().getRedirectedUrl());
        assertEquals("/map", mvc.perform(join("test_newid", "새닉네임", "new@test.com").session(loggedIn(1))).andReturn().getResponse().getRedirectedUrl());
        assertEquals(0, count("test_newid"));
    }

    @Test void guestCanJoin() throws Exception {
        assertEquals("/auth/login?joined=1", mvc.perform(join("test_newid", "새닉네임", "new@test.com")).andReturn().getResponse().getRedirectedUrl());
        assertEquals(1, count("test_newid"));
    }

    @Test void duplicateEmailOnJoinIsNamedAsTheEmail() throws Exception {
        fixture.jdbc.execute("ALTER TABLE tblMember ADD CONSTRAINT uq_test_email UNIQUE (email)");
        mvc.perform(join("test_first", "첫째", "same@test.com")).andReturn();
        MvcResult second = mvc.perform(join("test_second", "둘째", "same@test.com")).andReturn();
        assertEquals("이미 쓰는 이메일이에요.", second.getModelAndView().getModel().get("joinError"));
        assertEquals(0, count("test_second"));
    }

    @Test void duplicateEmailOnProfileUpdateIsNamedAsTheEmail() throws Exception {
        fixture.jdbc.execute("ALTER TABLE tblMember ADD CONSTRAINT uq_test_email UNIQUE (email)");
        mvc.perform(join("test_first", "첫째", "same@test.com")).andReturn();
        mvc.perform(join("test_second", "둘째", "other@test.com")).andReturn();
        long second = fixture.jdbc.queryForObject("SELECT member_id FROM tblMember WHERE login_id='test_second'", Long.class);
        MvcResult update = mvc.perform(post("/member/mypage/info").session(loggedIn(second)).param("nickname", "둘째")
            .param("memberName", "시험").param("email", "same@test.com").param("phone", "010-1234-5678")).andReturn();
        assertEquals("이미 쓰는 이메일이에요.", update.getFlashMap().get("infoError"));
    }
}
