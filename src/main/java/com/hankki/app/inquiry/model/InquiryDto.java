package com.hankki.app.inquiry.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InquiryDto {
    private Long inquiryId;
    private Long memberId;
    private String inquiryType;
    private String title;
    private String content;
    private String publicFlag;
    private String nickname;
    private String ownerLoginId;
    private String createdAt;
    private String answerStatus;
    private SuggestionReplyDto officialReply;
}
