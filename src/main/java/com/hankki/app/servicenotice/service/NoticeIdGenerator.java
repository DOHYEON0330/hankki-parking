package com.hankki.app.servicenotice.service;

@FunctionalInterface
public interface NoticeIdGenerator {
    long nextId();

    /** Explicitly supplied team adapters are ready by construction; configured adapters override this. */
    default boolean isConfigured() { return true; }
}
