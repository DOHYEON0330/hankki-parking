package com.hankki.app.business.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.hankki.app.common.mapper.UploadedImageMapper;
import com.hankki.app.common.service.ImageFileStorage;

@Service
public class BusinessPhotoStorage extends ImageFileStorage {	// 주차장 대표 사진을 공유 DB(tblUploadedImage)에 저장한다. 담당 업체만 /business/parking/photo/로 본다

	public static final String PREFIX = "/business/parking/photo/";

	public BusinessPhotoStorage(UploadedImageMapper imageMapper,
			@Value("${hankki.facility-upload-dir:${HANKKI_UPLOAD_DIR:${user.home}/hankki-uploads}/facilities}") String directory) {
		super(imageMapper, directory, PREFIX, "대표 사진");
	}

}
