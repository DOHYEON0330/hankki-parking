package com.hankki.app.post.service;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.stereotype.Service;

import com.hankki.app.post.mapper.UserPostMapper;
import com.hankki.app.post.model.PostWriteRequest;
import com.hankki.app.post.model.UserPostDto;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserPostService {	// 이용자 커뮤니티 (관리자 숨김 처리는 PostService가 맡는다)

	private final UserPostMapper userPostMapper;

	public static String postTypeOf(String boardType) {	// 주소 값을 DB 값으로 바꾼다
		return "share".equals(boardType) ? "SHARE" : "QUESTION";
	}

	public Long createPost(Long memberId, PostWriteRequest request) {	// 저장한 글 번호를 돌려준다
		String title = request.getTitle() == null ? "" : request.getTitle().trim();
		String content = request.getContent() == null ? "" : request.getContent().trim();

		if (title.isEmpty()) throw new IllegalArgumentException("제목을 입력해 주세요.");
		if (title.getBytes(StandardCharsets.UTF_8).length > 200) throw new IllegalArgumentException("제목이 너무 길어요. 한글은 66자까지 쓸 수 있어요.");	// DB 칸이 200바이트
		if (content.isEmpty()) throw new IllegalArgumentException("본문을 입력해 주세요.");
		if (content.length() > 5000) throw new IllegalArgumentException("본문은 5,000자까지 쓸 수 있어요.");	// F-27-02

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

	public List<UserPostDto> findVisiblePosts(String boardType) {
		return userPostMapper.findVisiblePosts(postTypeOf(boardType));
	}

	public UserPostDto findVisiblePost(Long postId) {
		return userPostMapper.findVisiblePost(postId);
	}

	public int increaseViewCount(Long postId) {
		return userPostMapper.increaseViewCount(postId);
	}

}
