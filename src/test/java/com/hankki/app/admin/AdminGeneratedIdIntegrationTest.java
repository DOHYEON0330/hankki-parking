package com.hankki.app.admin;

import com.hankki.app.admin.security.AdminAuthorization;
import com.hankki.app.inquiry.mapper.InquiryMapper;
import com.hankki.app.inquiry.service.InquiryService;
import com.hankki.app.servicenotice.mapper.ServiceNoticeMapper;
import com.hankki.app.servicenotice.model.ServiceNoticeWriteRequest;
import com.hankki.app.servicenotice.service.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.*;
import org.springframework.aop.framework.Advised;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.transaction.interceptor.TransactionInterceptor;
import static org.junit.jupiter.api.Assertions.*;

/** Supplied generators are test adapters only; real production MyBatis and Spring transactions are used. */
class AdminGeneratedIdIntegrationTest {
    private AdminDatabaseIntegrationTest fixture;
    @BeforeEach void setup() {fixture=new AdminDatabaseIntegrationTest();fixture.setup();}
    @AfterEach void close() {fixture.close();}

    @Test void noticeRejectsNonPositiveGeneratedIdsWithoutInserting() {
        for(long invalid:new long[]{0,-1,Long.MIN_VALUE}) {
            AtomicInteger calls=new AtomicInteger();
            ServiceNoticeService service=notices(()->{calls.incrementAndGet();return invalid;});
            assertEquals(503,assertThrows(NoticeProblem.class,()->service.create(1,form())).getStatus());
            assertEquals(1,calls.get());assertEquals(0,noticeCount());
        }
    }
    @Test void replyRejectsNonPositiveGeneratedIdsWithoutInserting() {
        String revision=fixture.inquiries.detail(1,1).getRevision();
        for(long invalid:new long[]{0,-1,Long.MIN_VALUE}) {
            AtomicInteger calls=new AtomicInteger();
            InquiryService service=replies(()->{calls.incrementAndGet();return invalid;});
            assertEquals(503,assertThrows(NoticeProblem.class,()->service.reply(1,1,"공식 답변",revision)).getStatus());
            assertEquals(1,calls.get());assertEquals(0,replyCount());
        }
    }
    @Test void noticeRecoversFromActualPrimaryKeyCollisionAndPreservesExistingRow() {
        notices(()->77L).create(1,form());
        fixture.jdbc.update("UPDATE tblServiceNotice SET title='기존 공지' WHERE notice_id=77");
        AtomicInteger calls=new AtomicInteger();
        long id=notices(()->calls.incrementAndGet()==1?77L:78L).create(1,form());
        assertEquals(78,id);assertEquals(2,calls.get());assertEquals(2,noticeCount());
        assertEquals("기존 공지",fixture.notices.detail(1,77).getTitle());
        assertEquals(1L,fixture.notices.detail(1,78).getCreatedBy());
    }
    @Test void replyRecoversFromActualPrimaryKeyCollisionAndPreservesOtherInquiry() {
        seedOtherReply();String revision=fixture.inquiries.detail(1,1).getRevision();
        AtomicInteger calls=new AtomicInteger();
        InquiryService service=replies(()->calls.incrementAndGet()==1?77L:78L);
        assertEquals(78,service.reply(1,1,"새 공식 답변",revision));
        assertEquals(2,calls.get());assertEquals(2,replyCount());
        assertEquals("다른 건의의 기존 답변",fixture.inquiries.replies(1,2).get(0).getContent());
        assertEquals(77L,fixture.inquiries.replies(1,2).get(0).getReplyId());
        assertEquals(1L,fixture.inquiries.replies(1,1).get(0).getAdminMemberId());
        assertEquals(409,assertThrows(NoticeProblem.class,()->service.reply(1,1,"새 공식 답변",revision)).getStatus());
        assertEquals(2,calls.get());assertEquals(2,replyCount());
    }
    @Test void exhaustedReplyCollisionsAreBoundedAndLeaveParentAvailableForRetry() {
        seedOtherReply();String revision=fixture.inquiries.detail(1,1).getRevision();
        AtomicInteger calls=new AtomicInteger();
        InquiryService service=replies(()->{calls.incrementAndGet();return 77L;});
        assertThrows(DuplicateKeyException.class,()->service.reply(1,1,"저장 실패 답변",revision));
        assertEquals(3,calls.get());assertEquals(1,replyCount());
        assertTrue(fixture.inquiries.replies(1,1).isEmpty());
        assertEquals(revision,fixture.inquiries.detail(1,1).getRevision());
        assertEquals(78,replies(()->78L).reply(1,1,"재시도 답변",revision));
        assertEquals(2,replyCount());
    }
    @Test void exhaustedNoticeCollisionsAreBoundedAndPreserveOriginal() {
        notices(()->77L).create(1,form());
        AtomicInteger calls=new AtomicInteger();
        ServiceNoticeService service=notices(()->{calls.incrementAndGet();return 77L;});
        assertThrows(DuplicateKeyException.class,()->service.create(1,form()));
        assertEquals(3,calls.get());assertEquals(1,noticeCount());
        assertEquals("신규 공지",fixture.notices.detail(1,77).getTitle());
    }
    @Test void currentAuthorizationAndReadinessAreCheckedBeforeCallingGenerator() {
        NoticeIdGenerator never=new NoticeIdGenerator() {
            public boolean isConfigured(){return false;}
            public long nextId(){throw new AssertionError("Unconfigured/unauthorized generator was called");}
        };
        assertEquals(403,assertThrows(NoticeProblem.class,()->notices(never).create(2,form())).getStatus());
        assertEquals(503,assertThrows(NoticeProblem.class,()->notices(never).create(1,form())).getStatus());
        assertEquals(403,assertThrows(NoticeProblem.class,()->replies(never).reply(2,1,"답변","revision")).getStatus());
        assertEquals(503,assertThrows(NoticeProblem.class,()->replies(never).reply(1,1,"답변","revision")).getStatus());
        assertEquals(0,noticeCount());assertEquals(0,replyCount());
    }
    @Test void errorAfterSuccessfulRetriedReplyInsertRollsBackNewRowOnly() {
        seedOtherReply();String revision=fixture.inquiries.detail(1,1).getRevision();
        AtomicInteger calls=new AtomicInteger();
        InquiryService service=replies(()->calls.incrementAndGet()==1?77L:78L);
        ((Advised)service).addAdvice((org.aopalliance.intercept.MethodInterceptor)invocation->{
            Object result=invocation.proceed();
            if(invocation.getMethod().getName().equals("reply"))throw new DataIntegrityViolationException("test-only failure after insert");
            return result;
        });
        assertThrows(DataIntegrityViolationException.class,()->service.reply(1,1,"롤백 답변",revision));
        assertEquals(2,calls.get());assertEquals(1,replyCount());assertTrue(fixture.inquiries.replies(1,1).isEmpty());
        assertEquals("다른 건의의 기존 답변",fixture.inquiries.replies(1,2).get(0).getContent());
    }
    private ServiceNoticeService notices(NoticeIdGenerator ids) {
        return transactional(new ServiceNoticeService(fixture.context.getBean(ServiceNoticeMapper.class),auth(),ids));
    }
    private InquiryService replies(NoticeIdGenerator ids) {
        return transactional(new InquiryService(fixture.context.getBean(InquiryMapper.class),auth(),"TEST_SUGGESTION",ids,"SINGLE_ACTIVE"));
    }
    @SuppressWarnings("unchecked") private <T> T transactional(T target) {
        ProxyFactory proxy=new ProxyFactory(target);proxy.setProxyTargetClass(true);
        proxy.addAdvice(fixture.context.getBean(TransactionInterceptor.class));return (T)proxy.getProxy();
    }
    private AdminAuthorization auth(){return fixture.context.getBean(AdminAuthorization.class);}
    private static ServiceNoticeWriteRequest form() {
        ServiceNoticeWriteRequest form=new ServiceNoticeWriteRequest();form.setTitle("신규 공지");form.setContent("공지 본문");return form;
    }
    private void seedOtherReply() {
        fixture.jdbc.update("INSERT INTO tblInquiry(inquiry_id,member_id,inquiry_type,title,content,public_flag) VALUES (2,2,'TEST_SUGGESTION','다른 건의','다른 원문','N')");
        fixture.jdbc.update("INSERT INTO tblSuggestionReply(reply_id,inquiry_id,admin_member_id,content,created_by) VALUES (77,2,1,'다른 건의의 기존 답변',1)");
    }
    private int noticeCount(){return fixture.jdbc.queryForObject("SELECT COUNT(*) FROM tblServiceNotice",Integer.class);}
    private int replyCount(){return fixture.jdbc.queryForObject("SELECT COUNT(*) FROM tblSuggestionReply",Integer.class);}
}
