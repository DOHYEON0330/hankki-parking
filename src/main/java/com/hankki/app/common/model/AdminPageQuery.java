package com.hankki.app.common.model;

import java.util.Set;
import com.hankki.app.common.OracleVarchar;
import lombok.Data;

@Data
public class AdminPageQuery {
    public static final int SIZE = 10;
    private String q = "";
    private String status = "ALL";
    private int page = 1;
    private String publicFlag = "ALL";
    private Long postId;
    private String period = "";	// 건의 목록의 이번 달 범위. 상단 숫자와 같은 조건으로 본다
    public void normalize(Set<String> statuses) {
        q = q == null ? "" : q.strip();
        status = status == null || status.isEmpty() ? "ALL" : status;
        if (q.codePointCount(0, q.length()) > 100 || !OracleVarchar.isValidText(q))
            throw new IllegalArgumentException("검색어는 100자 이하로 입력해 주세요.");
        if (!statuses.contains(status)) throw new IllegalArgumentException("올바른 상태를 선택해 주세요.");
        page = Math.max(1, page);
        if (postId != null && postId <= 0) throw new IllegalArgumentException("올바른 게시글 번호를 선택해 주세요.");
    }
    public int pages(long total) { return (int) Math.min(Integer.MAX_VALUE, Math.max(1, total / SIZE + (total % SIZE == 0 ? 0 : 1))); }
    public long getOffset() { return (long) (page - 1) * SIZE; }
    public long getEnd() { return getOffset() + SIZE; }
}
