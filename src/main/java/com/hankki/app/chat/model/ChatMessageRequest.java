package com.hankki.app.chat.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChatMessageRequest {
    private String messageType;
    private String crowdLevel;     // 제보: LOW, MEDIUM, HIGH
    private Integer waitMinutes;   // 제보: 식당 대기시간(분)
    private String seat;           // 제보: 주차장 자리 여부 YES, NO
    private String content;
    private String requestKey;
    private Double latitude;
    private Double longitude;
    private Long gpsTimestamp;    // 브라우저 GPS 측정 시각(epoch milliseconds)
}
