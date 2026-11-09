package com.hankki.app.post.service;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.stereotype.Service;

import com.hankki.app.common.model.PageResult;
import com.hankki.app.post.mapper.UserPostMapper;
import com.hankki.app.post.model.PostWriteRequest;
import com.hankki.app.post.model.UserCommentDto;
import com.hankki.app.post.model.UserPostDto;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserPostService {	// 이용자 커뮤니티 (관리자 숨김 처리는 PostService가 맡는다)

	private static final int MAX_COMMENT_LENGTH = 1000;		// 댓글 칸은 CLOB이라 글자 수는 화면 기준으로 정한다

	private final UserPostMapper userPostMapper;

	public static String postTypeOf(String boardType) {	// 주소 값을 DB 값으로 바꾼다
		return "share".equals(boardType) ? "SHARE" : "QUESTION";
	}

	private String trim(String value) {
		return value == null ? "" : value.replace("\r\n", "\n").replace('\r', '\n').trim();
	}

	private void checkPost(String title, String content) {	// 글쓰기와 수정이 같은 기준으로 검사한다
		if (title.isEmpty()) throw new IllegalArgumentException("제목을 입력해 주세요.");
		if (title.getBytes(StandardCharsets.UTF_8).length > 200) throw new IllegalArgumentException("제목이 너무 길어요. 한글은 66자까지 쓸 수 있어요.");	// DB 칸이 200바이트
		if (content.isEmpty()) throw new IllegalArgumentException("본문을 입력해 주세요.");
		if (content.length() > 5000) throw new IllegalArgumentException("본문은 5,000자까지 쓸 수 있어요.");	// F-27-02
	}

	private String checkComment(String value) {	// 앞뒤 공백을 지운 내용을 돌려준다
		String content = trim(value);
		if (content.isEmpty()) throw new IllegalArgumentException("댓글 내용을 입력해 주세요.");
		if (content.length() > MAX_COMMENT_LENGTH) throw new IllegalArgumentException("댓글은 1,000자까지 쓸 수 있어요.");
		return content;
	}

	public Long createPost(Long memberId, PostWriteRequest request) {	// 저장한 글 번호를 돌려준다
		String title = trim(request.getTitle());
		String content = trim(request.getContent());
		checkPost(title, content);

		UserPostDto post = new UserPostDto();
		post.setPostId(userPostMapper.nextPostId());
		post.setPostType(postTypeOf(request.getType()));
		post.setTitle(title);
		post.setContent(content);

		if (userPostMapper.insertPost(post, memberId) != 1) {
			throw new IllegalArgumentException("차단되었거나 탈퇴한 계정은 글을 쓸 수 없어요.");
		}
		return post.getPostId();
	}

	public PageResult<UserPostDto> findVisiblePosts(String boardType, int page) {	// 목록 한 쪽을 돌려준다 (F-27-01)
		String postType = postTypeOf(boardType);
		PageResult<UserPostDto> result = new PageResult<>(page, userPostMapper.countVisiblePosts(postType));
		result.setList(userPostMapper.findVisiblePosts(postType, result.getStartRow(), result.getEndRow()));
		return result;
	}

	public UserPostDto findVisiblePost(Long postId) {
		return userPostMapper.findVisiblePost(postId);
	}

	public int increaseViewCount(Long postId) {
		return userPostMapper.increaseViewCount(postId);
	}

	public UserPostDto findEditablePost(Long postId, Long memberId) {	// 지금 고칠 수 있는 본인 글을 돌려준다. 아니면 null
		return userPostMapper.findEditablePost(postId, memberId);
	}

	public boolean updatePost(Long memberId, Long postId, PostWriteRequest request) {	// 고치지 못했으면 false를 돌려준다
		String title = trim(request.getTitle());
		String content = trim(request.getContent());
		checkPost(title, content);

		UserPostDto post = new UserPostDto();
		post.setPostId(postId);
		post.setTitle(title);
		post.setContent(content);
		return userPostMapper.updatePost(post, memberId) == 1;
	}

	public boolean deletePost(Long memberId, Long postId) {	// 지우지 못했으면 false를 돌려준다
		return userPostMapper.deletePost(postId, memberId) == 1;
	}

	public List<UserCommentDto> findComments(Long postId) {
		return userPostMapper.findComments(postId);
	}

	public boolean createComment(Long memberId, Long postId, Long parentCommentId, String content) {	// 저장하지 못했으면 false를 돌려준다
		UserCommentDto comment = new UserCommentDto();
		comment.setContent(checkComment(content));
		comment.setCommentId(userPostMapper.nextCommentId());
		comment.setPostId(postId);
		comment.setParentCommentId(parentCommentId);
		return userPostMapper.insertComment(comment, memberId) == 1;
	}

	public boolean updateComment(Long memberId, Long postId, Long commentId, String content) {	// 고치지 못했으면 false를 돌려준다
		UserCommentDto comment = new UserCommentDto();
		comment.setContent(checkComment(content));
		comment.setCommentId(commentId);
		comment.setPostId(postId);
		return userPostMapper.updateComment(comment, memberId) == 1;
	}

	public boolean deleteComment(Long memberId, Long postId, Long commentId) {	// 지우지 못했으면 false를 돌려준다
		UserCommentDto comment = new UserCommentDto();
		comment.setCommentId(commentId);
		comment.setPostId(postId);
		return userPostMapper.deleteComment(comment, memberId) == 1;
	}

}
