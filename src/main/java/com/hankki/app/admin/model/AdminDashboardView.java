package com.hankki.app.admin.model;
import java.util.List;
import lombok.Data;

@Data
public class AdminDashboardView {
    private AdminDashboardDto stats;
    private AdminDashboardMetrics metrics;
    private List<AdminDailyCount> signups;
    private List<AdminBusinessPeriod> businessRows;
    private List<List<AdminReportHour>> reportHeatmap;
    private List<AdminApiSourceSummary> apiSources;
    private List<AdminStaleParking> staleParkings;
    private String businessPeriod;
    private long reportTotal;
}
