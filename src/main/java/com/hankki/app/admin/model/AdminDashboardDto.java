package com.hankki.app.admin.model;

import lombok.Data;

@Data
public class AdminDashboardDto {
    private long members;
    private long businessAccounts;
    private long todayContents;
    private long facilities;
    private long reviews;
    private long posts;
    private long comments;
    private long pendingRequests;
    private long notices;
    private long pendingApplications;
    private Long waitingSuggestions;
    private long negativeBalances;
    private java.sql.Timestamp generatedAt;
}
