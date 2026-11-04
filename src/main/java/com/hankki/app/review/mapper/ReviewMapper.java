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
    ReviewDto lockReview(long id);
    ReviewActionRequestDto lockRequest(long id);
    ReviewRequestOwner lockRequestOwner(long id);
    ReviewRating visibleRating(@Param("facilityId") long facilityId);
    ReviewDto findVisible(long id);
    int visibility(@Param("row") ReviewDto row, @Param("actor") long actor, @Param("hidden") String hidden, @Param("reason") String reason);
    int processRequest(@Param("id") long id, @Param("status") String status, @Param("note") String note, @Param("actor") long actor);
}
