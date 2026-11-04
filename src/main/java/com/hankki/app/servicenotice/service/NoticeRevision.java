package com.hankki.app.servicenotice.service;

import com.hankki.app.servicenotice.model.ServiceNoticeDto;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/** Detects conflicting edits even when Oracle DATE timestamps have the same second. */
public final class NoticeRevision {
    private NoticeRevision() { }
    public static String of(ServiceNoticeDto notice) {
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            DataOutputStream data = new DataOutputStream(bytes);
            for (Object value : new Object[] {notice.getNoticeId(), notice.getTitle(), notice.getContent(),
                    notice.getUsableFlag(), notice.getUpdatedAt(), notice.getUpdatedBy()}) {
                byte[] text = String.valueOf(value).getBytes(StandardCharsets.UTF_8);
                data.writeInt(text.length);
                data.write(text);
            }
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(bytes.toByteArray());
            StringBuilder result = new StringBuilder();
            for (byte b : hash) result.append(String.format("%02x", b & 255));
            return result.toString();
        } catch (Exception e) { throw new IllegalStateException("Cannot calculate notice revision", e); }
    }
    public static void requireUnchanged(ServiceNoticeDto notice, String revision) {
        if (revision == null || !MessageDigest.isEqual(of(notice).getBytes(StandardCharsets.US_ASCII),
                revision.getBytes(StandardCharsets.US_ASCII))) {
            throw new NoticeProblem(409, "다른 작업에서 공지가 변경되었습니다. 상세 화면을 다시 열고 변경 내용을 확인해 주세요.");
        }
    }
}
