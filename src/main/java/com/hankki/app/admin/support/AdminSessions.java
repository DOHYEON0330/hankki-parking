package com.hankki.app.admin.support;

import javax.servlet.http.HttpSession;

//로그인한 관리자 번호 꺼내기
//팀 규칙(2026-11-04): 로그인하면 세션의 memberId(Long)에 회원 번호를 저장함
//로그인 기능이 아직 없거나 로그인하지 않았으면 null → 처리자(updated_by)를 비워 둠
public final class AdminSessions {

	public static final String MEMBER_ID = com.hankki.app.auth.model.AuthDto.SESSION_MEMBER_ID;

	private AdminSessions() {
	}

	public static Long memberId(HttpSession session) {

		if (session == null) {
			return null;
		}

		Object value = session.getAttribute(MEMBER_ID);

		return value instanceof Long ? (Long) value : null;
	}

}
