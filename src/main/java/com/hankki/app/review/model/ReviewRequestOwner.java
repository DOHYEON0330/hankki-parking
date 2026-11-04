package com.hankki.app.review.model;

import lombok.Data;

@Data
public class ReviewRequestOwner {
    private Long businessManagerId;
    private Long facilityId;
    private String usableFlag;
}
