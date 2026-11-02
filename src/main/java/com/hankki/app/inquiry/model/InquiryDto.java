package com.hankki.app.inquiry.model;

import com.hankki.app.common.Revision;
import java.sql.Timestamp;
import lombok.Data;

@Data
public class InquiryDto {
    private Long inquiryId;
    private String author;
    private String title;
    private String content;
    private String publicFlag;
    private String usableFlag;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    private Long updatedBy;
    private int answered;
    public String getRevision() { return Revision.of(inquiryId, title, content, publicFlag, usableFlag, updatedAt, updatedBy); }
}
