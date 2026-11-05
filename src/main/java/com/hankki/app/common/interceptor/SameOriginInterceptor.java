package com.hankki.app.common.interceptor;

import java.io.IOException;
import java.util.Set;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.util.WebUtils;

@Component
public class SameOriginInterceptor implements HandlerInterceptor {	// 다른 사이트에서 몰래 보낸 저장, 삭제, 탈퇴 요청을 막는다 (CSRF)

	private static final Set<String> READ_METHODS = Set.of("GET", "HEAD", "OPTIONS");	// 데이터를 바꾸지 않는 요청

	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
		if (READ_METHODS.contains(request.getMethod()) || isSameOrigin(request)) return true;

		response.setStatus(HttpServletResponse.SC_FORBIDDEN);
		response.setContentType("text/plain;charset=UTF-8");
		response.getWriter().write("다른 사이트에서 보낸 요청은 처리할 수 없어요.");
		return false;
	}

	private boolean isSameOrigin(HttpServletRequest request) {
		try {
			return WebUtils.isSameOrigin(new ServletServerHttpRequest(request));	// 지금 브라우저는 다른 사이트에서 보내는 POST에 Origin을 붙이므로, Origin이 없으면 통과한다
		} catch (IllegalArgumentException | IllegalStateException wrongValue) {	// Origin 값의 형식이나 포트가 잘못된 경우
			return false;
		}
	}

}
