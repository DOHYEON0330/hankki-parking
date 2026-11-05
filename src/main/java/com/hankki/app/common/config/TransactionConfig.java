package com.hankki.app.common.config;

import javax.sql.DataSource;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@EnableTransactionManagement
public class TransactionConfig {	// root-context.xml을 고치지 않고 @Transactional을 켠다

	@Bean
	public DataSourceTransactionManager transactionManager(DataSource dataSource) {	// 관리자 쪽 설정과 같은 이름이라 합쳐도 하나만 남는다
		return new DataSourceTransactionManager(dataSource);
	}

}
