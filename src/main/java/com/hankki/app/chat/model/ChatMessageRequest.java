package com.hankki.app.chat.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChatMessageRequest {
    private String messageType;
    private String reportCode;
    private String crowdLevel;	// 혼잡도 제보: LOW, MEDIUM, HIGH
    private String content;
    private String requestKey;
    private Double latitude;
    private Double longitude;
}
