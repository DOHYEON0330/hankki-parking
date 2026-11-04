package com.hankki.app.point.service;

import com.hankki.app.common.OracleVarchar;
import org.springframework.core.env.Environment;

/** Confirmed full grant reversal can create a negative balance; unrelated adjustments remain disabled. */
public final class PointCancellationContract {
    private final String mode, rewardType, cancelType, sourceType;
    public PointCancellationContract(Environment env) {
        this(env.getProperty("ADMIN_POINT_CANCELLATION_MODE"),env.getProperty("ADMIN_POINT_REWARD_TRANSACTION_TYPE"),
            env.getProperty("ADMIN_POINT_CANCEL_TRANSACTION_TYPE"),env.getProperty("ADMIN_POINT_CANCEL_SOURCE_TYPE"));
    }
    public PointCancellationContract(String mode, String rewardType, String cancelType, String sourceType) {
        this.mode=mode; this.rewardType=rewardType; this.cancelType=cancelType; this.sourceType=sourceType;
    }
    public boolean isConfigured() {
        return "GRANT_REVERSAL".equals(mode) && code(rewardType) && code(cancelType) && code(sourceType) && !rewardType.equals(cancelType);
    }
    private static boolean code(String value) { return value != null && !value.isBlank() && value.equals(value.strip()) && OracleVarchar.fitsUtf8Bytes(value,30); }
    public String getRewardType() { return rewardType; }
    public String getCancelType() { return cancelType; }
    public String getSourceType() { return sourceType; }
}
