package com.hankki.app.admin;

import com.hankki.app.admin.security.*;
import com.hankki.app.servicenotice.service.NoticeProblem;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.*;
import static org.junit.jupiter.api.Assertions.*;

/** Deterministic expiration at session access boundaries; no sleeps or production login assumptions. */
class AdminSessionLifecycleTest {
    private static final String MEMBER="TEST_MEMBER_ID";
    private static final String CSRF=AdminNoticeInterceptor.class.getName()+".csrf";

    @Test void expirationDuringIdentityAttributeReadReturns401() {
        MockHttpSession session=new MockHttpSession() {
            @Override public Object getAttribute(String name) {
                if(MEMBER.equals(name))invalidate();return super.getAttribute(name);
            }
        };
        session.setAttribute(MEMBER,1L);
        MockHttpServletRequest request=request(session);
        assertEquals(401,assertThrows(NoticeProblem.class,()->new ConfiguredSessionIdentity(MEMBER).memberId(request)).getStatus());
    }
    @Test void sessionDisappearingAfterIdentityDoesNotCauseNullPointerOrPublishActor() {
        MockHttpSession session=new MockHttpSession();session.setAttribute(MEMBER,1L);
        MockHttpServletRequest request=request(session);MockHttpServletResponse response=new MockHttpServletResponse();
        AdminNoticeInterceptor guard=new AdminNoticeInterceptor(r->{
            long id=new ConfiguredSessionIdentity(MEMBER).memberId(r);session.invalidate();return id;
        },id->{});
        assertEquals(401,assertThrows(NoticeProblem.class,()->guard.preHandle(request,response,new Object())).getStatus());
        assertNull(request.getAttribute(AdminNoticeInterceptor.MEMBER));assertNull(request.getAttribute("adminMemberId"));
        assertEquals("no-store",response.getHeader("Cache-Control"));
    }
    @Test void expirationDuringCsrfReadAndWriteReturns401WithoutPublishingToken() {
        for(boolean duringWrite:new boolean[]{false,true}) {
            MockHttpSession session=new MockHttpSession() {
                @Override public Object getAttribute(String name) {
                    if(!duringWrite && CSRF.equals(name))invalidate();return super.getAttribute(name);
                }
                @Override public void setAttribute(String name,Object value) {
                    if(duringWrite && CSRF.equals(name))invalidate();super.setAttribute(name,value);
                }
            };
            session.setAttribute(MEMBER,1L);MockHttpServletRequest request=request(session);
            AdminNoticeInterceptor guard=new AdminNoticeInterceptor(new ConfiguredSessionIdentity(MEMBER),id->{});
            assertEquals(401,assertThrows(NoticeProblem.class,()->guard.preHandle(request,new MockHttpServletResponse(),new Object())).getStatus());
            assertNull(request.getAttribute("csrfToken"));assertNull(request.getAttribute(AdminNoticeInterceptor.MEMBER));
        }
    }
    @Test void issuingSubmissionTokenForMissingOrExpiredSessionReturns401() {
        assertEquals(401,assertThrows(NoticeProblem.class,()->AdminSubmissionTokens.issue(null,1)).getStatus());
        MockHttpSession session=new MockHttpSession();session.invalidate();
        assertEquals(401,assertThrows(NoticeProblem.class,()->AdminSubmissionTokens.issue(session,1)).getStatus());
    }
    @Test void expiredSubmissionSessionNeverCallsWriteOperation() {
        MockHttpSession session=new MockHttpSession();String token=AdminSubmissionTokens.issue(session,1);session.invalidate();
        AtomicInteger writes=new AtomicInteger();
        assertEquals(401,assertThrows(NoticeProblem.class,()->AdminSubmissionTokens.execute(session,1,token,writes::incrementAndGet)).getStatus());
        assertEquals(0,writes.get());
    }
    @Test void operationIllegalStateIsNotMislabelledAsSessionExpirationAndCanRetry() {
        MockHttpSession session=new MockHttpSession();String token=AdminSubmissionTokens.issue(session,1);
        IllegalStateException failure=new IllegalStateException("test-only operation failure");AtomicInteger writes=new AtomicInteger();
        assertSame(failure,assertThrows(IllegalStateException.class,()->AdminSubmissionTokens.execute(session,1,token,()->{writes.incrementAndGet();throw failure;})));
        assertEquals(77,AdminSubmissionTokens.execute(session,1,token,()->{writes.incrementAndGet();return 77;}));
        assertEquals(77,AdminSubmissionTokens.execute(session,1,token,()->{throw new AssertionError("Committed replay must not write again");}));
        assertEquals(2,writes.get());
    }
    @Test void concurrentDuplicateSubmissionStillExecutesOnce() throws Exception {
        MockHttpSession session=new MockHttpSession();String token=AdminSubmissionTokens.issue(session,1);AtomicInteger writes=new AtomicInteger();
        ExecutorService pool=Executors.newFixedThreadPool(2);CountDownLatch start=new CountDownLatch(1);
        Callable<Long> submit=()->{start.await();return AdminSubmissionTokens.execute(session,1,token,()->{writes.incrementAndGet();return 77;});};
        try {
            Future<Long> first=pool.submit(submit),second=pool.submit(submit);start.countDown();
            assertEquals(77L,first.get(12,TimeUnit.SECONDS));assertEquals(77L,second.get(12,TimeUnit.SECONDS));assertEquals(1,writes.get());
        }finally{pool.shutdownNow();}
    }
    private static MockHttpServletRequest request(MockHttpSession session) {
        MockHttpServletRequest request=new MockHttpServletRequest("GET","/admin/dashboard");request.setSession(session);return request;
    }
}
