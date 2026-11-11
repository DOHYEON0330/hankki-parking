package com.hankki.app.common.interceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import com.hankki.app.auth.model.AuthDto;
import com.hankki.app.member.model.MemberDto;
import com.hankki.app.member.service.MemberService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class MemberStatusInterceptor implements HandlerInterceptor {	// 요청마다 회원의 지금 상태를 DB에서 다시 읽는다 (F-01-01)

	private final MemberService memberService;

	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
		if (!(handler instanceof HandlerMethod)) return true;	// CSS, JS 파일과 그룹톡 연결은 컨트롤러를 거치지 않아 확인하지 않는다

		HttpSession session = request.getSession(false);		// 비회원에게 세션을 새로 만들어 주지 않는다
		if (session == null) return true;

		try {
			Long memberId = (Long) session.getAttribute(AuthDto.SESSION_MEMBER_ID);
			if (memberId == null) return true;

			MemberDto member = memberService.findById(memberId);
			if (member == null || "Y".equals(member.getWithdrawnFlag())) {
				session.invalidate();							// 탈퇴 회원의 세션은 로그인하지 않은 상태로 처리한다
			} else {
				session.setAttribute(AuthDto.SESSION_AUTH, AuthDto.from(member));	// 차단, 역할, 닉네임이 바뀌면 다음 요청부터 바로 반영한다
			}
		} catch (IllegalStateException alreadyEnded) {
			// 동시에 온 다른 요청이 세션을 먼저 끝낸 경우다. 로그인하지 않은 상태로 그대로 진행한다
		}
		return true;
	}

}
