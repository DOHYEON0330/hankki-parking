package com.hankki.app.chat.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChatReportSummaryDto {    // 최근 20분 현장 제보 집계 (F-20-01)
    private Integer memberCount;       // 제보한 회원 수
    private Integer lowCount;          // 여유
    private Integer mediumCount;       // 보통
    private Integer highCount;         // 혼잡
    private String crowdLevel;         // 대표값. 제보가 없으면 null
    private String lastReportTime;     // 마지막 제보 시각
}
