package com.hankki.app.inquiry.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InquiryWriteRequest {
    private String inquiryType = "SERVICE";
    private String title;
    private String content;
    private String publicFlag = "Y";
}
