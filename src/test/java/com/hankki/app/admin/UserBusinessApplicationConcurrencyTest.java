package com.hankki.app.admin;

import com.hankki.app.member.mapper.MyPageMapper;
import com.hankki.app.member.service.MemberService;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.AnnotationTransactionAttributeSource;
import org.springframework.transaction.interceptor.TransactionInterceptor;
import static org.junit.jupiter.api.Assertions.*;

class UserBusinessApplicationConcurrencyTest {
    @Test void concurrentRequestsFromOneMemberCreateOnePendingApplication() throws Exception {
        AdminDatabaseIntegrationTest fixture = new AdminDatabaseIntegrationTest();
        ExecutorService workers = Executors.newFixedThreadPool(2);
        fixture.setup();
        try {
            fixture.jdbc.execute("CREATE SEQUENCE IF NOT EXISTS seq_business_application START WITH 500000");
            fixture.jdbc.update("INSERT INTO tblMember(member_id,login_id,password_hash,nickname,member_name,email) VALUES (975,'apply_race','unused','동시 신청 회원','시험','race@test.local')");
            fixture.jdbc.update("INSERT INTO tblFacility(facility_id,facility_type,facility_name) VALUES (975,'RESTAURANT','동시 신청 시험')");
            MyPageMapper real=fixture.context.getBean(MyPageMapper.class);
            MyPageMapper mapper=(MyPageMapper)Proxy.newProxyInstance(getClass().getClassLoader(),
                    new Class<?>[]{MyPageMapper.class},(self,method,args)->{
                        if(method.getName().equals("insertBusinessApplication")) Thread.sleep(100);
                        try { return method.invoke(real,args); }
                        catch(InvocationTargetException error) { throw error.getCause(); }
                    });
            MemberService target=new MemberService(null,null,mapper,null,null);
            ProxyFactory factory=new ProxyFactory(target);factory.setProxyTargetClass(true);
            factory.addAdvice(new TransactionInterceptor(fixture.context.getBean(PlatformTransactionManager.class),
                    new AnnotationTransactionAttributeSource()));
            MemberService service=(MemberService)factory.getProxy();
            CountDownLatch start=new CountDownLatch(1);
            Future<Boolean> first=workers.submit(()->{start.await();return service.applyBusiness(975L,975L,"증빙");});
            Future<Boolean> second=workers.submit(()->{start.await();return service.applyBusiness(975L,975L,"증빙");});
            start.countDown();
            int accepted=(first.get(10,TimeUnit.SECONDS)?1:0)+(second.get(10,TimeUnit.SECONDS)?1:0);
            assertEquals(1,accepted);
            assertEquals(1,fixture.jdbc.queryForObject("SELECT COUNT(*) FROM tblBusinessApplication WHERE member_id=975 AND approval_status='PENDING'",Integer.class));
        } finally { workers.shutdownNow();fixture.close(); }
    }
}
