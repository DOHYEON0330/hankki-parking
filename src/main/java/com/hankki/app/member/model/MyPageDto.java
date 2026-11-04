package com.hankki.app.member.model;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MyPageDto {
    private MemberDto member;
    private MemberActivitySummaryDto activity;
    private MemberPointSummaryDto pointSummary;
    private List<MemberPointTransactionDto> pointTransactions;
    private List<MemberBusinessApplicationDto> applications;
}