package com.hankki.app.servicenotice.service;

@FunctionalInterface
public interface NoticeIdGenerator {
    /** A positive identifier from the team's agreed generator; consumers reject zero and negative results. */
    long nextId();

    /** Explicitly supplied team adapters are ready by construction; configured adapters override this. */
    default boolean isConfigured() { return true; }
}
