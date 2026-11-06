package com.hankki.app.admin;

import com.hankki.app.admin.mapper.AdminBusinessMapper;
import com.hankki.app.admin.model.AdminBusinessReviewRequest;
import com.hankki.app.admin.model.AdminBusinessRevokeRequest;
import com.hankki.app.admin.service.AdminBusinessService;
import java.util.concurrent.*;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.plugin.*;
import org.apache.ibatis.session.*;
import org.junit.jupiter.api.*;
import org.springframework.dao.DataAccessException;
import static org.junit.jupiter.api.Assertions.*;

/** Real transactional service and SQL; the query gate only schedules competing H2 requests.
 * No Oracle DDL, production accounts, credentials, or manually granted sessions. */
class AdminBusinessConcurrencyIntegrationTest {
    private AdminDatabaseIntegrationTest fixture;
    private AdminBusinessService service;
    private ExecutorService workers;

    @BeforeEach void setup() {
        fixture=new AdminDatabaseIntegrationTest();fixture.setup();
        // Match the agreed Oracle constraint without changing legacy corruption/auth fixtures.
        fixture.jdbc.execute("ALTER TABLE tblAuth ADD CONSTRAINT auth_race_member_unique UNIQUE(member_id)");
        service=fixture.context.getBean(AdminBusinessService.class);
        workers=Executors.newFixedThreadPool(2);
        fixture.jdbc.execute("CREATE SEQUENCE seq_auth START WITH 100");
        fixture.jdbc.execute("CREATE SEQUENCE seq_business_manager START WITH 100");
        for(long id:new long[]{3,4})fixture.jdbc.update("INSERT INTO tblMember(member_id,login_id,password_hash,nickname,member_name,email) VALUES(?,?,'unused','fixture','fixture',?)",id,"race"+id,"race"+id+"@example.invalid");
        for(long id:new long[]{2,3})fixture.jdbc.update("INSERT INTO tblFacility(facility_id,facility_type,facility_name) VALUES(?,'RESTAURANT','race fixture')",id);
    }
    @AfterEach void close() {
        if(workers!=null)workers.shutdownNow();
        if(fixture!=null)fixture.close();
    }

    @Test void differentApplicantsForOneFacilityHaveExactlyOneApprovedOwner() throws Exception {
        application(7,2,3);application(8,2,4);gate(2,true);
        RuntimeException[] outcomes=compete(()->approve(7),()->approve(8));
        assertOneWinner(outcomes);
        assertEquals(1,count("tblBusinessManager WHERE facility_id=2 AND usable_flag='Y'"));
        assertEquals(1,count("tblAuth WHERE member_id IN (3,4)"));
        assertEquals(1,count("tblBusinessApplication WHERE application_id IN (7,8) AND approval_status='APPROVED'"));
        assertEquals(1,count("tblBusinessApplication WHERE application_id IN (7,8) AND approval_status='PENDING' AND updated_by IS NULL"));
    }
    @Test void oneApplicantForDifferentFacilitiesGetsOnlyOneRoleAndConnection() throws Exception {
        application(7,2,3);application(8,3,3);gate(2,true);
        assertOneWinner(compete(()->approve(7),()->approve(8)));
        assertEquals(1,count("tblAuth WHERE member_id=3"));
        assertEquals(1,count("tblBusinessManager WHERE member_id=3 AND usable_flag='Y'"));
        assertEquals(1,count("tblBusinessApplication WHERE application_id IN (7,8) AND approval_status='PENDING' AND updated_by IS NULL"));
    }
    @Test void duplicateApprovalOfTheSameApplicationHasOneOutcome() throws Exception {
        application(7,2,3);gate(2,true);
        assertOneWinner(compete(()->approve(7),()->approve(7)));
        assertEquals(1,count("tblAuth WHERE member_id=3"));
        assertEquals(1,count("tblBusinessManager WHERE facility_id=2 AND usable_flag='Y'"));
        assertEquals("APPROVED",status(7));
    }
    @Test void revokeAndNewApprovalShareFacilityLockOrderAndCannotCreateTwoOwners() throws Exception {
        application(7,2,3);application(8,2,4);approve(7);gate(2,true);
        RuntimeException[] outcomes=compete(()->approve(8),()->revoke(7));
        assertNull(outcomes[1],"revocation must complete");
        if(outcomes[0]!=null)assertInstanceOf(IllegalArgumentException.class,outcomes[0]);
        int replacement=outcomes[0]==null?1:0;
        assertEquals("REVOKED",status(7));
        assertEquals(0,count("tblAuth WHERE member_id=3"));
        assertEquals(0,count("tblBusinessManager WHERE member_id=3 AND usable_flag='Y'"));
        assertEquals(replacement,count("tblBusinessManager WHERE facility_id=2 AND usable_flag='Y'"));
        assertEquals(replacement,count("tblAuth WHERE member_id=4"));
        assertEquals(replacement==1?"APPROVED":"PENDING",status(8));
    }
    @Test void failingManagerInsertRollsBackBothRequestsAndReleasesLocks() throws Exception {
        application(7,2,3);application(8,2,4);fixture.jdbc.execute("DROP SEQUENCE seq_business_manager");gate(2,true);
        for(RuntimeException failure:compete(()->approve(7),()->approve(8)))assertInstanceOf(DataAccessException.class,failure);
        assertEquals(0,count("tblAuth WHERE member_id IN (3,4)"));
        assertEquals(0,count("tblBusinessManager WHERE facility_id=2"));
        assertEquals(2,count("tblBusinessApplication WHERE application_id IN (7,8) AND approval_status='PENDING' AND updated_by IS NULL"));
        fixture.jdbc.execute("CREATE SEQUENCE seq_business_manager START WITH 100");
        approve(7);
        assertEquals("APPROVED",status(7));assertEquals(1,count("tblBusinessManager WHERE facility_id=2 AND usable_flag='Y'"));
    }
    @Test void applicantBlockedAfterInitialReadIsRecheckedBeforeGrantingRole() throws Exception {
        application(7,2,3);QueryGate gate=gate(1,false);
        Future<RuntimeException> approval=workers.submit(()->outcome(()->approve(7)));
        try {
            assertTrue(gate.observed.await(8,TimeUnit.SECONDS),"initial eligibility read");
            fixture.jdbc.update("UPDATE tblMember SET blocked_flag='Y' WHERE member_id=3");
        } finally {gate.release.countDown();}
        assertInstanceOf(IllegalArgumentException.class,approval.get(12,TimeUnit.SECONDS));
        assertEquals("PENDING",status(7));assertEquals(0,count("tblAuth WHERE member_id=3"));
        assertEquals(0,count("tblBusinessManager WHERE facility_id=2"));
    }

    @Test void inactiveFacilityCannotBeApproved() {
        application(7,2,3);
        fixture.jdbc.update("UPDATE tblFacility SET usable_flag='N' WHERE facility_id=2");
        assertThrows(IllegalArgumentException.class,()->approve(7));
        assertEquals("PENDING",status(7));
        assertEquals(0,count("tblAuth WHERE member_id=3"));
        assertEquals(0,count("tblBusinessManager WHERE facility_id=2"));
    }
    private void application(long id,long facility,long member) {
        fixture.jdbc.update("INSERT INTO tblBusinessApplication(application_id,facility_id,member_id,place_type) VALUES(?,?,?,'RESTAURANT')",id,facility,member);
    }
    private void approve(long id) {
        AdminBusinessReviewRequest request=new AdminBusinessReviewRequest();request.setApplicationId(id);request.setAdminMemberId(1L);service.approve(request);
    }
    private void revoke(long id) {
        AdminBusinessRevokeRequest request=new AdminBusinessRevokeRequest();request.setApplicationId(id);request.setAdminMemberId(1L);request.setRevokedReason("fixture revocation");service.revoke(request);
    }
    private int count(String from) {return fixture.jdbc.queryForObject("SELECT COUNT(*) FROM "+from,Integer.class);}
    private String status(long id) {return fixture.jdbc.queryForObject("SELECT approval_status FROM tblBusinessApplication WHERE application_id=?",String.class,id);}
    private QueryGate gate(int reads,boolean automatic) {
        QueryGate gate=new QueryGate(reads,automatic);fixture.context.getBean(SqlSessionFactory.class).getConfiguration().addInterceptor(gate);return gate;
    }
    private RuntimeException[] compete(Runnable a,Runnable b) throws Exception {
        Future<RuntimeException> first=workers.submit(()->outcome(a));Future<RuntimeException> second=workers.submit(()->outcome(b));
        return new RuntimeException[]{first.get(15,TimeUnit.SECONDS),second.get(15,TimeUnit.SECONDS)};
    }
    private static RuntimeException outcome(Runnable operation) {try{operation.run();return null;}catch(RuntimeException failure){return failure;}}
    private static void assertOneWinner(RuntimeException[] outcomes) {
        assertEquals(1,(outcomes[0]==null?1:0)+(outcomes[1]==null?1:0),"exactly one approval commits");
        RuntimeException rejected=outcomes[0]==null?outcomes[1]:outcomes[0];
        assertTrue(rejected instanceof IllegalArgumentException || rejected instanceof IllegalStateException,
            "loser must see current business state, not an SQL error");
    }

    @Intercepts(@Signature(type=Executor.class,method="query",args={MappedStatement.class,Object.class,RowBounds.class,ResultHandler.class}))
    public static class QueryGate implements Interceptor {
        final CountDownLatch observed,release=new CountDownLatch(1);
        final boolean automatic;
        final ThreadLocal<Boolean> first=ThreadLocal.withInitial(()->true);
        QueryGate(int reads,boolean automatic){this.observed=new CountDownLatch(reads);this.automatic=automatic;}
        @Override public Object intercept(Invocation invocation) throws Throwable {
            Object result=invocation.proceed();
            String id=((MappedStatement)invocation.getArgs()[0]).getId();
            if(id.equals(AdminBusinessMapper.class.getName()+".findById") && first.get()) {
                first.set(false);observed.countDown();
                if(automatic && !observed.await(8,TimeUnit.SECONDS))throw new AssertionError("concurrent eligibility reads not observed");
                if(!automatic && !release.await(8,TimeUnit.SECONDS))throw new AssertionError("eligibility change not released");
            }
            return result;
        }
    }
}
