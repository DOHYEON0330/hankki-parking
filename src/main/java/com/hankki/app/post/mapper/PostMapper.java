package com.hankki.app.post.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.hankki.app.post.model.PostDto;

public interface PostMapper {
    Long nextPostId();
    int insertPost(@Param("post") PostDto post, @Param("loginId") String loginId);
    List<PostDto> findVisiblePosts();
    PostDto findVisiblePost(@Param("postId") Long postId);
    int increaseViewCount(@Param("postId") Long postId);
}
