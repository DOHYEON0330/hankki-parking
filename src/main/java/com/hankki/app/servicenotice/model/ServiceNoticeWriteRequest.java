package com.hankki.app.servicenotice.model;

import java.util.LinkedHashMap;
import java.util.Map;
import com.hankki.app.common.OracleVarchar;
import lombok.Data;

@Data
public class ServiceNoticeWriteRequest {
    public static final int CONTENT_LIMIT = 10000; // Application limit, not a DDL CLOB limit.
    private String title = "";
    private String content = "";
    private String usableFlag = "N";
    private String revision;
    private String submissionToken;

    public Map<String, String> validate() {
        title = title == null ? "" : title.strip();
        content = content == null ? "" : content.strip();
        Map<String, String> errors = new LinkedHashMap<>();
        if (blank(title) || !OracleVarchar.fitsUtf8Bytes(title, 200)) {
            errors.put("title", "제목은 내용이 있는 1~200바이트로 입력해 주세요. 한글은 글자당 3바이트입니다.");
        }
        if (blank(content) || content.codePointCount(0, content.length()) > CONTENT_LIMIT || invalidUnicode(content)) {
            errors.put("content", "내용은 공백을 제외한 내용이 있는 1~10,000자로 입력해 주세요.");
        }
        if (!"Y".equals(usableFlag) && !"N".equals(usableFlag)) {
            errors.put("usableFlag", "사용 또는 숨김 상태를 선택해 주세요.");
        }
        return errors;
    }

    private static boolean blank(String value) {
        return value.codePoints().allMatch(c -> Character.isWhitespace(c) || Character.isSpaceChar(c));
    }

    private static boolean invalidUnicode(String value) {
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == 0) return true;
            if (Character.isHighSurrogate(c)) {
                if (++i >= value.length() || !Character.isLowSurrogate(value.charAt(i))) return true;
            } else if (Character.isLowSurrogate(c)) return true;
        }
        return false;
    }
}
