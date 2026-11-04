package com.hankki.app.point.model;

import java.math.BigDecimal;
import java.util.*;
import lombok.Data;

@Data
public class PointPolicyForm {
    private String pointAmount, limitAmount, usableFlag, revision;
    public Map<String,String> validate() {
        Map<String,String> errors=new LinkedHashMap<>();
        if (!integer(pointAmount)) errors.put("pointAmount","지급량은 0 이상의 19자리 이하 정수로 입력해 주세요.");
        if (!integer(limitAmount)) errors.put("limitAmount","지급 한도는 0 이상의 19자리 이하 정수로 입력해 주세요.");
        if (!Set.of("Y","N").contains(usableFlag == null ? "" : usableFlag)) errors.put("usableFlag","사용 상태를 선택해 주세요.");
        return errors;
    }
    private static boolean integer(String value) { return value != null && value.matches("(?:0|[1-9][0-9]{0,18})"); }
    public BigDecimal getPointValue() { return new BigDecimal(pointAmount); }
    public BigDecimal getLimitValue() { return new BigDecimal(limitAmount); }
    public static PointPolicyForm from(PointPolicy policy) {
        PointPolicyForm f=new PointPolicyForm();
        f.setPointAmount(policy.getPointAmount().toPlainString()); f.setLimitAmount(policy.getLimitAmount().toPlainString());
        f.setUsableFlag(policy.getUsableFlag()); f.setRevision(policy.getRevision()); return f;
    }
}
