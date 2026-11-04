package com.hankki.app.chat.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChatReportSummaryDto {
    private Integer memberCount;
    private Integer lowCount;
    private Integer mediumCount;
    private Integer highCount;
    private String crowdLevel;
    private String lastReportTime;
}
