package com.hankki.app.review.model;

import java.sql.Timestamp;
import lombok.Data;

@Data
public class ReviewDto {
    private Long reviewId;
    private Long facilityId;
    private String facilityName;
    private String author;
    private int score;
    private String content;
    private String hiddenFlag;
    private String usableFlag;
    private String hiddenReason;
    private Timestamp hiddenAt;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    public Long getId() { return reviewId; }
    public String getState() { return !"Y".equals(usableFlag) ? "INACTIVE" : "Y".equals(hiddenFlag) ? "HIDDEN" : "VISIBLE"; }
    public String getStateLabel() { return "INACTIVE".equals(getState()) ? "사용 중지" : "HIDDEN".equals(getState()) ? "숨김" : "노출"; }
    public String getStars() { return "★".repeat(Math.max(0, Math.min(5, score))); }
    public String getOffStars() { return "★".repeat(5-Math.max(0, Math.min(5, score))); }
    public String getExcerpt() { return content; }
}
