package com.hankki.app.common.exception;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import javax.servlet.http.HttpServletRequest;

/** 업체 화면을 권한 없이 열었을 때 식당 업체 화면과 같은 곳으로 보낸다: 로그인 안 함 → 로그인 후 복귀, 권한 없음 → 지도와 안내 */
public final class PageAccessRedirects {

	private PageAccessRedirects() {}

	/** 브라우저 주소창 · 링크로 화면을 여는 요청인지. fetch · Ajax · 저장 요청은 상태 코드를 그대로 받는다 */
	public static boolean isPageNavigation(HttpServletRequest request) {
		String method = request.getMethod();
		String accept = request.getHeader("Accept");
		return ("GET".equals(method) || "HEAD".equals(method))
				&& accept != null && accept.contains("text/html")
				&& request.getHeader("X-Requested-With") == null;
	}

	/** 로그인 뒤 지금 보던 화면으로 돌아오는 로그인 주소 (컨텍스트 경로 제외) */
	public static String loginPath(HttpServletRequest request) {
		String path = request.getRequestURI().substring(request.getContextPath().length());
		if (request.getQueryString() != null) path += "?" + request.getQueryString();
		return "/auth/login?back=" + URLEncoder.encode(path, StandardCharsets.UTF_8);
	}
}
