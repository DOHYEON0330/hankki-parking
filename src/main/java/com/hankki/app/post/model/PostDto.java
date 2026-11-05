package com.hankki.app.post.model;

import com.hankki.app.common.Revision;
import java.sql.Timestamp;
import lombok.Data;

@Data
public class PostDto {
    private Long postId;
    private Long commentId;
    private Long parentCommentId;
    private String postType;
    private String title;
    private String content;
    private String author;
    private Long createdBy;
    private long commentCount;
    private String hiddenFlag;
    private String hiddenReason;
    private Timestamp hiddenAt;
    private String usableFlag;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    private Long updatedBy;
    public Long getId() { return commentId == null ? postId : commentId; }
    public String getRevision() { return Revision.of(postId, commentId, parentCommentId, postType, content, title, usableFlag, hiddenFlag, hiddenReason, hiddenAt, updatedAt, updatedBy); }
    public String getState() { return !"Y".equals(usableFlag) ? "INACTIVE" : "Y".equals(hiddenFlag) ? "HIDDEN" : "VISIBLE"; }
    public String getStateLabel() { return "INACTIVE".equals(getState()) ? "사용 중지" : "HIDDEN".equals(getState()) ? "숨김" : "노출"; }
}
