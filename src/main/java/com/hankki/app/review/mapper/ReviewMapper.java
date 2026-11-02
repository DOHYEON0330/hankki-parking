package com.hankki.app.review.mapper;

import com.hankki.app.common.model.AdminPageQuery;
import com.hankki.app.review.model.*;
import java.util.List;
import org.apache.ibatis.annotations.*;

@Mapper
public interface ReviewMapper {
    ReviewSummary summary();
    long count(@Param("query") AdminPageQuery query);
    List<ReviewDto> search(@Param("query") AdminPageQuery query);
    ReviewDto find(long id);
    long countRequests(@Param("query") AdminPageQuery query);
    List<ReviewActionRequestDto> searchRequests(@Param("query") AdminPageQuery query);
    ReviewActionRequestDto findRequest(long id);
}
