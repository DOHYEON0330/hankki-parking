package com.hankki.app.servicenotice.service;

public class NoticeProblem extends RuntimeException {
    private final int status;
    public NoticeProblem(int status, String message) { super(message); this.status = status; }
    public int getStatus() { return status; }
}
