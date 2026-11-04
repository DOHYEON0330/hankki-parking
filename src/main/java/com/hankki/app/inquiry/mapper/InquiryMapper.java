package com.hankki.app.inquiry.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.hankki.app.inquiry.model.InquiryDto;
import com.hankki.app.inquiry.model.SuggestionReplyDto;

public interface InquiryMapper {
    Long nextInquiryId();
    int insertInquiry(@Param("inquiry") InquiryDto inquiry, @Param("loginId") String loginId);
    List<InquiryDto> findVisibleInquiries(@Param("loginId") String loginId);
    InquiryDto findVisibleInquiry(@Param("inquiryId") Long inquiryId,
                                  @Param("loginId") String loginId);
    SuggestionReplyDto findLatestReply(@Param("inquiryId") Long inquiryId);
}
