package com.hankki.app.post.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.hankki.app.post.mapper.PostMapper;
import com.hankki.app.post.model.CommentDto;
import com.hankki.app.post.model.PostDto;
import com.hankki.app.post.model.PostWriteRequest;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PostService {
    private final PostMapper postMapper;

    public Long createPost(String loginId, PostWriteRequest request) {
        if (loginId == null || loginId.trim().isEmpty()) {
            throw new IllegalArgumentException("로그인 후 게시글을 작성할 수 있습니다.");
        }
        String type = request.getPostType() == null ? "" : request.getPostType().trim();
        if (!"QUESTION".equals(type) && !"SHARE".equals(type)) {
            throw new IllegalArgumentException("게시글 종류를 선택해 주세요.");
        }
        String title = request.getTitle() == null ? "" : request.getTitle().trim();
        String content = request.getContent() == null ? "" : request.getContent().trim();
        if (title.isEmpty() || title.length() > 200) {
            throw new IllegalArgumentException("제목은 1자 이상 200자 이하로 입력해 주세요.");
        }
        if (content.isEmpty() || content.length() > 4000) {
            throw new IllegalArgumentException("내용은 1자 이상 4,000자 이하로 입력해 주세요.");
        }

        PostDto post = new PostDto();
        post.setPostId(postMapper.nextPostId());
        post.setPostType(type);
        post.setTitle(title);
        post.setContent(content);
        if (postMapper.insertPost(post, loginId) != 1) {
            throw new IllegalStateException("회원 정보를 확인할 수 없어 게시글을 저장하지 못했습니다.");
        }
        return post.getPostId();
    }

    public List<PostDto> findVisiblePosts() {
        return postMapper.findVisiblePosts();
    }

    public PostDto findVisiblePost(Long postId) {
        return postMapper.findVisiblePost(postId);
    }

    public int increaseViewCount(Long postId) {
        return postMapper.increaseViewCount(postId);
    }

    public void createComment(String loginId, Long postId, String content) {
        if (loginId == null || loginId.trim().isEmpty()) {
            throw new IllegalArgumentException("로그인 후 댓글을 작성할 수 있습니다.");
        }
        if (postId == null || postMapper.findVisiblePost(postId) == null) {
            throw new IllegalArgumentException("게시글을 찾을 수 없습니다.");
        }

        String normalizedContent = content == null ? "" : content.trim();
        if (normalizedContent.isEmpty() || normalizedContent.length() > 1000) {
            throw new IllegalArgumentException("댓글은 1자 이상 1,000자 이하로 입력해 주세요.");
        }

        CommentDto comment = new CommentDto();
        comment.setCommentId(postMapper.nextCommentId());
        comment.setPostId(postId);
        comment.setContent(normalizedContent);
        if (postMapper.insertComment(comment, loginId) != 1) {
            throw new IllegalStateException("회원 상태를 확인할 수 없어 댓글을 저장하지 못했습니다.");
        }
    }

    public List<CommentDto> findVisibleComments(Long postId) {
        return postMapper.findVisibleComments(postId);
    }
}
