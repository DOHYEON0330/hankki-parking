package com.hankki.app.admin.security;

import com.hankki.app.servicenotice.service.NoticeProblem;
import java.io.Serializable;
import java.time.Instant;
import java.util.*;
import java.util.function.LongSupplier;
import javax.servlet.http.HttpSession;

/** Per-session create form replay protection; never replaces authorization or CSRF. */
public final class AdminSubmissionTokens {
    private static final String KEY = AdminSubmissionTokens.class.getName();
    private AdminSubmissionTokens() { }
    private static class Entry implements Serializable {
        private static final long serialVersionUID = 1L;
        final long actor;
        final Instant expires = Instant.now().plusSeconds(1800);
        Long result;
        Entry(long actor) { this.actor = actor; }
    }
    @SuppressWarnings("unchecked")
    private static Map<String,Entry> entries(HttpSession session) {
        Map<String,Entry> entries = (Map<String,Entry>) AdminSessionAccess.get(session, KEY);
        if (entries == null) { entries = new LinkedHashMap<>(); AdminSessionAccess.set(session, KEY, entries); }
        return entries;
    }
    public static String issue(HttpSession session, long actor) {
        AdminSessionAccess.require(session);
        synchronized(session) {
            Map<String,Entry> values = entries(session);
            values.entrySet().removeIf(e -> e.getValue().expires.isBefore(Instant.now()));
            while(values.size() >= 20) values.remove(values.keySet().iterator().next());
            String token = UUID.randomUUID().toString(); values.put(token,new Entry(actor)); return token;
        }
    }
    public static long execute(HttpSession session, long actor, String token, LongSupplier operation) {
        AdminSessionAccess.require(session);
        synchronized(session) {
            Entry entry = entries(session).get(token);
            if (entry == null || entry.actor != actor || entry.expires.isBefore(Instant.now()))
                throw new NoticeProblem(409,"등록 화면이 만료되었습니다. 새 등록 화면을 열어 주세요.");
            if (entry.result == null) entry.result = operation.getAsLong();
            return entry.result;
        }
    }
}
