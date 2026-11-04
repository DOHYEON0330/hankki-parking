package com.hankki.app.servicenotice;

import com.hankki.app.admin.security.*;
import com.hankki.app.servicenotice.service.NoticeProblem;
import java.lang.reflect.Proxy;
import java.util.*;
import javax.servlet.http.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AdminNoticeSecurityTest {
    @Test void unsetSessionContractIsUnavailable() {
        Fixture f = new Fixture();
        assertEquals(503, assertThrows(NoticeProblem.class, () -> new ConfiguredSessionIdentity(null).memberId(f.request)).getStatus());
    }
    @Test void acceptsOnlyAgreedServerLongAndIgnoresRequestIdentity() {
        Fixture f = new Fixture(); ConfiguredSessionIdentity identity = new ConfiguredSessionIdentity("TEST_ONLY_MEMBER");
        f.parameters.put("TEST_ONLY_MEMBER", "7");
        assertEquals(401, assertThrows(NoticeProblem.class, () -> identity.memberId(f.request)).getStatus());
        f.sessionValues.put("TEST_ONLY_MEMBER", "7");
        assertEquals(401, assertThrows(NoticeProblem.class, () -> identity.memberId(f.request)).getStatus());
        f.sessionValues.put("TEST_ONLY_MEMBER", 7L); assertEquals(7L, identity.memberId(f.request));
    }
    @Test void csrfIsSessionBoundAndRequiredForPost() {
        Fixture f = new Fixture(); f.sessionValues.put("TEST_ONLY_MEMBER", 7L);
        AdminNoticeInterceptor guard = new AdminNoticeInterceptor(new ConfiguredSessionIdentity("TEST_ONLY_MEMBER"),id->{});
        assertTrue(guard.preHandle(f.request, f.response, new Object()));
        String token = (String) f.attributes.get("csrfToken"); assertNotNull(token);
        assertEquals("no-store", f.headers.get("Cache-Control"));
        f.method = "POST";
        assertEquals(403, assertThrows(NoticeProblem.class, () -> guard.preHandle(f.request, f.response, new Object())).getStatus());
        f.parameters.put("_csrf", "wrong");
        assertThrows(NoticeProblem.class, () -> guard.preHandle(f.request, f.response, new Object()));
        f.parameters.put("_csrf", token); assertTrue(guard.preHandle(f.request, f.response, new Object()));
        Fixture another = new Fixture(); another.sessionValues.put("TEST_ONLY_MEMBER", 7L);
        another.method = "POST"; another.parameters.put("_csrf", token);
        assertThrows(NoticeProblem.class, () -> guard.preHandle(another.request, another.response, new Object()));
    }
    static class Fixture {
        String method = "GET";
        Map<String,Object> attributes = new HashMap<>(), sessionValues = new HashMap<>();
        Map<String,String> parameters = new HashMap<>(), headers = new HashMap<>();
        HttpSession session = proxy(HttpSession.class, (p,m,a) -> {
            if (m.getName().equals("getAttribute")) return sessionValues.get(a[0]);
            if (m.getName().equals("setAttribute")) sessionValues.put((String)a[0], a[1]);
            return null;
        });
        HttpServletRequest request = proxy(HttpServletRequest.class, (p,m,a) -> {
            switch(m.getName()) {
                case "getSession": return session;
                case "getMethod": return method;
                case "getParameter": return parameters.get(a[0]);
                case "getAttribute": return attributes.get(a[0]);
                case "setAttribute": attributes.put((String)a[0], a[1]); return null;
                default: return null;
            }
        });
        HttpServletResponse response = proxy(HttpServletResponse.class, (p,m,a) -> {
            if (m.getName().equals("setHeader")) headers.put((String)a[0], (String)a[1]);
            return null;
        });
    }
    @SuppressWarnings("unchecked") static <T> T proxy(Class<T> type, java.lang.reflect.InvocationHandler handler) {
        return (T) Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, handler);
    }
}
