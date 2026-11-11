package com.hankki.app.member.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MemberPointSummaryDto {
    private Long monthEarned;
    private Long monthUsed;
    private Long monthCanceled;
}