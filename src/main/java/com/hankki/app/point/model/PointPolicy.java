package com.hankki.app.point.model;

import com.hankki.app.common.Revision;
import java.math.BigDecimal;
import java.sql.Timestamp;
import lombok.Data;

@Data
public class PointPolicy {
    private Long policyId, rewardTypeId, createdBy, updatedBy;
    private String rewardType, limitPeriod, usableFlag;
    private BigDecimal pointAmount, limitAmount;
    private Timestamp startAt, createdAt, updatedAt;
    public String getRevision() {
        return Revision.of(policyId, rewardTypeId, pointAmount, limitAmount, limitPeriod,
            usableFlag, startAt, createdAt, updatedAt, createdBy, updatedBy);
    }
}
