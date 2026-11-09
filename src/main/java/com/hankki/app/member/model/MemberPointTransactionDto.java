package com.hankki.app.member.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MemberPointTransactionDto {
    private Long transactionId;
    private Long originalTransactionId;
    private String processedAt;
    private String transactionType;
    private Long pointAmount;
    private Long balanceAfter;
    private String sourceType;
    private String rewardType;
    private String cancelReason;
    private String targetName;
}