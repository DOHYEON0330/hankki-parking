package com.hankki.app.restaurant.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.hankki.app.common.mapper.UploadedImageMapper;
import com.hankki.app.common.service.ImageFileStorage;

@Service
public class RestaurantPhotoStorageService extends ImageFileStorage {	// 식당 대표 사진 · 메뉴 사진을 공유 DB(tblUploadedImage)에 저장한다 (F-26-03)

	public static final String PREFIX = "/uploads/restaurants/";

	public RestaurantPhotoStorageService(UploadedImageMapper imageMapper,
			@Value("${hankki.restaurant-upload-dir:${HANKKI_UPLOAD_DIR:${user.home}/hankki-uploads}/restaurants}") String directory) {
		super(imageMapper, directory, PREFIX, "식당 사진");
	}

}
