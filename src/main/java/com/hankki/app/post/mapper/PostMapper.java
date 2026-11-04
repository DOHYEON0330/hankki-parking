package com.hankki.app.post.mapper;

import com.hankki.app.common.model.AdminPageQuery;
import com.hankki.app.post.model.PostDto;
import java.util.List;
import org.apache.ibatis.annotations.*;

@Mapper
public interface PostMapper {
    long count(@Param("query") AdminPageQuery query, @Param("comments") boolean comments);
    List<PostDto> search(@Param("query") AdminPageQuery query, @Param("comments") boolean comments);
    PostDto find(@Param("id") long id, @Param("comments") boolean comments);
    PostDto lock(@Param("id") long id, @Param("comments") boolean comments);
    int visibility(@Param("row") PostDto row, @Param("comments") boolean comments, @Param("actor") long actor,
                   @Param("hidden") String hidden, @Param("reason") String reason);
}
