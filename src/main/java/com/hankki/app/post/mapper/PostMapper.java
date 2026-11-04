package com.hankki.app.post.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.hankki.app.post.model.PostDto;
import com.hankki.app.post.model.CommentDto;

public interface PostMapper {
    Long nextPostId();
    int insertPost(@Param("post") PostDto post, @Param("loginId") String loginId);
    List<PostDto> findVisiblePosts();
    PostDto findVisiblePost(@Param("postId") Long postId);
    int increaseViewCount(@Param("postId") Long postId);
    Long nextCommentId();
    int insertComment(@Param("comment") CommentDto comment, @Param("loginId") String loginId);
    List<CommentDto> findVisibleComments(@Param("postId") Long postId);
}
