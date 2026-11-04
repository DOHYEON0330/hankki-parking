package com.hankki.app.member.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.hankki.app.member.model.MemberActivitySummaryDto;
import com.hankki.app.member.model.MemberBusinessApplicationDto;
import com.hankki.app.member.model.MemberPointSummaryDto;
import com.hankki.app.member.model.MemberPointTransactionDto;

public interface MyPageMapper {
    MemberActivitySummaryDto findActivitySummary(@Param("memberId") Long memberId);
    MemberPointSummaryDto findPointSummary(@Param("memberId") Long memberId);
    List<MemberPointTransactionDto> findPointTransactions(@Param("memberId") Long memberId);
    List<MemberBusinessApplicationDto> findBusinessApplications(@Param("memberId") Long memberId);
}