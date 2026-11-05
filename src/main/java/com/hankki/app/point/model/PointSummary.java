package com.hankki.app.point.model;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class PointSummary {
    private BigDecimal totalBalance, totalIncreases, totalDecreases;
    private long negativeMembers;
}
