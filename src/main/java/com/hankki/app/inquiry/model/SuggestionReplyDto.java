package com.hankki.app.inquiry.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SuggestionReplyDto {
    private Long replyId;
    private Long inquiryId;
    private Long adminMemberId;
    private String content;
    private String createdAt;
    private String adminNickname;
}
