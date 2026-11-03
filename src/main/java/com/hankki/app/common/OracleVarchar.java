package com.hankki.app.common;

import java.nio.charset.StandardCharsets;

/** For the verified AL32UTF8 VARCHAR2(... BYTE) columns; never truncates input. */
public final class OracleVarchar {
    private OracleVarchar() { }
    public static boolean fitsUtf8Bytes(String value, int limit) {
        return value != null && value.length() <= limit && isValidText(value)
            && value.getBytes(StandardCharsets.UTF_8).length <= limit;
    }
    /** Reject NUL and unmatched UTF-16 surrogates before JDBC can replace or reject them. Also suitable for CLOB text. */
    public static boolean isValidText(String value) {
        if (value == null) return false;
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == 0) return false;
            if (Character.isHighSurrogate(c)) {
                if (++i >= value.length() || !Character.isLowSurrogate(value.charAt(i))) return false;
            } else if (Character.isLowSurrogate(c)) return false;
        }
        return true;
    }
}
