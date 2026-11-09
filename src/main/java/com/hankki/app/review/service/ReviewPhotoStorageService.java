package com.hankki.app.review.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import com.hankki.app.common.service.ImageFileStorage;

@Service
public class ReviewPhotoStorageService extends ImageFileStorage {

    public ReviewPhotoStorageService(
            @Value("${hankki.review-upload-dir:${HANKKI_UPLOAD_DIR:${user.home}/hankki-uploads}/reviews}") String directory) {
        super(directory, "/uploads/reviews/", "리뷰 사진");
    }

    @Override
    public String store(MultipartFile photo) {
        String path = super.store(photo);
        if (path != null && TransactionSynchronizationManager.isSynchronizationActive()
                && TransactionSynchronizationManager.isActualTransactionActive()) {
            // 메서드가 끝난 뒤 트랜잭션이 롤백돼도 새로 올린 사진은 정리한다.
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCompletion(int status) {
                    if (status == STATUS_ROLLED_BACK) delete(path);
                }
            });
        }
        return path;
    }
}
