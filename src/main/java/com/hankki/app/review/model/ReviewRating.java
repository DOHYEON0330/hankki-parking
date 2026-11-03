package com.hankki.app.review.model;

import java.math.BigDecimal;
import lombok.Data;

/** Null average means no visible reviews; never manufacture a zero-star score. */
@Data
public class ReviewRating {
    private long reviewCount;
    private BigDecimal averageScore;
}
