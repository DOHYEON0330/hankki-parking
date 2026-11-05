package com.hankki.app.servicenotice.service;

import java.util.Objects;
import java.util.function.LongSupplier;

/** Uses a typed Mapper for the team's existing sequence; never creates, alters, or resets it. */
public final class SequenceNoticeIdGenerator implements NoticeIdGenerator {
    private final LongSupplier next;
    public SequenceNoticeIdGenerator(LongSupplier next) { this.next=Objects.requireNonNull(next); }
    @Override public long nextId() {
        long id=next.getAsLong();
        if(id<=0)throw new NoticeProblem(503,"자료 번호 발급 연동을 확인해 주세요.");
        return id;
    }
}
