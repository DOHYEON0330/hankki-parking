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
    private long checkFacilities;	// 운영 상태가 영업 중이 아닌 시설 (확인 필요 · 폐업)
    private long parkingValid;		// 마지막 현황이 20분 안인 주차장
    private long parkingExpired;	// 마지막 현황이 20분을 넘긴 주차장
    private long parkingMissing;	// 업체가 연결됐지만 현황을 한 번도 입력하지 않은 주차장
    private java.sql.Timestamp generatedAt;
}
