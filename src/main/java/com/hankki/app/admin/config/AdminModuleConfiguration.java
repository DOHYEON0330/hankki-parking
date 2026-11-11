package com.hankki.app.admin.config;

import com.hankki.app.admin.security.*;
import com.hankki.app.servicenotice.mapper.ServiceNoticeMapper;
import com.hankki.app.servicenotice.service.*;
import javax.sql.DataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/** Root-context services only. MVC controllers belong to the servlet context. */
@Configuration
@EnableTransactionManagement
public class AdminModuleConfiguration {
    @Bean public DataSourceTransactionManager transactionManager(DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }
    @Bean public AdminAuthorization adminAuthorization(ServiceNoticeMapper mapper, Environment env) {
        return new AdminAuthorization(mapper, env.getProperty("ADMIN_SERVICE_ROLE_ID"));
    }
    @Bean public AdminSessionIdentity adminSessionIdentity(Environment env) {
        return new ConfiguredSessionIdentity(env.getProperty("ADMIN_SESSION_MEMBER_ID_ATTRIBUTE"));
    }
    @Bean public AdminNoticeInterceptor adminNoticeInterceptor(AdminSessionIdentity identity, AdminAuthorization authorization) {
        return new AdminNoticeInterceptor(identity, authorization::requireAdmin);
    }
    @Bean public ServiceNoticeService serviceNoticeService(ServiceNoticeMapper mapper, AdminAuthorization auth, Environment env) {
        NoticeIdGenerator ids="SEQUENCE".equals(env.getProperty("ADMIN_NOTICE_ID_MODE"))
            ? new SequenceNoticeIdGenerator(mapper::nextNoticeId)
            : new ConfiguredNoticeIdGenerator(env.getProperty("ADMIN_NOTICE_ID_MODE"));
        return new ServiceNoticeService(mapper, auth, ids);
    }
}
