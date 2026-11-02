package com.hankki.app.servicenotice.service;

@FunctionalInterface
public interface NoticeIdGenerator {
    long nextId();
}
