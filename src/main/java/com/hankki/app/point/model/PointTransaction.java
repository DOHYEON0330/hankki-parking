package com.hankki.app.point.model;

import com.hankki.app.common.Revision;
import java.math.BigDecimal;
import java.sql.Timestamp;
import lombok.Data;

@Data
public class PointTransaction {
    private Long transactionId, memberId, originalTransactionId, policyId, sourceId, createdBy, cancellationId;
    private String transactionType, sourceType, rewardType, requestKey, cancelReason, usableFlag;
    private String loginId, nickname, withdrawnFlag;
    private BigDecimal pointAmount, balanceAfter;
    private Timestamp processedAt;
    public String getRevision() {
        return Revision.of(transactionId, memberId, originalTransactionId, policyId, transactionType,
            pointAmount, balanceAfter, sourceType, rewardType, sourceId, requestKey, cancelReason, usableFlag, processedAt, createdBy);
    }
    public String getDisplayName() { return "Y".equals(withdrawnFlag) ? "탈퇴 회원" : nickname; }
}
