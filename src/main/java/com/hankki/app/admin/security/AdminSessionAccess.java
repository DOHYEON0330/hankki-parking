package com.hankki.app.admin.security;

import com.hankki.app.servicenotice.service.NoticeProblem;
import javax.servlet.http.HttpSession;

/** Session expiration may race with a successful identity read. Never creates a replacement session. */
final class AdminSessionAccess {
    private AdminSessionAccess() { }
    static HttpSession require(HttpSession session) {
        if(session==null)throw expired();return session;
    }
    static Object get(HttpSession session,String attribute) {
        require(session);
        try{return session.getAttribute(attribute);}
        catch(IllegalStateException expired){throw expired();}
    }
    static void set(HttpSession session,String attribute,Object value) {
        require(session);
        try{session.setAttribute(attribute,value);}
        catch(IllegalStateException expired){throw expired();}
    }
    private static NoticeProblem expired() {
        return new NoticeProblem(401,"로그인 정보가 만료되었습니다. 다시 로그인해 주세요.");
    }
}
