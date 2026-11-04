package com.hankki.app.post.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PostDto {
    private Long postId;
    private Long memberId;
    private String postType;
    private String title;
    private String content;
    private String nickname;
    private Long viewCount;
    private Long commentCount;
    private String createdAt;
}
