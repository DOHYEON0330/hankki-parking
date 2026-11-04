package com.hankki.app.post.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.hankki.app.post.model.UserPostDto;

@Mapper
public interface UserPostMapper {

	Long nextPostId();													// 새 게시글 번호
	int insertPost(@Param("post") UserPostDto post, @Param("memberId") Long memberId);	// 차단, 탈퇴 회원이면 0을 돌려준다
	List<UserPostDto> findVisiblePosts(@Param("postType") String postType);	// 숨기지 않은 글 목록
	UserPostDto findVisiblePost(@Param("postId") Long postId);			// 숨기지 않은 글 하나
	int increaseViewCount(@Param("postId") Long postId);				// 조회 수 증가

}
