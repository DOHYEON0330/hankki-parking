package com.hankki.app.point.model;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class PointMember {
    private Long memberId;
    private String loginId, nickname, usableFlag, blockedFlag, withdrawnFlag;
    private BigDecimal pointBalance, transactionSum;
    public boolean isBalanceConsistent() { return pointBalance != null && transactionSum != null && pointBalance.compareTo(transactionSum)==0; }
    public String getDisplayName() { return "Y".equals(withdrawnFlag) ? "탈퇴 회원" : nickname; }
}
