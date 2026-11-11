package com.hankki.app.common.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.handler.MappedInterceptor;

import com.hankki.app.common.interceptor.MemberStatusInterceptor;

@Configuration
public class MemberStatusConfig {	// servlet-context.xml을 고치지 않고 인터셉터를 등록한다

	@Bean
	public MappedInterceptor memberStatusMappedInterceptor(MemberStatusInterceptor interceptor) {	// 스프링이 이 형태의 빈을 찾아 적용한다
		return new MappedInterceptor(new String[] { "/**" }, interceptor);
	}

}
