package com.hankki.app.admin;

import com.hankki.app.admin.controller.*;
import com.hankki.app.admin.security.*;
import com.hankki.app.point.mapper.PointMapper;
import com.hankki.app.point.model.*;
import com.hankki.app.point.service.*;
import com.hankki.app.servicenotice.service.*;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.springframework.aop.framework.Advised;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.*;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.junit.jupiter.api.Assertions.*;

/** Real production Mapper/services/transactions, isolated H2 Oracle mode; not Oracle write E2E. */
class AdminPointIntegrationTest {
    AdminDatabaseIntegrationTest fixture;
    PointService points;
    PointMapper mapper;
    @BeforeEach void setup() {
        fixture=new AdminDatabaseIntegrationTest();fixture.setup();PointFixtureData.seed(fixture.jdbc);
        points=fixture.context.getBean(PointService.class);mapper=fixture.context.getBean(PointMapper.class);
    }
    @AfterEach void close() {fixture.close();}
    @Test void policyUpdatesPreserveKindPeriodExistingLedgerAndRecordServerActor() {
        PointPolicy before=points.policies(1).get(0);PointPolicyForm form=PointPolicyForm.from(before);
        form.setPointAmount("9999999999999999999");form.setLimitAmount("0");form.setUsableFlag("N");
        points.updatePolicy(1,1,form);PointPolicy after=points.policies(1).get(0);
        assertEquals(new BigDecimal("9999999999999999999"),after.getPointAmount());
        assertEquals("TEST_DAY",after.getLimitPeriod());assertEquals(before.getRewardTypeId(),after.getRewardTypeId());
        assertEquals(1L,after.getUpdatedBy());assertEquals(2L,after.getCreatedBy());assertEquals("N",after.getUsableFlag());
        assertTrue(after.getStartAt().after(before.getStartAt()));assertEquals(2,count());assertBalance("150");
        assertEquals(409,assertThrows(NoticeProblem.class,()->points.updatePolicy(1,1,form)).getStatus());
    }
    @Test void invalidPolicyValuesNeverReachWritesAndMvcRetainsInput() throws Exception {
        for(String invalid:List.of("-1","1.0","1e2","10000000000000000000"," 10","01","<script>")) {
            PointPolicyForm form=PointPolicyForm.from(points.policies(1).get(0));form.setPointAmount(invalid);
            assertThrows(IllegalArgumentException.class,()->points.updatePolicy(1,1,form));
        }
        MockHttpSession session=admin();MvcResult get=fixture.mvc.perform(get("/admin/points/settings").session(session)).andReturn();
        MvcResult invalid=fixture.mvc.perform(post("/admin/points/settings/1").session(session).param("_csrf",csrf(get))
            .param("pointAmount","-1").param("limitAmount","300").param("usableFlag","Y").param("revision",points.policies(1).get(0).getRevision())).andReturn();
        assertEquals(400,invalid.getResponse().getStatus());assertEquals("admin/point/settings",invalid.getModelAndView().getViewName());
        assertEquals("-1",((PointPolicyForm)invalid.getModelAndView().getModel().get("policyForm")).getPointAmount());
        assertNull(points.policies(1).get(0).getUpdatedBy());
    }
    @Test void policyPostRejectsCsrfAndIgnoresMassAssignedPeriodActorAndKind() throws Exception {
        MockHttpSession session=admin();MvcResult get=fixture.mvc.perform(get("/admin/points/settings").session(session)).andReturn();
        assertEquals(403,fixture.mvc.perform(post("/admin/points/settings/1").session(session)).andReturn().getResponse().getStatus());
        MvcResult saved=fixture.mvc.perform(post("/admin/points/settings/1").session(session).param("_csrf",csrf(get))
            .param("pointAmount","75").param("limitAmount","500").param("usableFlag","Y").param("revision",points.policies(1).get(0).getRevision())
            .param("updatedBy","2").param("limitPeriod","UNTRUSTED").param("rewardTypeId","2")).andReturn();
        assertEquals(302,saved.getResponse().getStatus());assertEquals(1L,points.policies(1).get(0).getUpdatedBy());
        assertEquals("TEST_DAY",points.policies(1).get(0).getLimitPeriod());assertEquals(1L,points.policies(1).get(0).getRewardTypeId());
    }
    @Test void emptyPoliciesDoNotFabricateDefaultsOrCreateNewRows() {
        fixture.jdbc.update("DELETE FROM tblPointTransaction");fixture.jdbc.update("DELETE FROM tblPointPolicy");
        assertTrue(points.policies(1).isEmpty());PointPolicyForm form=new PointPolicyForm();form.setPointAmount("10");form.setLimitAmount("20");form.setUsableFlag("Y");
        assertEquals(404,assertThrows(NoticeProblem.class,()->points.updatePolicy(1,1,form)).getStatus());
        assertEquals(0,fixture.jdbc.queryForObject("SELECT COUNT(*) FROM tblPointPolicy",Integer.class));
    }
    @Test void memberSearchBalanceFiltersPaginationAnd19DigitAmountsStayExact() {
        for(int id=3;id<=13;id++) fixture.jdbc.update("INSERT INTO tblMember(member_id,login_id,password_hash,nickname,member_name,email,point_balance) VALUES (?,?,?,?,?,?,?)",id,"point"+id,"unused-test","포인트회원"+id,"테스트","p"+id+"@example.invalid",new BigDecimal(id==3 ? "9999999999999999999" : "0"));
        PointQuery query=new PointQuery();query.setPage(Integer.MAX_VALUE);assertEquals(2,points.members(1,query).getPage());
        query.setBalance("POSITIVE");assertEquals(2,points.members(1,query).getTotal());
        assertEquals(new BigDecimal("9999999999999999999"),points.member(1,3).getPointBalance());
        fixture.jdbc.update("UPDATE tblMember SET point_balance=-1,withdrawn_flag='Y' WHERE member_id=3");
        query.setBalance("NEGATIVE");assertEquals(1,points.members(1,query).getTotal());assertEquals("탈퇴 회원",points.member(1,3).getDisplayName());
        query.setQ("' OR 1=1 --");assertEquals(0,points.members(1,query).getTotal());
        assertEquals(404,assertThrows(NoticeProblem.class,()->points.member(1,999)).getStatus());
    }
    @Test void ledgerFiltersInclusiveDatesAndMemberPathScopeUseBoundValues() throws Exception {
        PointQuery query=new PointQuery();query.setFrom("2026-11-02");query.setTo("2026-11-02");query.setStatus("CREDIT");
        assertEquals(2,points.transactions(1,query).getTotal());query.setSourceType("TEST_REVIEW");assertEquals(1,points.transactions(1,query).getTotal());
        query.setQ("' OR 1=1 --");assertEquals(0,points.transactions(1,query).getTotal());
        MvcResult result=fixture.mvc.perform(get("/admin/points/members/2").session(admin()).param("memberId","1")).andReturn();
        assertEquals(200,result.getResponse().getStatus());
        @SuppressWarnings("unchecked") List<PointTransaction> rows=(List<PointTransaction>)result.getModelAndView().getModel().get("rows");
        assertEquals(2,rows.size());assertTrue(rows.stream().allMatch(r->r.getMemberId()==2));
        for(String[] range:List.of(new String[]{"2026-02-30",""},new String[]{"2026-11-03","2026-11-02"},new String[]{"","9999-12-31"})) {
            PointQuery bad=new PointQuery();bad.setFrom(range[0]);bad.setTo(range[1]);assertThrows(IllegalArgumentException.class,()->points.transactions(1,bad));
        }
    }
    @Test void pointRoutesRejectMissingOrdinaryRevokedAndBlockedActors() throws Exception {
        MockHttpSession ordinary=new MockHttpSession();ordinary.setAttribute("TEST_MEMBER_ID",2L);
        for(String route:List.of("/admin/points","/admin/points?tab=members","/admin/points/settings","/admin/points/members/2")) {
            assertEquals(401,fixture.mvc.perform(get(route)).andReturn().getResponse().getStatus());
            assertEquals(403,fixture.mvc.perform(get(route).session(ordinary)).andReturn().getResponse().getStatus());
        }
        fixture.jdbc.update("UPDATE tblAuth SET role_id=9002 WHERE member_id=1");
        assertEquals(403,assertThrows(NoticeProblem.class,()->points.cancel(1,100,"취소","x")).getStatus());
        fixture.jdbc.update("UPDATE tblAuth SET role_id=9001 WHERE member_id=1");fixture.jdbc.update("UPDATE tblMember SET blocked_flag='Y' WHERE member_id=1");
        assertEquals(403,assertThrows(NoticeProblem.class,()->points.policies(1)).getStatus());assertBalance("150");
    }
    @Test void unknownWriteContractsAndManualAdjustmentsAreFailClosed() throws Exception {
        PointService closed=new PointService(mapper,fixture.context.getBean(AdminAuthorization.class),new PointCancellationContract(null,null,null,null),new ConfiguredNoticeIdGenerator(null));
        assertFalse(closed.isCancellationConfigured());assertEquals(503,assertThrows(NoticeProblem.class,()->closed.cancel(1,100,"취소",original(100).getRevision())).getStatus());
        assertEquals(403,assertThrows(NoticeProblem.class,()->closed.rejectManualAdjustment(2)).getStatus());
        assertEquals(503,assertThrows(NoticeProblem.class,()->closed.rejectManualAdjustment(1)).getStatus());
        MockHttpSession session=admin();MockMvc mvc=MockMvcBuilders.standaloneSetup(new AdminPointController(closed))
            .addInterceptors(fixture.context.getBean(AdminNoticeInterceptor.class)).setControllerAdvice(new AdminServiceNoticeErrors()).build();
        MvcResult get=mvc.perform(get("/admin/points").session(session)).andReturn();assertEquals(Boolean.FALSE,get.getModelAndView().getModel().get("cancellationConfigured"));
        assertEquals(503,mvc.perform(post("/admin/points/transactions/100/cancel").session(session).param("_csrf",csrf(get)).param("reason","취소").param("revision",original(100).getRevision()).param("cancellationConfigured","true")).andReturn().getResponse().getStatus());
        assertEquals(503,mvc.perform(post("/admin/points/adjustments").session(session).param("_csrf",csrf(get))).andReturn().getResponse().getStatus());
        assertEquals(2,count());assertBalance("150");
    }
    @Test void cancellationAppendsOneAuditedRowAndReplayDoesNotSubtractAgain() {
        PointTransaction before=original(100);long id=points.cancel(1,100,"  잘못된 지급  ",before.getRevision());
        assertBalance("50");assertEquals(3,count());PointTransaction cancel=mapper.cancellation(100);
        assertEquals(new BigDecimal("-100"),cancel.getPointAmount());assertEquals(new BigDecimal("50"),cancel.getBalanceAfter());
        assertEquals(1L,cancel.getCreatedBy());assertEquals("잘못된 지급",cancel.getCancelReason());assertEquals(before.getRevision(),original(100).getRevision());
        assertEquals(id,points.cancel(1,100,"잘못된 지급",before.getRevision()));assertBalance("50");assertEquals(3,count());
        assertEquals(409,assertThrows(NoticeProblem.class,()->points.cancel(1,100,"다른 사유",before.getRevision())).getStatus());
        assertTrue(points.member(1,2).isBalanceConsistent());
    }
    @Test void cancellationMvcRejectsCsrfAndIgnoresRequestActor() throws Exception {
        MockHttpSession session=admin();MvcResult page=fixture.mvc.perform(get("/admin/points").session(session)).andReturn();
        assertEquals(403,fixture.mvc.perform(post("/admin/points/transactions/100/cancel").session(session)
            .param("reason","취소").param("revision",original(100).getRevision())).andReturn().getResponse().getStatus());
        assertEquals(2,count());assertBalance("150");
        assertEquals(302,fixture.mvc.perform(post("/admin/points/transactions/100/cancel").session(session).param("_csrf",csrf(page))
            .param("reason","취소").param("revision",original(100).getRevision()).param("actor","2").param("createdBy","2")).andReturn().getResponse().getStatus());
        assertEquals(1L,mapper.cancellation(100).getCreatedBy());assertBalance("50");
    }
    @Test void ledgerMismatchStillRejectsCancellationBeforeAnyWrite() {
        fixture.jdbc.update("UPDATE tblMember SET point_balance=40 WHERE member_id=2");
        assertEquals(409,assertThrows(NoticeProblem.class,()->points.cancel(1,100,"취소",original(100).getRevision())).getStatus());assertEquals(2,count());assertBalance("40");
        fixture.jdbc.update("UPDATE tblMember SET point_balance=200 WHERE member_id=2");
        assertEquals(409,assertThrows(NoticeProblem.class,()->points.cancel(1,100,"취소",original(100).getRevision())).getStatus());assertEquals(2,count());assertBalance("200");
    }
    @Test void spentGrantIsReversedInFullEvenWhenBalanceBecomesNegative() {
        prepareSpentGrant("1000","300");PointTransaction before=original(100);
        long id=points.cancel(1,100,"원지급 취소",before.getRevision());
        assertBalance("-700");assertEquals(3,count());PointTransaction reversed=mapper.cancellation(100);
        assertEquals(id,reversed.getTransactionId());assertEquals(new BigDecimal("-1000"),reversed.getPointAmount());
        assertEquals(new BigDecimal("-700"),reversed.getBalanceAfter());assertEquals(100L,reversed.getOriginalTransactionId());
        assertEquals(1L,reversed.getCreatedBy());assertEquals("원지급 취소",reversed.getCancelReason());
        assertEquals(before.getRevision(),original(100).getRevision());assertTrue(points.member(1,2).isBalanceConsistent());
        assertEquals(id,points.cancel(1,100,"원지급 취소",before.getRevision()));assertBalance("-700");assertEquals(3,count());
    }
    @Test void exactRemainingBalanceCanBeReversedToZero() {
        points.cancel(1,100,"첫 지급 취소",original(100).getRevision());
        points.cancel(1,101,"남은 지급 취소",original(101).getRevision());
        assertBalance("0");assertEquals(4,count());assertTrue(points.member(1,2).isBalanceConsistent());
    }
    @Test void missingOriginalCannotCreateReversal() {
        assertEquals(404,assertThrows(NoticeProblem.class,()->points.cancel(1,999,"없는 지급 취소","missing")).getStatus());
        assertEquals(2,count());assertBalance("150");
    }
    @Test void negativeReversalDoesNotEnableUseReversalOrArbitraryAdjustments() {
        prepareSpentGrant("1000","300");
        assertEquals(409,assertThrows(NoticeProblem.class,()->points.cancel(1,102,"사용 거래 취소 시도",original(102).getRevision())).getStatus());
        assertEquals(503,assertThrows(NoticeProblem.class,()->points.rejectManualAdjustment(1)).getStatus());
        assertEquals("TEST_USE",original(102).getTransactionType());assertEquals(new BigDecimal("-700"),original(102).getPointAmount());
        assertBalance("300");assertEquals(2,count());
    }
    @Test void onlyExplicitGrantReversalContractEnablesCancellation() {
        assertTrue(new PointCancellationContract("GRANT_REVERSAL","TEST_REWARD","TEST_CANCEL","TEST_CANCEL_SOURCE").isConfigured());
        for(String mode:Arrays.asList(null,"","NON_NEGATIVE","ALLOW_ALL"))
            assertFalse(new PointCancellationContract(mode,"TEST_REWARD","TEST_CANCEL","TEST_CANCEL_SOURCE").isConfigured());
    }
    @Test void reversalBeyondOracleNumber19RangeIsRejectedWithoutPartialRows() {
        prepareSpentGrant("9999999999999999999","0");
        fixture.jdbc.update("INSERT INTO tblPointTransaction(transaction_id,member_id,transaction_type,point_amount,balance_after,source_type,request_key,processed_at) VALUES (103,2,'TEST_LEGACY',-1,-1,'TEST_LEGACY','test-range-history',SYSDATE)");
        fixture.jdbc.update("UPDATE tblMember SET point_balance=-1 WHERE member_id=2");
        NoticeProblem failure=assertThrows(NoticeProblem.class,()->points.cancel(1,100,"저장 범위 확인",original(100).getRevision()));
        assertEquals(409,failure.getStatus());assertTrue(failure.getMessage().contains("저장 범위"));
        assertEquals(3,count());assertBalance("-1");assertNull(mapper.cancellation(100));
    }
    @Test void invalidReasonWrongKindAndStaleRevisionNeverChangeLedger() {
        for(String reason:List.of(" ","가".repeat(167),"bad\0reason","\uD800"))assertThrows(IllegalArgumentException.class,()->points.cancel(1,100,reason,original(100).getRevision()));
        assertEquals(409,assertThrows(NoticeProblem.class,()->points.cancel(1,100,"취소","stale")).getStatus());
        fixture.jdbc.update("UPDATE tblPointTransaction SET transaction_type='TEST_OTHER' WHERE transaction_id=100");
        assertEquals(409,assertThrows(NoticeProblem.class,()->points.cancel(1,100,"취소",original(100).getRevision())).getStatus());assertEquals(2,count());assertBalance("150");
    }
    @Test void concurrentSameOriginalCancellationCommitsOnce() throws Exception {
        prepareSpentGrant("1000","300");
        String revision=original(100).getRevision();List<Long> ids=race(()->points.cancel(1,100,"동시 취소",revision),()->points.cancel(1,100,"동시 취소",revision));
        assertEquals(ids.get(0),ids.get(1));assertEquals(3,count());assertBalance("-700");
    }
    @Test void differentOriginalsForOneMemberSerializeWithoutLostBalance() throws Exception {
        fixture.jdbc.update("INSERT INTO tblPointTransaction(transaction_id,member_id,transaction_type,point_amount,balance_after,source_type,request_key,processed_at) VALUES (102,2,'TEST_USE',-110,40,'TEST_EXCHANGE','test-concurrent-use',SYSDATE)");
        fixture.jdbc.update("UPDATE tblMember SET point_balance=40 WHERE member_id=2");
        String first=original(100).getRevision(),second=original(101).getRevision();
        race(()->points.cancel(1,100,"첫 지급 취소",first),()->points.cancel(1,101,"둘째 지급 취소",second));
        assertBalance("-110");assertEquals(5,count());assertTrue(points.member(1,2).isBalanceConsistent());
    }
    @Test void failureAfterRealBalanceUpdateRollsBackCancellationAndBalance() {
        prepareSpentGrant("1000","300");
        ((Advised)points).addAdvice((org.aopalliance.intercept.MethodInterceptor) invocation->{Object result=invocation.proceed();if(invocation.getMethod().getName().equals("cancel"))throw new DataIntegrityViolationException("test-only failure");return result;});
        String revision=original(100).getRevision();assertThrows(DataIntegrityViolationException.class,()->points.cancel(1,100,"롤백 확인",revision));
        assertEquals(2,count());assertBalance("300");assertNull(mapper.cancellation(100));
    }
    private void prepareSpentGrant(String grant,String balance) {
        BigDecimal given=new BigDecimal(grant),remaining=new BigDecimal(balance);
        fixture.jdbc.update("DELETE FROM tblPointTransaction WHERE transaction_id=101");
        fixture.jdbc.update("UPDATE tblPointTransaction SET point_amount=?,balance_after=? WHERE transaction_id=100",given,given);
        fixture.jdbc.update("INSERT INTO tblPointTransaction(transaction_id,member_id,transaction_type,point_amount,balance_after,source_type,request_key,processed_at,created_by) VALUES (102,2,'TEST_USE',?,?,'TEST_EXCHANGE','test-spent-grant',SYSDATE,2)",remaining.subtract(given),remaining);
        fixture.jdbc.update("UPDATE tblMember SET point_balance=? WHERE member_id=2",remaining);
    }
    private PointTransaction original(long id) {return mapper.lockTransaction(id);}
    private int count() {return fixture.jdbc.queryForObject("SELECT COUNT(*) FROM tblPointTransaction",Integer.class);}
    private void assertBalance(String expected) {assertEquals(new BigDecimal(expected),fixture.jdbc.queryForObject("SELECT point_balance FROM tblMember WHERE member_id=2",BigDecimal.class));}
    private static MockHttpSession admin() {MockHttpSession session=new MockHttpSession();session.setAttribute("TEST_MEMBER_ID",1L);return session;}
    private static String csrf(MvcResult result) {return (String)result.getRequest().getAttribute("csrfToken");}
    private static <T> List<T> race(Callable<T> first,Callable<T> second) throws Exception {
        ExecutorService pool=Executors.newFixedThreadPool(2);CountDownLatch start=new CountDownLatch(1);
        try{Future<T> a=pool.submit(()->{start.await();return first.call();});Future<T> b=pool.submit(()->{start.await();return second.call();});start.countDown();return List.of(a.get(12,TimeUnit.SECONDS),b.get(12,TimeUnit.SECONDS));}finally{pool.shutdownNow();}
    }
}
