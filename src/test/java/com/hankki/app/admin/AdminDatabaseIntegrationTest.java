package com.hankki.app.admin;

import com.hankki.app.admin.config.AdminModuleConfiguration;
import com.hankki.app.admin.controller.*;
import com.hankki.app.admin.security.*;
import com.hankki.app.admin.service.*;
import com.hankki.app.common.model.*;
import com.hankki.app.inquiry.service.InquiryService;
import com.hankki.app.post.service.PostService;
import com.hankki.app.review.service.ReviewService;
import com.hankki.app.servicenotice.model.*;
import com.hankki.app.servicenotice.service.*;
import java.util.*;
import java.util.concurrent.*;
import javax.sql.DataSource;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.session.SqlSessionFactory;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.*;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.*;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.*;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.junit.jupiter.api.Assertions.*;

/** Executes production MyBatis SQL and transactional services in isolated H2 Oracle mode.
 * This does not establish Oracle SQL or team login integration compatibility. */
class AdminDatabaseIntegrationTest {
    @Configuration
    @Profile("admin-fixture")
    @Import(AdminModuleConfiguration.class)
    @MapperScan(basePackages="com.hankki.app", annotationClass=Mapper.class)
    @ComponentScan(basePackages="com.hankki.app", useDefaultFilters=false,
        // Only the admin services: login and chat services need web beans outside this fixture.
        includeFilters=@ComponentScan.Filter(type=FilterType.ASSIGNABLE_TYPE, classes={
            AdminDashboardService.class, PostService.class, ReviewService.class, InquiryService.class,
            AdminMemberService.class, AdminBusinessService.class, AdminFacilityService.class, AdminDataService.class,
            com.hankki.app.point.service.PointService.class}))
    static class FixtureConfig {
        @Bean DataSource dataSource() {
            JdbcDataSource ds = new JdbcDataSource();
            ds.setURL("jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=Oracle;DB_CLOSE_DELAY=-1;LOCK_TIMEOUT=6000");
            new ResourceDatabasePopulator(new ClassPathResource("admin-schema.sql")).execute(ds);
            return ds;
        }
        @Bean SqlSessionFactory sessionFactory(DataSource ds) throws Exception {
            SqlSessionFactoryBean factory = new SqlSessionFactoryBean(); factory.setDataSource(ds);
            factory.setConfigLocation(new ClassPathResource("config/mybatis-config.xml"));
            factory.setMapperLocations(new PathMatchingResourcePatternResolver().getResources("classpath*:mappers/**/*.xml"));
            return factory.getObject();
        }
    }
    AnnotationConfigApplicationContext context;
    JdbcTemplate jdbc;
    PostService posts;
    InquiryService inquiries;
    ServiceNoticeService notices;
    ReviewService reviews;
    MockMvc mvc;
    @BeforeEach void setup() {
        setup(Collections.emptyMap());
    }
    void setup(Map<String,Object> additionalProperties) {
        context = new AnnotationConfigApplicationContext();
        context.getEnvironment().setActiveProfiles("admin-fixture");
        context.getEnvironment().getPropertySources().addFirst(new MapPropertySource("testOnly", Map.of(
            "ADMIN_SERVICE_ROLE_ID", "9001", "ADMIN_SESSION_MEMBER_ID_ATTRIBUTE", "TEST_MEMBER_ID",
            "ADMIN_SUGGESTION_REPLY_MODE", "SINGLE_ACTIVE", "ADMIN_NOTICE_ID_MODE", "RANDOM_LONG", "ADMIN_REPLY_ID_MODE", "RANDOM_LONG", "ADMIN_SUGGESTION_TYPE", "TEST_SUGGESTION")));
        context.getEnvironment().getPropertySources().addFirst(new MapPropertySource("pointTestOnly",Map.of(
            "ADMIN_POINT_CANCELLATION_MODE","GRANT_REVERSAL","ADMIN_POINT_REWARD_TRANSACTION_TYPE","TEST_REWARD",
            "ADMIN_POINT_CANCEL_TRANSACTION_TYPE","TEST_CANCEL","ADMIN_POINT_CANCEL_SOURCE_TYPE","TEST_CANCEL_SOURCE",
            "ADMIN_POINT_TRANSACTION_ID_MODE","RANDOM_LONG")));
        context.getEnvironment().getPropertySources().addFirst(new MapPropertySource("additionalTestOnly",additionalProperties));
        context.register(FixtureConfig.class); context.refresh();
        jdbc = new JdbcTemplate(context.getBean(DataSource.class));
        for (long id : new long[] {1,2}) jdbc.update("INSERT INTO tblMember(member_id,login_id,password_hash,nickname,member_name,email) VALUES (?,?,?,?,?,?)",
            id,"test"+id,"test-only-unused", "회원"+id,"테스트", "test"+id+"@example.invalid");
        jdbc.update("INSERT INTO tblAuth(auth_id,member_id,role_id) VALUES (1,1,9001)");
        jdbc.update("INSERT INTO tblAuth(auth_id,member_id,role_id) VALUES (2,2,9002)");
        jdbc.update("INSERT INTO tblFacility(facility_id,facility_type,facility_name) VALUES (1,'TEST_RESTAURANT','테스트 식당')");
        jdbc.update("INSERT INTO tblBusinessManager(business_manager_id,facility_id,member_id) VALUES (1,1,2)");
        jdbc.update("INSERT INTO tblReview(review_id,facility_id,member_id,score,content) VALUES (1,1,2,5,'리뷰 <script>alert(1)</script>')");
        jdbc.update("INSERT INTO tblReviewActionRequest(review_request_id,review_id,business_manager_id,request_type,reason) VALUES (1,1,1,'TEST_TYPE','검토 요청')");
        jdbc.update("INSERT INTO tblPost(post_id,member_id,post_type,title,content) VALUES (1,2,'TEST_QUESTION','첫 게시글','원문 <script>alert(1)</script>')");
        jdbc.update("INSERT INTO tblComment(comment_id,post_id,content,created_by) VALUES (1,1,'댓글 원문',2)");
        jdbc.update("INSERT INTO tblInquiry(inquiry_id,member_id,inquiry_type,title,content,public_flag) VALUES (1,2,'TEST_SUGGESTION','비공개 건의','비공개 원문','N')");
        posts = context.getBean(PostService.class); inquiries = context.getBean(InquiryService.class);
        notices = context.getBean(ServiceNoticeService.class); reviews = context.getBean(ReviewService.class);
        mvc = MockMvcBuilders.standaloneSetup(new AdminServiceNoticeController(notices), new AdminCommunityController(posts,reviews),
            new AdminInquiryController(inquiries), new AdminWorkspaceController(context.getBean(AdminDashboardService.class)),
            new AdminContentController(reviews), new AdminReviewActionRequestController(reviews),
            new AdminPointController(context.getBean(com.hankki.app.point.service.PointService.class)),
            new AdminMemberController(context.getBean(AdminMemberService.class)), new AdminBusinessController(context.getBean(AdminBusinessService.class), context.getBean(AdminFacilityService.class)),
            new AdminFacilityController(context.getBean(AdminFacilityService.class)), new AdminDataController(context.getBean(AdminDataService.class)))
            .addInterceptors(context.getBean(AdminNoticeInterceptor.class)).setControllerAdvice(new AdminServiceNoticeErrors()).build();
    }
    @AfterEach void close() { if (context != null) context.close(); }
    @Test void noticeCrudExecutesCorrectTableAndRejectsStaleEdits() {
        ServiceNoticeWriteRequest form = new ServiceNoticeWriteRequest(); form.setTitle("공지"); form.setContent("공지 원문"); form.setUsableFlag("Y");
        long id = notices.create(1,form);
        ServiceNoticeDto before = notices.detail(1,id); assertEquals("공지 원문",before.getContent());
        assertEquals(1, notices.list(1,new ServiceNoticeQuery()).getTotal());
        form.setTitle("수정 공지"); form.setRevision(NoticeRevision.of(before)); notices.update(1,id,form);
        assertEquals(409, assertThrows(NoticeProblem.class, () -> notices.update(1,id,form)).getStatus());
        ServiceNoticeDto current = notices.detail(1,id); notices.visibility(1,id,"N",NoticeRevision.of(current));
        assertEquals("공지 원문",notices.detail(1,id).getContent()); assertEquals("N",notices.detail(1,id).getUsableFlag());
        ServiceNoticeQuery query = new ServiceNoticeQuery(); query.setStatus("Y"); assertEquals(0,notices.list(1,query).getTotal());
    }
    @Test void noticeFormReplayReturnsSameCommittedNotice() throws Exception {
        MockHttpSession session = new MockHttpSession(); session.setAttribute("TEST_MEMBER_ID",1L);
        MvcResult form = mvc.perform(get("/admin/notices/new").session(session)).andReturn();
        ServiceNoticeWriteRequest input = (ServiceNoticeWriteRequest) form.getModelAndView().getModel().get("form");
        assertNotNull(input.getSubmissionToken());
        String csrf = (String) form.getRequest().getAttribute("csrfToken");
        String location = null;
        for (int i=0;i<2;i++) {
            MvcResult saved = mvc.perform(post("/admin/notices").session(session).param("_csrf",csrf)
                .param("submissionToken",input.getSubmissionToken()).param("title","한 번만 등록")
                .param("content","원문").param("usableFlag","Y").param("createdBy","2")).andReturn();
            assertEquals(302,saved.getResponse().getStatus());
            if (location != null) assertEquals(location,saved.getResponse().getRedirectedUrl());
            location = saved.getResponse().getRedirectedUrl();
        }
        assertEquals(1,jdbc.queryForObject("SELECT COUNT(*) FROM tblServiceNotice",Integer.class));
        assertEquals(1,jdbc.queryForObject("SELECT created_by FROM tblServiceNotice",Long.class));
    }
    @Test void unconfiguredNoticeCreationIsVisibleInFormAndManualPostCannotWrite() throws Exception {
        ServiceNoticeService unconfigured = new ServiceNoticeService(
            context.getBean(com.hankki.app.servicenotice.mapper.ServiceNoticeMapper.class),
            context.getBean(AdminAuthorization.class), new ConfiguredNoticeIdGenerator(null));
        MockMvc guarded = MockMvcBuilders.standaloneSetup(new AdminServiceNoticeController(unconfigured))
            .addInterceptors(context.getBean(AdminNoticeInterceptor.class)).setControllerAdvice(new AdminServiceNoticeErrors()).build();
        MockHttpSession session = new MockHttpSession(); session.setAttribute("TEST_MEMBER_ID",1L);
        MvcResult form = guarded.perform(get("/admin/notices/new").session(session)).andReturn();
        assertEquals(200,form.getResponse().getStatus());
        assertEquals(Boolean.FALSE,form.getModelAndView().getModel().get("noticeCreationConfigured"));
        ServiceNoticeWriteRequest input = (ServiceNoticeWriteRequest)form.getModelAndView().getModel().get("form");
        MvcResult denied = guarded.perform(post("/admin/notices").session(session)
            .param("_csrf",(String)form.getRequest().getAttribute("csrfToken"))
            .param("submissionToken",input.getSubmissionToken()).param("title","등록 시도")
            .param("content","저장되지 않아야 함").param("usableFlag","Y")
            .param("noticeCreationConfigured","true")).andReturn();
        assertEquals(503,denied.getResponse().getStatus());
        assertEquals(0,jdbc.queryForObject("SELECT COUNT(*) FROM tblServiceNotice",Integer.class));
        assertEquals(403,assertThrows(NoticeProblem.class,()->unconfigured.create(2,input)).getStatus());
    }
    @Test void configuredNoticeValidationErrorKeepsCreationReadinessAndSubmissionToken() throws Exception {
        MockHttpSession session = new MockHttpSession(); session.setAttribute("TEST_MEMBER_ID",1L);
        MvcResult form = mvc.perform(get("/admin/notices/new").session(session)).andReturn();
        assertEquals(Boolean.TRUE,form.getModelAndView().getModel().get("noticeCreationConfigured"));
        ServiceNoticeWriteRequest input = (ServiceNoticeWriteRequest)form.getModelAndView().getModel().get("form");
        MvcResult invalid = mvc.perform(post("/admin/notices").session(session)
            .param("_csrf",(String)form.getRequest().getAttribute("csrfToken"))
            .param("submissionToken",input.getSubmissionToken()).param("title","")
            .param("content","원문").param("usableFlag","Y")).andReturn();
        assertEquals(400,invalid.getResponse().getStatus());
        assertEquals("admin/servicenotice/write",invalid.getModelAndView().getViewName());
        assertEquals(Boolean.TRUE,invalid.getModelAndView().getModel().get("noticeCreationConfigured"));
        assertEquals(input.getSubmissionToken(),((ServiceNoticeWriteRequest)invalid.getModelAndView().getModel().get("form")).getSubmissionToken());
        assertEquals(0,jdbc.queryForObject("SELECT COUNT(*) FROM tblServiceNotice",Integer.class));
    }
    @Test void noticeTitlesRespectActualOracleByteLimitBeforeAnyWrite() {
        ServiceNoticeWriteRequest form = new ServiceNoticeWriteRequest();
        form.setTitle("가".repeat(67)); form.setContent("원문");
        assertThrows(IllegalArgumentException.class, () -> notices.create(1,form));
        assertEquals(0,jdbc.queryForObject("SELECT COUNT(*) FROM tblServiceNotice",Integer.class));
        form.setTitle("가".repeat(66)+"ab");
        long id = notices.create(1,form);
        ServiceNoticeDto before = notices.detail(1,id);
        form.setRevision(NoticeRevision.of(before)); form.setTitle("🍚".repeat(51));
        assertThrows(IllegalArgumentException.class, () -> notices.update(1,id,form));
        assertEquals(before.getTitle(),notices.detail(1,id).getTitle());
        assertNull(notices.detail(1,id).getUpdatedAt());
    }
    @Test void moderationReasonsRespectActualOracleByteLimitBeforeAnyWrite() {
        String revision = posts.detail(1,1,false).getRevision();
        assertThrows(IllegalArgumentException.class, () -> posts.visibility(1,1,false,"Y","가".repeat(167),revision));
        assertEquals("N",posts.detail(1,1,false).getHiddenFlag());
        assertNull(posts.detail(1,1,false).getUpdatedAt());
        String boundary = "가".repeat(166)+"ab";
        posts.visibility(1,1,false,"Y",boundary,revision);
        assertEquals(boundary,posts.detail(1,1,false).getHiddenReason());
    }
    @Test void allAdminReadRoutesRejectMissingOrOrdinarySession() throws Exception {
        MockHttpSession member = new MockHttpSession(); member.setAttribute("TEST_MEMBER_ID",2L);
        for(String path:List.of("/admin/dashboard","/admin/notices","/admin/notices/new","/admin/notices/1",
                "/admin/notices/1/edit","/admin/community","/admin/community?kind=comments","/admin/community/posts/1",
                "/admin/community/comments/1","/admin/suggestions","/admin/suggestions/1","/admin/reviews",
                "/admin/reviews/1","/admin/reviews/requests","/admin/reviews/requests/1")) {
            assertEquals(401,mvc.perform(get(path)).andReturn().getResponse().getStatus(),path);
            MvcResult denied=mvc.perform(get(path).session(member)).andReturn();
            assertEquals(403,denied.getResponse().getStatus(),path);
            assertEquals("admin/error",denied.getModelAndView().getViewName());
            for(String key:List.of("row","review","inquiry","replies","notices","stats","actionRequest"))
                assertFalse(denied.getModelAndView().getModel().containsKey(key),path+" "+key);
        }
    }
    @Test void moderationPreservesOriginalAndRejectsDuplicateAndInactiveChanges() {
        String revision = posts.detail(1,1,false).getRevision();
        posts.visibility(1,1,false,"Y","운영 사유",revision);
        assertEquals("원문 <script>alert(1)</script>", posts.detail(1,1,false).getContent());
        assertEquals("운영 사유",posts.detail(1,1,false).getHiddenReason());
        assertEquals(409,assertThrows(NoticeProblem.class,()->posts.visibility(1,1,false,"Y","중복",revision)).getStatus());
        posts.visibility(1,1,false,"N","",posts.detail(1,1,false).getRevision());
        assertEquals("VISIBLE",posts.detail(1,1,false).getState());
        posts.visibility(1,1,true,"Y","",posts.detail(1,1,true).getRevision());
        assertEquals("댓글 원문",posts.detail(1,1,true).getContent());
        jdbc.update("UPDATE tblPost SET usable_flag='N' WHERE post_id=1");
        assertEquals(409,assertThrows(NoticeProblem.class,()->posts.visibility(1,1,false,"Y","사유",posts.detail(1,1,false).getRevision())).getStatus());
    }
    @Test void exceptionAfterSqlUpdateRollsBackProductionServiceTransaction() {
        String revision = posts.detail(1,1,false).getRevision();
        // Inject failure inside the existing transaction advisor, after real mapper SQL.
        ((org.springframework.aop.framework.Advised)posts).addAdvice((org.aopalliance.intercept.MethodInterceptor) invocation -> {
            Object result = invocation.proceed();
            if (invocation.getMethod().getName().equals("visibility"))
                throw new org.springframework.dao.DataIntegrityViolationException("test-only failure after update");
            return result;
        });
        assertThrows(org.springframework.dao.DataIntegrityViolationException.class,
            () -> posts.visibility(1,1,false,"Y","롤백 확인",revision));
        assertEquals("N",jdbc.queryForObject("SELECT hidden_flag FROM tblPost WHERE post_id=1",String.class));
        assertNull(jdbc.queryForObject("SELECT updated_by FROM tblPost WHERE post_id=1",Long.class));
        assertEquals("원문 <script>alert(1)</script>",posts.detail(1,1,false).getContent());
    }
    @Test void currentBlockedWithdrawnAndMultipleRoleRowsAreRejected() {
        jdbc.update("UPDATE tblMember SET blocked_flag='Y' WHERE member_id=1");
        assertEquals(403,assertThrows(NoticeProblem.class,()->posts.list(1,new AdminPageQuery(),false)).getStatus());
        jdbc.update("UPDATE tblMember SET blocked_flag='N',withdrawn_flag='Y' WHERE member_id=1");
        assertEquals(403,assertThrows(NoticeProblem.class,()->inquiries.detail(1,1)).getStatus());
        jdbc.update("UPDATE tblMember SET withdrawn_flag='N' WHERE member_id=1");
        jdbc.update("INSERT INTO tblAuth(auth_id,member_id,role_id) VALUES (3,1,9002)");
        assertEquals(403,assertThrows(NoticeProblem.class,()->reviews.detail(1,1)).getStatus());
    }
    @Test void paginationFiltersAndBoundSearchDoNotInjectSql() {
        for(int id=2;id<=13;id++) jdbc.update("INSERT INTO tblPost(post_id,post_type,title,content) VALUES (?,'TEST','테스트','내용')",id);
        AdminPageQuery q = new AdminPageQuery(); q.setPage(Integer.MAX_VALUE);
        AdminPage<?> result = posts.list(1,q,false); assertEquals(2,result.getPage()); assertEquals(3,result.getRows().size()); assertEquals(13,result.getTotal());
        q.setQ("' OR 1=1 --"); assertEquals(0,posts.list(1,q,false).getTotal());
        q.setStatus("UNTRUSTED_COLUMN"); assertThrows(IllegalArgumentException.class,()->posts.list(1,q,false));
    }
    @Test void privateSuggestionsAndRepliesAlwaysRequireCurrentAdmin() {
        assertEquals(403,assertThrows(NoticeProblem.class,()->inquiries.detail(2,1)).getStatus());
        assertEquals(403,assertThrows(NoticeProblem.class,()->inquiries.replies(2,1)).getStatus());
        String revision = inquiries.detail(1,1).getRevision(); inquiries.reply(1,1,"공식 답변",revision);
        assertEquals("공식 답변",inquiries.replies(1,1).get(0).getContent());
        assertEquals(409,assertThrows(NoticeProblem.class,()->inquiries.reply(1,1,"다시 답변",revision)).getStatus());
        assertEquals(1,jdbc.queryForObject("SELECT COUNT(*) FROM tblSuggestionReply",Integer.class));
        jdbc.update("UPDATE tblAuth SET role_id=9003 WHERE member_id=1");
        assertEquals(403,assertThrows(NoticeProblem.class,()->inquiries.replies(1,1)).getStatus());
    }
    @Test void missingSuggestionContractsDoNotEnableWrites() throws Exception {
        com.hankki.app.inquiry.mapper.InquiryMapper mapper=context.getBean(com.hankki.app.inquiry.mapper.InquiryMapper.class);
        AdminAuthorization auth=context.getBean(AdminAuthorization.class);
        InquiryService noType=new InquiryService(mapper,auth,null,()->99L,"SINGLE_ACTIVE");
        assertEquals(503,assertThrows(NoticeProblem.class,()->noType.list(1,new AdminPageQuery())).getStatus());
        InquiryService noPolicy=new InquiryService(mapper,auth,"TEST_SUGGESTION",()->99L,null);
        assertFalse(noPolicy.isReplyPolicyConfigured());
        assertEquals(503,assertThrows(NoticeProblem.class,()->noPolicy.reply(1,1,"답변",inquiries.detail(1,1).getRevision())).getStatus());
        InquiryService noIds=new InquiryService(mapper,auth,"TEST_SUGGESTION",new ConfiguredNoticeIdGenerator(null),"SINGLE_ACTIVE");
        assertFalse(noIds.isReplyPolicyConfigured());
        assertEquals("비공개 건의",noIds.detail(1,1).getTitle());
        assertEquals(503,assertThrows(NoticeProblem.class,()->noIds.reply(1,1,"답변",inquiries.detail(1,1).getRevision())).getStatus());
        assertEquals(403,assertThrows(NoticeProblem.class,()->noIds.reply(2,1,"답변","untrusted")).getStatus());
        MockMvc guarded=MockMvcBuilders.standaloneSetup(new AdminInquiryController(noIds))
            .addInterceptors(context.getBean(AdminNoticeInterceptor.class)).setControllerAdvice(new AdminServiceNoticeErrors()).build();
        MockHttpSession session=new MockHttpSession();session.setAttribute("TEST_MEMBER_ID",1L);
        MvcResult detail=guarded.perform(get("/admin/suggestions/1").session(session)).andReturn();
        assertEquals(200,detail.getResponse().getStatus());
        assertEquals(Boolean.FALSE,detail.getModelAndView().getModel().get("replyPolicyConfigured"));
        assertTrue(inquiries.isReplyPolicyConfigured());
        assertEquals(0,jdbc.queryForObject("SELECT COUNT(*) FROM tblSuggestionReply",Integer.class));
    }
    @Test void suggestionPublicAuthorFiltersAndSummaryUseActualRows() {
        AdminPageQuery query=new AdminPageQuery();query.setPublicFlag("N");query.setQ("회원2");
        assertEquals(1,inquiries.list(1,query).getTotal());
        assertEquals(1,inquiries.summary(1).getWaiting());
        inquiries.reply(1,1,"공식 답변",inquiries.detail(1,1).getRevision());
        assertEquals(0,inquiries.summary(1).getWaiting());
        assertEquals(1,inquiries.summary(1).getMonthAnswered());
        assertNotNull(inquiries.summary(1).getAverageHours());
        query.setPublicFlag("Y");assertEquals(0,inquiries.list(1,query).getTotal());
    }
    @Test void postDetailCommentsDoNotIncludeAnotherPostsReplies() {
        jdbc.update("INSERT INTO tblPost(post_id,post_type,title,content) VALUES (2,'TEST','다른 게시글','원문')");
        jdbc.update("INSERT INTO tblComment(comment_id,post_id,parent_comment_id,content) VALUES (2,1,1,'대댓글')");
        jdbc.update("INSERT INTO tblComment(comment_id,post_id,content) VALUES (3,2,'다른 게시글 댓글')");
        assertEquals(2,posts.comments(1,1).getTotal());
        assertTrue(posts.comments(1,1).getRows().stream().allMatch(c->c.getPostId()==1));
    }
    @Test void concurrentModerationAndReplySubmissionOnlyCommitOnce() throws Exception {
        String postRevision=posts.detail(1,1,false).getRevision(), inquiryRevision=inquiries.detail(1,1).getRevision();
        assertEquals(List.of(200,409),race(()->posts.visibility(1,1,false,"Y","동시 요청",postRevision)));
        assertEquals(List.of(200,409),race(()->inquiries.reply(1,1,"동시 답변",inquiryRevision)));
        assertEquals(1,jdbc.queryForObject("SELECT COUNT(*) FROM tblSuggestionReply",Integer.class));
    }
    private static List<Integer> race(Runnable action) throws Exception {
        ExecutorService pool=Executors.newFixedThreadPool(2); CountDownLatch latch=new CountDownLatch(1);
        Callable<Integer> call=()->{ latch.await(); try { action.run(); return 200; } catch(NoticeProblem e) { return e.getStatus(); } };
        try { Future<Integer> a=pool.submit(call),b=pool.submit(call); latch.countDown(); List<Integer> result=new ArrayList<>(List.of(a.get(10,TimeUnit.SECONDS),b.get(10,TimeUnit.SECONDS))); Collections.sort(result); return result; }
        finally { pool.shutdownNow(); }
    }
    @Test void reviewReadsRequestsAndDashboardCountsUseRealRows() {
        assertEquals("테스트 식당",reviews.detail(1,1).getFacilityName());
        assertEquals(1,reviews.requests(1,new AdminPageQuery()).getTotal());
        jdbc.update("UPDATE tblReview SET hidden_flag='Y' WHERE review_id=1");
        AdminPageQuery q=new AdminPageQuery();q.setStatus("VISIBLE");assertEquals(0,reviews.list(1,q).getTotal());
        assertEquals(0,context.getBean(AdminDashboardService.class).summary(1).getReviews());
        assertEquals(1,context.getBean(AdminDashboardService.class).summary(1).getPendingRequests());
        assertEquals(404,assertThrows(NoticeProblem.class,()->reviews.detail(1,999)).getStatus());
    }
    @Test void dashboardFillsSevenDaysAndCountsPendingApplications() {
        jdbc.update("INSERT INTO tblBusinessApplication(application_id,facility_id,member_id,place_type) VALUES (1,1,2,'TEST')");
        AdminDashboardService dashboard=context.getBean(AdminDashboardService.class);
        assertEquals(1,dashboard.summary(1).getPendingApplications());
        assertEquals(1,dashboard.summary(1).getWaitingSuggestions());
        assertEquals(7,dashboard.recentSignups(1).size());
        assertEquals(2,dashboard.recentSignups(1).get(6).getTotal());
        assertEquals(100,dashboard.recentSignups(1).get(6).getHeight());
    }
    @Test void mvcRejectsUnauthenticatedUnauthorizedCsrfAndMassAssignment() throws Exception {
        assertEquals(401,mvc.perform(get("/admin/suggestions/1")).andReturn().getResponse().getStatus());
        MockHttpSession member = new MockHttpSession();member.setAttribute("TEST_MEMBER_ID",2L);
        assertEquals(403,mvc.perform(get("/admin/suggestions/1").session(member)).andReturn().getResponse().getStatus());
        MockHttpSession admin = new MockHttpSession();admin.setAttribute("TEST_MEMBER_ID",1L);
        MvcResult detail=mvc.perform(get("/admin/community/posts/1").session(admin)).andReturn();
        String csrf=(String)detail.getRequest().getAttribute("csrfToken");assertNotNull(csrf);
        assertEquals(403,mvc.perform(post("/admin/community/posts/1/visibility").session(admin).param("hidden","Y").param("revision",posts.detail(1,1,false).getRevision())).andReturn().getResponse().getStatus());
        assertEquals(302,mvc.perform(post("/admin/community/posts/1/visibility").session(admin).param("_csrf",csrf).param("hidden","Y").param("reason","검증").param("actor","2").param("revision",posts.detail(1,1,false).getRevision())).andReturn().getResponse().getStatus());
        assertEquals(1,jdbc.queryForObject("SELECT updated_by FROM tblPost WHERE post_id=1",Long.class));
        assertEquals(400,mvc.perform(get("/admin/community").session(admin).param("kind","tblMember")).andReturn().getResponse().getStatus());
        assertEquals(405,mvc.perform(post("/admin/reviews/1").session(admin)).andReturn().getResponse().getStatus());
    }
}
