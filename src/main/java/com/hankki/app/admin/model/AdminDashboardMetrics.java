package com.hankki.app.admin.model;
import java.math.BigDecimal;
import lombok.Data;

/** Facts from stored timestamps/amounts; never labels unknown codes as successful processing. */
@Data
public class AdminDashboardMetrics {
    private long todayMessages;
    private long todayReports;
    private long todayGpsVerified;	// 오늘 제보 중 GPS 150m 확인을 통과한 건수
    private BigDecimal positivePoints;
    private BigDecimal negativePoints;
    private long linkedNegativeTransactions;
}
