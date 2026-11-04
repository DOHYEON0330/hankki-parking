package com.hankki.app.admin.security;

import javax.servlet.http.HttpServletRequest;

/** Replace only this adapter when the team's login session contract is agreed. */
public interface AdminSessionIdentity {
    long memberId(HttpServletRequest request);
}
