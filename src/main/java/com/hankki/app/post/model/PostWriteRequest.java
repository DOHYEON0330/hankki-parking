package com.hankki.app.post.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PostWriteRequest {
    private String postType = "QUESTION";
    private String title;
    private String content;
}
