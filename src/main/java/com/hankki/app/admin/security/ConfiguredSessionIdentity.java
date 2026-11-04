package com.hankki.app.admin.security;

import com.hankki.app.servicenotice.service.NoticeProblem;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

/** No default session attribute, fallback user, request parameter or role assumption. */
public class ConfiguredSessionIdentity implements AdminSessionIdentity {
    private final String attribute;
    public ConfiguredSessionIdentity(String attribute) { this.attribute = attribute; }
    @Override public long memberId(HttpServletRequest request) {
        if (attribute == null || attribute.isBlank()) {
            throw new NoticeProblem(503, "로그인 세션 연동 계약이 설정되지 않았습니다. 로그인 담당자와 연동 후 이용해 주세요.");
        }
        HttpSession session = request.getSession(false);
        Object value = session == null ? null : AdminSessionAccess.get(session, attribute);
        // Deliberately accepts an agreed server-side Long only; do not deserialize user input.
        if (!(value instanceof Long) || (Long) value <= 0) {
            throw new NoticeProblem(401, "로그인이 필요합니다. 로그인 모듈에서 인증을 완료해 주세요.");
        }
        return (Long) value;
    }
}
