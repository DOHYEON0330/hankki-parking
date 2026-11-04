package com.hankki.app.admin;

import com.hankki.app.admin.security.AdminAuthorization;
import com.hankki.app.review.mapper.ReviewMapper;
import com.hankki.app.review.model.*;
import com.hankki.app.review.service.*;
import com.hankki.app.servicenotice.service.NoticeProblem;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.springframework.aop.framework.Advised;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MvcResult;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.junit.jupiter.api.Assertions.*;

/** Test-only agreements/codes; these do not enable production authentication or Oracle writes. */
class AdminReviewModerationIntegrationTest {
    AdminDatabaseIntegrationTest fixture;
    ReviewService reviews;
    ReviewMapper mapper;
    @BeforeEach void setup() {
        fixture=new AdminDatabaseIntegrationTest();fixture.setup(agreements());
        reviews=fixture.reviews;mapper=fixture.context.getBean(ReviewMapper.class);
    }
    @AfterEach void close() {fixture.close();}
    static Map<String,Object> agreements() {
        return Map.of("ADMIN_REVIEW_PUBLIC_READ_MODE","VISIBLE_ONLY_DYNAMIC",
            "ADMIN_REVIEW_REQUEST_APPROVED_STATUS","TEST_APPROVED","ADMIN_REVIEW_REQUEST_REJECTED_STATUS","TEST_REJECTED",
            "ADMIN_REVIEW_REQUEST_TYPES","TEST_TYPE,TEST_DELETE");
    }
    @Test void hideRestorePreservesOriginalAndRecomputesVisibleRatingWithoutZeroFabrication() {
        secondReview();ReviewDto original=review();
        assertEquals(0,new BigDecimal("3").compareTo(reviews.rating(1,1).getAverageScore()));
        reviews.visibility(1,1,"Y","  정책 위반 검토  ",original.getRevision());
        assertNull(mapper.findVisible(1));assertEquals(1,reviews.rating(1,1).getReviewCount());
        assertEquals(0,BigDecimal.ONE.compareTo(reviews.rating(1,1).getAverageScore()));
        ReviewDto hidden=review();assertEquals(original.getContent(),hidden.getContent());assertEquals(original.getScore(),hidden.getScore());
        assertEquals("정책 위반 검토",hidden.getHiddenReason());assertNotNull(hidden.getHiddenAt());assertEquals(1L,hidden.getUpdatedBy());
        reviews.visibility(1,1,"N","",hidden.getRevision());
        assertNotNull(mapper.findVisible(1));assertNull(review().getHiddenReason());assertNull(review().getHiddenAt());
        assertEquals(0,new BigDecimal("3").compareTo(reviews.rating(1,1).getAverageScore()));
        reviews.visibility(1,1,"Y","다시 숨김",review().getRevision());
        reviews.visibility(1,2,"Y","다른 리뷰 숨김",reviews.detail(1,2).getRevision());
        assertEquals(0,reviews.rating(1,1).getReviewCount());assertNull(reviews.rating(1,1).getAverageScore());
        assertEquals(0,fixture.jdbc.queryForObject("SELECT COUNT(*) FROM tblPointTransaction",Integer.class));
    }
    @Test void approvalHidesReviewAndRecordsServerActorWithResultInOneTransaction() {
        ReviewDto original=review();process("APPROVE","승인 사유");
        assertEquals("Y",review().getHiddenFlag());assertEquals(original.getContent(),review().getContent());assertEquals(5,review().getScore());
        ReviewActionRequestDto request=request();assertEquals("TEST_APPROVED",request.getProcessStatus());
        assertEquals("승인 사유",request.getResultNote());assertEquals(1L,request.getUpdatedBy());assertNotNull(request.getProcessedAt());
        assertNull(mapper.findVisible(1));assertNull(reviews.rating(1,1).getAverageScore());
        assertEquals(0,fixture.jdbc.queryForObject("SELECT COUNT(*) FROM tblPointTransaction",Integer.class));
    }
    @Test void rejectionChangesOnlyRequestAndPreservesReviewRevisionAndPublicRating() {
        String revision=review().getRevision();process("REJECT","반려 사유");
        assertEquals(revision,review().getRevision());assertNotNull(mapper.findVisible(1));
        assertEquals("TEST_REJECTED",request().getProcessStatus());assertEquals(1L,request().getUpdatedBy());
        assertEquals(0,new BigDecimal("5").compareTo(reviews.rating(1,1).getAverageScore()));
    }
    @Test void defaultsAndIncompleteContractsFailClosedAfterAuthorization() {
        ReviewService blocked=unconfigured(new MockEnvironment());
        assertEquals(503,problem(()->blocked.visibility(1,1,"Y","사유",review().getRevision())));
        assertEquals(503,problem(()->blocked.process(1,1,"APPROVE","사유",request().getRevision(),review().getRevision())));
        assertEquals(403,problem(()->blocked.visibility(2,1,"Y","사유","x")));
        ReviewService visibilityOnly=unconfigured(new MockEnvironment().withProperty("ADMIN_REVIEW_PUBLIC_READ_MODE","VISIBLE_ONLY_DYNAMIC"));
        assertTrue(visibilityOnly.isVisibilityConfigured());assertFalse(visibilityOnly.isRequestConfigured());
        assertEquals(503,problem(()->visibilityOnly.process(1,1,"REJECT","사유",request().getRevision(),review().getRevision())));
        assertUntouched();
    }
    @Test void unconfirmedOrAmbiguousCodesAndModesCannotEnableRequestWrites() {
        for(String key:agreements().keySet()) {
            MockEnvironment env=environment();env.setProperty(key,"");assertFalse(new ReviewModerationContract(env).isRequestConfigured());
        }
        for(String bad:List.of("PENDING","TEST_REJECTED"," ","가".repeat(7))) {
            MockEnvironment env=environment();env.setProperty("ADMIN_REVIEW_REQUEST_APPROVED_STATUS",bad);
            assertFalse(new ReviewModerationContract(env).isRequestConfigured());
        }
        for(String bad:List.of("TEST_TYPE,","TEST_TYPE,TEST_TYPE","TEST_TYPE, OTHER")) {
            MockEnvironment env=environment();env.setProperty("ADMIN_REVIEW_REQUEST_TYPES",bad);
            assertFalse(new ReviewModerationContract(env).isRequestConfigured());
        }
        MockEnvironment env=environment();env.setProperty("ADMIN_REVIEW_PUBLIC_READ_MODE","ALLOW_ALL");
        assertFalse(new ReviewModerationContract(env).isVisibilityConfigured());
    }
    @Test void invalidReasonStateAndStaleReviewRejectBeforeMutation() {
        for(String note:List.of(" ","가".repeat(167),"bad\0note","\uD800"))
            assertThrows(IllegalArgumentException.class,()->reviews.visibility(1,1,"Y",note,review().getRevision()));
        assertThrows(IllegalArgumentException.class,()->reviews.visibility(1,1,"BAD","사유",review().getRevision()));
        assertEquals(409,problem(()->reviews.visibility(1,1,"Y","사유","stale")));
        assertEquals(409,problem(()->reviews.visibility(1,1,"N","",review().getRevision())));
        assertEquals(404,problem(()->reviews.visibility(1,999,"Y","사유","x")));
        fixture.jdbc.update("UPDATE tblReview SET usable_flag='N' WHERE review_id=1");
        assertEquals(409,problem(()->reviews.visibility(1,1,"Y","사유",review().getRevision())));
        assertEquals("N",review().getHiddenFlag());assertEquals("PENDING",request().getProcessStatus());
    }
    @Test void resultNoteUsesActualOracleByteLimitsForBothDecisions() {
        assertThrows(IllegalArgumentException.class,()->process("APPROVE","가".repeat(167)));
        assertThrows(IllegalArgumentException.class,()->process("REJECT","가".repeat(334)));
        assertThrows(IllegalArgumentException.class,()->process("BAD","사유"));assertUntouched();
        process("REJECT","가".repeat(333)+"a");assertEquals("TEST_REJECTED",request().getProcessStatus());
    }
    @Test void staleRequestOrTargetNeverPartiallyProcesses() {
        assertEquals(409,problem(()->reviews.process(1,1,"APPROVE","사유","stale",review().getRevision())));
        assertEquals(409,problem(()->reviews.process(1,1,"APPROVE","사유",request().getRevision(),"stale")));
        assertEquals(404,problem(()->reviews.process(1,999,"APPROVE","사유","x","x")));assertUntouched();
    }
    @Test void duplicateProcessedRequestCannotHideAReviewRestoredLater() {
        process("APPROVE","사유");reviews.visibility(1,1,"N","",review().getRevision());
        assertEquals(409,problem(()->process("APPROVE","사유")));
        assertEquals("N",review().getHiddenFlag());assertEquals("TEST_APPROVED",request().getProcessStatus());
    }
    @Test void unknownTypeCrossFacilityInactiveOrMissingLinksAreRejected() {
        fixture.jdbc.update("UPDATE tblReviewActionRequest SET request_type='UNKNOWN' WHERE review_request_id=1");
        assertEquals(409,problem(()->process("APPROVE","사유")));
        fixture.jdbc.update("UPDATE tblReviewActionRequest SET request_type='TEST_TYPE' WHERE review_request_id=1");
        fixture.jdbc.update("INSERT INTO tblFacility(facility_id,facility_type,facility_name) VALUES (2,'TEST_RESTAURANT','다른 식당')");
        fixture.jdbc.update("UPDATE tblBusinessManager SET facility_id=2 WHERE business_manager_id=1");
        assertEquals(409,problem(()->process("APPROVE","사유")));
        assertEquals(409,problem(()->process("REJECT","사유")));
        fixture.jdbc.update("UPDATE tblBusinessManager SET facility_id=1,usable_flag='N' WHERE business_manager_id=1");
        assertEquals(409,problem(()->process("APPROVE","사유")));
        fixture.jdbc.update("UPDATE tblBusinessManager SET usable_flag='Y' WHERE business_manager_id=1");
        fixture.jdbc.update("UPDATE tblReviewActionRequest SET review_id=NULL WHERE review_request_id=1");
        assertEquals(409,problem(()->process("APPROVE","사유")));assertUntouched();
    }
    @Test void ordinaryBlockedWithdrawnAndRevokedAdminsCannotWrite() {
        assertEquals(403,problem(()->reviews.visibility(2,1,"Y","사유",review().getRevision())));
        assertEquals(403,problem(()->reviews.process(2,1,"REJECT","사유",request().getRevision(),review().getRevision())));
        for(String flag:List.of("blocked_flag","withdrawn_flag")) {
            fixture.jdbc.update("UPDATE tblMember SET "+flag+"='Y' WHERE member_id=1");
            assertEquals(403,problem(()->reviews.visibility(1,1,"Y","사유","x")));
            assertEquals(403,problem(()->reviews.process(1,1,"APPROVE","사유","x","x")));
            fixture.jdbc.update("UPDATE tblMember SET "+flag+"='N' WHERE member_id=1");
        }
        fixture.jdbc.update("UPDATE tblAuth SET role_id=9002 WHERE member_id=1");
        assertEquals(403,problem(()->reviews.visibility(1,1,"Y","사유","x")));
        assertEquals("N",mapper.find(1).getHiddenFlag());
    }
    @Test void concurrentSameRequestHasExactlyOneOutcome() throws Exception {
        String rr=request().getRevision(),vr=review().getRevision();
        List<Integer> result=race(()->reviews.process(1,1,"APPROVE","승인",rr,vr),()->reviews.process(1,1,"REJECT","반려",rr,vr));
        assertEquals(List.of(0,409),result);
        assertEquals("TEST_APPROVED".equals(request().getProcessStatus())?"Y":"N",review().getHiddenFlag());
        assertNotNull(request().getProcessedAt());
    }
    @Test void differentRequestsOnSameReviewDoNotOverwriteEachOther() throws Exception {
        fixture.jdbc.update("INSERT INTO tblReviewActionRequest(review_request_id,review_id,business_manager_id,request_type,reason) VALUES (2,1,1,'TEST_DELETE','추가 테스트 요청')");
        String r1=request().getRevision(),r2=reviews.request(1,2).getRevision(),vr=review().getRevision();
        assertEquals(List.of(0,409),race(()->reviews.process(1,1,"APPROVE","승인1",r1,vr),()->reviews.process(1,2,"APPROVE","승인2",r2,vr)));
        assertEquals(1,fixture.jdbc.queryForObject("SELECT COUNT(*) FROM tblReviewActionRequest WHERE process_status='TEST_APPROVED'",Integer.class));
        assertEquals("Y",review().getHiddenFlag());
    }
    @Test void directVisibilityAndRequestApprovalShareReviewConcurrencyGuard() throws Exception {
        String rr=request().getRevision(),vr=review().getRevision();
        assertEquals(List.of(0,409),race(()->reviews.visibility(1,1,"Y","직접 숨김",vr),()->reviews.process(1,1,"APPROVE","승인",rr,vr)));
        assertEquals("Y",review().getHiddenFlag());
    }
    @Test void errorAfterRealRequestAndReviewUpdatesRollsBackBoth() {
        ((Advised)reviews).addAdvice((org.aopalliance.intercept.MethodInterceptor) call->{Object value=call.proceed();if(call.getMethod().getName().equals("process"))throw new DataIntegrityViolationException("test-only after SQL");return value;});
        assertThrows(DataIntegrityViolationException.class,()->process("APPROVE","롤백"));assertUntouched();
        assertNull(review().getHiddenAt());assertNull(request().getProcessedAt());assertNull(request().getUpdatedBy());
        assertEquals(1,reviews.rating(1,1).getReviewCount());
    }
    @Test void mvcRequiresSessionCsrfAndUsesOnlyServerActorAndExplicitFields() throws Exception {
        assertEquals(401,fixture.mvc.perform(post("/admin/reviews/1/visibility").param("hidden","Y").param("revision","x")).andReturn().getResponse().getStatus());
        MockHttpSession session=admin();MvcResult detail=fixture.mvc.perform(get("/admin/reviews/1").session(session)).andReturn();
        assertEquals(Boolean.TRUE,detail.getModelAndView().getModel().get("reviewVisibilityConfigured"));
        assertEquals(403,fixture.mvc.perform(post("/admin/reviews/1/visibility").session(session).param("hidden","Y").param("reason","사유").param("revision",review().getRevision())).andReturn().getResponse().getStatus());
        MvcResult requestPage=fixture.mvc.perform(get("/admin/reviews/requests/1").session(session)).andReturn();
        assertEquals(403,fixture.mvc.perform(post("/admin/reviews/requests/1/decision").session(session).param("decision","REJECT").param("note","사유").param("revision",request().getRevision()).param("reviewRevision",review().getRevision())).andReturn().getResponse().getStatus());
        assertEquals(302,fixture.mvc.perform(post("/admin/reviews/requests/1/decision").session(session)
            .param("_csrf",csrf(requestPage)).param("decision","APPROVE").param("note","MVC 승인")
            .param("revision",request().getRevision()).param("reviewRevision",review().getRevision())
            .param("actor","2").param("updatedBy","2").param("content","바꾸기 시도").param("score","1").param("processStatus","UNTRUSTED")).andReturn().getResponse().getStatus());
        assertEquals(1L,request().getUpdatedBy());assertEquals(1L,review().getUpdatedBy());assertEquals(5,review().getScore());
        assertTrue(review().getContent().contains("<script>"));assertEquals("TEST_APPROVED",request().getProcessStatus());
    }
    private ReviewService unconfigured(MockEnvironment env) {return new ReviewService(mapper,fixture.context.getBean(AdminAuthorization.class),env);}
    private MockEnvironment environment() {MockEnvironment e=new MockEnvironment();agreements().forEach((k,v)->e.setProperty(k,v.toString()));return e;}
    private ReviewDto review() {return reviews.detail(1,1);}
    private ReviewActionRequestDto request() {return reviews.request(1,1);}
    private void process(String decision,String note) {reviews.process(1,1,decision,note,request().getRevision(),review().getRevision());}
    private int problem(Runnable action) {return assertThrows(NoticeProblem.class,action::run).getStatus();}
    private void assertUntouched() {assertEquals("N",mapper.find(1).getHiddenFlag());assertEquals("PENDING",mapper.findRequest(1).getProcessStatus());}
    private MockHttpSession admin() {MockHttpSession s=new MockHttpSession();s.setAttribute("TEST_MEMBER_ID",1L);return s;}
    private String csrf(MvcResult r) {return (String)r.getRequest().getAttribute("csrfToken");}
    private void secondReview() {fixture.jdbc.update("INSERT INTO tblReview(review_id,facility_id,member_id,score,content) VALUES (2,1,2,1,'다른 리뷰')");}
    private List<Integer> race(Runnable first,Runnable second)throws Exception {
        ExecutorService pool=Executors.newFixedThreadPool(2);CountDownLatch start=new CountDownLatch(1);
        try {
            List<Future<Integer>> futures=new ArrayList<>();for(Runnable action:List.of(first,second))futures.add(pool.submit(()->{start.await();try{action.run();return 0;}catch(NoticeProblem e){return e.getStatus();}}));
            start.countDown();List<Integer> results=new ArrayList<>();for(Future<Integer> future:futures)results.add(future.get(15,TimeUnit.SECONDS));Collections.sort(results);return results;
        } finally {pool.shutdownNow();}
    }
}
