package com.hankki.app.common;

import com.hankki.app.servicenotice.service.NoticeProblem;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/** Length-prefixed values avoid ambiguous concatenation and DATE second-resolution collisions. */
public final class Revision {
    private Revision() { }
    public static String of(Object... values) {
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(bytes);
            for (Object value : values) {
                if (value == null) { out.writeInt(-1); continue; }
                byte[] encoded = value.toString().getBytes(StandardCharsets.UTF_8);
                out.writeInt(encoded.length); out.write(encoded);
            }
            StringBuilder hash = new StringBuilder();
            for (byte b : MessageDigest.getInstance("SHA-256").digest(bytes.toByteArray())) hash.append(String.format("%02x", b & 255));
            return hash.toString();
        } catch (Exception e) { throw new IllegalStateException("Cannot calculate revision", e); }
    }
    public static void require(String current, String provided) {
        if (provided == null || !MessageDigest.isEqual(current.getBytes(StandardCharsets.US_ASCII), provided.getBytes(StandardCharsets.US_ASCII)))
            throw new NoticeProblem(409, "다른 요청에서 자료가 변경되었습니다. 상세 화면을 다시 열어 주세요.");
    }
}
