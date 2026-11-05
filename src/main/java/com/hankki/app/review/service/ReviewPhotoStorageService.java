package com.hankki.app.review.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.hankki.app.common.service.ImageFileStorage;

@Service
public class ReviewPhotoStorageService extends ImageFileStorage {

    public ReviewPhotoStorageService(
            @Value("${hankki.review-upload-dir:${user.home}/hankki-uploads/reviews}") String directory) {
        super(directory, "/uploads/reviews/", "리뷰 사진");
    }
}
