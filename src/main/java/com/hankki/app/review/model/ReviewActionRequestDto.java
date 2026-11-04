package com.hankki.app.review.model;

import java.sql.Timestamp;
import lombok.Data;

@Data
public class ReviewActionRequestDto {
    private Long reviewRequestId;
    private Long reviewId;
    private Long businessManagerId;
    private String facilityName;
    private String requester;
    private String requestType;
    private String processStatus;
    private String reason;
    private String resultNote;
    private Timestamp createdAt;
    private Timestamp processedAt;
    private Timestamp updatedAt;
    private String usableFlag;
    private Long createdBy;
    private Long updatedBy;
    public String getRevision() {
        return com.hankki.app.common.Revision.of(reviewRequestId,reviewId,businessManagerId,requestType,processStatus,
            reason,resultNote,processedAt,createdAt,updatedAt,usableFlag,createdBy,updatedBy);
    }
    public Long getId() { return reviewRequestId; }
    public String getState() { return "PENDING".equals(processStatus) ? "PENDING" : "PROCESSED"; }
    public String getStateLabel() { return processStatus; }
    public String getTypeLabel() { return requestType; }
    public String getReviewExcerpt() { return "원문은 상세에서 확인"; }
}
