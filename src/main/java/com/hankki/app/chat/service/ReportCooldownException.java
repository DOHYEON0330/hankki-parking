package com.hankki.app.chat.service;

public class ReportCooldownException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public ReportCooldownException(String message) {
        super(message);
    }
}
