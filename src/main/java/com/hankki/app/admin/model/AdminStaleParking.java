package com.hankki.app.admin.model;

import java.sql.Timestamp;

import lombok.Data;

/** 관리자 홈의 "현황 만료가 오래된 주차장" 한 줄. 마지막 현황이 20분을 넘긴 주차장 */
@Data
public class AdminStaleParking {
    private long facilityId;
    private String facilityName;
    private Timestamp statusTime;	// 마지막 현황 시각 (계산 시각, 없으면 확인 시각)
    private long minutesAgo;		// 기준 시각에서 몇 분 전인지. 서비스가 계산한다
    private String agoText;		// 화면에 보일 문구 (예: 3시간 전)
}
