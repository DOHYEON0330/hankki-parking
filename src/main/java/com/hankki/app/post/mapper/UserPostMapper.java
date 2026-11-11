package com.hankki.app.post.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.hankki.app.post.model.UserCommentDto;
import com.hankki.app.post.model.UserPostDto;

@Mapper
public interface UserPostMapper {

	Long nextPostId();													// 새 게시글 번호
	int insertPost(@Param("post") UserPostDto post, @Param("memberId") Long memberId);	// 차단, 탈퇴 회원이면 0을 돌려준다
	long countVisiblePosts(@Param("postType") String postType);			// 숨기지 않은 글 수
	List<UserPostDto> findVisiblePosts(@Param("postType") String postType, @Param("startRow") int startRow, @Param("endRow") int endRow);	// 숨기지 않은 글 목록의 한 쪽
	UserPostDto findVisiblePost(@Param("postId") Long postId);			// 숨기지 않은 글 하나
	int increaseViewCount(@Param("postId") Long postId);				// 조회 수 증가
	UserPostDto findEditablePost(@Param("postId") Long postId, @Param("memberId") Long memberId);	// 지금 고칠 수 있는 본인 글 (아니면 null)
	int updatePost(@Param("post") UserPostDto post, @Param("memberId") Long memberId);	// 본인 글이 아니거나 차단, 탈퇴 회원이면 0을 돌려준다
	int deletePost(@Param("postId") Long postId, @Param("memberId") Long memberId);		// 본인 글이 아니거나 차단, 탈퇴 회원이면 0을 돌려준다

	Long nextCommentId();												// 새 댓글 번호
	int insertComment(@Param("comment") UserCommentDto comment, @Param("memberId") Long memberId);	// 글이나 부모 댓글이 없거나 차단, 탈퇴 회원이면 0을 돌려준다
	List<UserCommentDto> findComments(@Param("postId") Long postId);	// 댓글과 답글을 화면에 보여 줄 순서로 읽는다
	int updateComment(@Param("comment") UserCommentDto comment, @Param("memberId") Long memberId);	// 본인 댓글이 아니거나 차단, 탈퇴 회원이면 0을 돌려준다
	int deleteComment(@Param("comment") UserCommentDto comment, @Param("memberId") Long memberId);	// 본인 댓글이 아니거나 차단, 탈퇴 회원이면 0을 돌려준다

}
