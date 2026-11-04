package com.hankki.app.member.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MemberActivitySummaryDto {
    private Long reviewCount;
    private Long postCount;
    private Long commentCount;
    private Long inquiryCount;
}