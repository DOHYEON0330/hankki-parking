package com.hankki.app.inquiry.mapper;

import com.hankki.app.common.model.AdminPageQuery;
import com.hankki.app.inquiry.model.*;
import java.util.List;
import org.apache.ibatis.annotations.*;

@Mapper
public interface InquiryMapper {
    long nextReplyId();
    InquirySummary summary(@Param("type") String type);
    long count(@Param("query") AdminPageQuery query, @Param("type") String type);
    List<InquiryDto> search(@Param("query") AdminPageQuery query, @Param("type") String type);
    InquiryDto find(@Param("id") long id, @Param("type") String type);
    InquiryDto lock(@Param("id") long id, @Param("type") String type);
    List<SuggestionReplyDto> replies(long id);
    int insertReply(@Param("row") SuggestionReplyDto row, @Param("actor") long actor);
}
