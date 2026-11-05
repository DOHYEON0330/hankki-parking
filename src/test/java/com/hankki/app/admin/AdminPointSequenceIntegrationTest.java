package com.hankki.app.admin;

import com.hankki.app.point.mapper.PointMapper;
import com.hankki.app.point.service.PointService;
import com.hankki.app.servicenotice.service.NoticeProblem;
import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.*;
import org.springframework.aop.framework.Advised;
import org.springframework.dao.DataIntegrityViolationException;
import static org.junit.jupiter.api.Assertions.*;

/** Sequence SQL and real transactional services in isolated H2; never creates shared Oracle DDL. */
class AdminPointSequenceIntegrationTest {
    AdminDatabaseIntegrationTest fixture;
    PointService points;
    PointMapper mapper;
    @BeforeEach void setup() {setup(Map.of());}
    private void setup(Map<String,Object> properties) {
        fixture=new AdminDatabaseIntegrationTest();
        java.util.Map<String,Object> config=new java.util.HashMap<>(properties);
        config.put("ADMIN_POINT_TRANSACTION_ID_MODE","SEQUENCE");
        fixture.setup(config);
        // Test-only in-memory schema. The shared Oracle sequence is owned by the DB implementer.
        fixture.jdbc.execute("CREATE SEQUENCE SEQ_POINT_TRANSACTION START WITH 100001");
        PointFixtureData.seed(fixture.jdbc);
        points=fixture.context.getBean(PointService.class);mapper=fixture.context.getBean(PointMapper.class);
    }
    @AfterEach void close() {fixture.close();}

    @Test void cancellationUsesExistingSequenceSqlAndPreservesLedgerBalance() {
        long id=points.cancel(1,100,"sequence cancellation",mapper.lockTransaction(100).getRevision());
        assertEquals(100001L,id);
        assertEquals(id,mapper.cancellation(100).getTransactionId());
        assertBalance("50");assertTrue(points.member(1,2).isBalanceConsistent());
    }

    @Test void duplicateRetryReturnsOriginalResultWithoutConsumingAnotherId() {
        String revision=mapper.lockTransaction(100).getRevision();
        long id=points.cancel(1,100,"sequence retry",revision);
        assertEquals(id,points.cancel(1,100,"sequence retry",revision));
        assertEquals(100002L,mapper.nextTransactionId());
        assertEquals(3,ledgerCount());assertBalance("50");
    }

    @Test void missingBusinessCodeBlocksBeforeSequenceConsumption() {
        fixture.close();setup(Map.of("ADMIN_POINT_CANCEL_SOURCE_TYPE",""));
        assertFalse(points.isCancellationConfigured());
        assertEquals(503,assertThrows(NoticeProblem.class,()->points.cancel(1,100,"blocked",mapper.lockTransaction(100).getRevision())).getStatus());
        assertEquals(100001L,mapper.nextTransactionId());
        assertEquals(2,ledgerCount());assertBalance("150");
    }

    @Test void primaryKeyCollisionRetriesSequenceWithoutOverwritingExistingLedger() {
        fixture.jdbc.update("INSERT INTO tblPointTransaction(transaction_id,member_id,transaction_type,point_amount,balance_after,source_type,request_key,processed_at) VALUES (100001,2,'TEST_LEGACY',1,151,'TEST_ONLY','test-sequence-collision',SYSDATE)");
        fixture.jdbc.update("UPDATE tblMember SET point_balance=151 WHERE member_id=2");
        long id=points.cancel(1,100,"sequence collision",mapper.lockTransaction(100).getRevision());
        assertEquals(100002L,id);assertBalance("51");assertEquals(4,ledgerCount());
        assertEquals("TEST_LEGACY",mapper.lockTransaction(100001).getTransactionType());
    }

    @Test void failureRollsBackRowsAndBalanceButDoesNotRewindSequence() {
        ((Advised)points).addAdvice((org.aopalliance.intercept.MethodInterceptor) invocation->{
            Object result=invocation.proceed();
            if(invocation.getMethod().getName().equals("cancel"))throw new DataIntegrityViolationException("test-only sequence rollback");
            return result;
        });
        String revision=mapper.lockTransaction(100).getRevision();
        assertThrows(DataIntegrityViolationException.class,()->points.cancel(1,100,"sequence rollback",revision));
        assertBalance("150");assertEquals(2,ledgerCount());assertNull(mapper.cancellation(100));
        assertEquals(100002L,mapper.nextTransactionId());
    }

    private int ledgerCount() {return fixture.jdbc.queryForObject("SELECT COUNT(*) FROM tblPointTransaction",Integer.class);}
    private void assertBalance(String value) {assertEquals(new BigDecimal(value),fixture.jdbc.queryForObject("SELECT point_balance FROM tblMember WHERE member_id=2",BigDecimal.class));}
}
