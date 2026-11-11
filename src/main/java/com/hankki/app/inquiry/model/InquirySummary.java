package com.hankki.app.inquiry.model;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class InquirySummary {
    private long waiting;
    private long monthReceived;
    private long monthAnswered;
    private BigDecimal averageHours;
}
