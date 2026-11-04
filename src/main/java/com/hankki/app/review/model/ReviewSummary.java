package com.hankki.app.review.model;

import lombok.Data;

@Data
public class ReviewSummary {
    private long total;
    private long community;
    private long pending;
    private long hidden;
}
