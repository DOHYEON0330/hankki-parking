package com.hankki.app.member.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.hankki.app.common.mapper.UploadedImageMapper;
import com.hankki.app.common.service.ImageFileStorage;

@Service
public class ProfileImageStorageService extends ImageFileStorage {

    public ProfileImageStorageService(UploadedImageMapper imageMapper,
            @Value("${hankki.profile-upload-dir:${HANKKI_UPLOAD_DIR:${user.home}/hankki-uploads}/profiles}") String directory) {
        super(imageMapper, directory, "/uploads/profiles/", "프로필 사진");
    }
}
