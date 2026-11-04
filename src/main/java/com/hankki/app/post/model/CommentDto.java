package com.hankki.app.post.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommentDto {
    private Long commentId;
    private Long postId;
    private Long memberId;
    private String nickname;
    private String content;
    private String createdAt;
}
