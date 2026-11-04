package com.hankki.app.admin.security;

import com.hankki.app.servicenotice.service.NoticeProblem;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.function.LongConsumer;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

public class AdminNoticeInterceptor implements HandlerInterceptor {
    public static final String MEMBER = AdminNoticeInterceptor.class.getName() + ".member";
    private static final String CSRF = AdminNoticeInterceptor.class.getName() + ".csrf";
    private final AdminSessionIdentity identity;
    private final LongConsumer requireAdmin;
    private final SecureRandom random = new SecureRandom();
    /** Every /admin/** page is closed by default, so a new menu cannot forget the current role check. */
    public AdminNoticeInterceptor(AdminSessionIdentity identity, LongConsumer requireAdmin) { this.identity = identity; this.requireAdmin = requireAdmin; }

    @Override public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        response.setHeader("Cache-Control", "no-store");
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("X-Frame-Options", "DENY");
        long memberId = identity.memberId(request);
        requireAdmin.accept(memberId);
        HttpSession session = AdminSessionAccess.require(request.getSession(false));
        String token;
        synchronized (session) {
            token = (String) AdminSessionAccess.get(session, CSRF);
            if (token == null) {
                byte[] bytes = new byte[32];
                random.nextBytes(bytes);
                token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
                AdminSessionAccess.set(session, CSRF, token);
            }
        }
        if (!"GET".equals(request.getMethod()) && !"HEAD".equals(request.getMethod())) {
            String provided = request.getParameter("_csrf");
            if (provided == null || !MessageDigest.isEqual(token.getBytes(StandardCharsets.UTF_8),
                    provided.getBytes(StandardCharsets.UTF_8))) {
                throw new NoticeProblem(403, "요청 확인 정보가 만료되었거나 올바르지 않습니다. 화면을 새로 열어 주세요.");
            }
        }
        request.setAttribute("csrfToken", token);
        request.setAttribute(MEMBER, memberId);
        request.setAttribute("adminMemberId", memberId);
        return true;
    }
}
