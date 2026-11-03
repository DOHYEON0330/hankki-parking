package com.hankki.app.servicenotice.model;

import lombok.Data;
import com.hankki.app.common.OracleVarchar;

@Data
public class ServiceNoticeQuery {
    public static final int PAGE_SIZE = 10;
    private String q = "";
    private String status = "ALL";
    private int page = 1;

    public void normalize() {
        q = q == null ? "" : q.strip();
        status = status == null || status.isEmpty() ? "ALL" : status;
        if (q.codePointCount(0, q.length()) > 100 || !OracleVarchar.isValidText(q)) throw new IllegalArgumentException("검색어는 올바른 문자로 100자 이하로 입력해 주세요.");
        if (!"ALL".equals(status) && !"Y".equals(status) && !"N".equals(status)) {
            throw new IllegalArgumentException("올바른 사용 상태를 선택해 주세요.");
        }
        page = Math.max(1, page);
    }
}
