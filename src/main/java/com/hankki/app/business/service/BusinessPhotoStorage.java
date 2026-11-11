package com.hankki.app.business.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.hankki.app.common.service.ImageFileStorage;

@Service
public class BusinessPhotoStorage extends ImageFileStorage {

	public BusinessPhotoStorage(
			@Value("${hankki.facility-upload-dir:${user.home}/hankki-uploads/facilities}") String directory) {
		super(directory, "/business/parking/photo/", "대표 사진");
	}

	@Override
	protected String storedFileName(String extension) {
		String day = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
		return day + "_" + UUID.randomUUID().toString().replace("-", "") + extension;
	}

	@Override
	protected boolean readableName(String fileName) {
		return fileName.matches("(\\d{8}_)?[0-9a-f]{32}\\.(jpg|png)");
	}

}
