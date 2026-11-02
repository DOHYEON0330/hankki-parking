package com.hankki.app.inquiry.model;

import java.sql.Timestamp;
import lombok.Data;

@Data
public class SuggestionReplyDto {
    private Long replyId;
    private Long inquiryId;
    private Long adminMemberId;
    private String content;
    private Timestamp createdAt;
}
