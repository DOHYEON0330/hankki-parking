package com.hankki.app.servicenotice.service;

import java.security.SecureRandom;

/** Optional schema-free proposal. Disabled until the team explicitly selects this mode. */
public class ConfiguredNoticeIdGenerator implements NoticeIdGenerator {
    private final String mode;
    private final SecureRandom random = new SecureRandom();
    public ConfiguredNoticeIdGenerator(String mode) { this.mode = mode; }
    @Override public boolean isConfigured() { return "RANDOM_LONG".equals(mode); }
    @Override public long nextId() {
        if (!isConfigured()) {
            throw new NoticeProblem(503, "자료 번호 생성 방식이 확정되지 않았습니다. DB 담당자와 번호 생성 계약을 연결해 주세요.");
        }
        long id;
        do { id = random.nextLong() & Long.MAX_VALUE; } while (id == 0);
        return id;
    }
}
