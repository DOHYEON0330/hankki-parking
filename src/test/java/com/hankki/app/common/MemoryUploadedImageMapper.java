package com.hankki.app.common;

import com.hankki.app.common.mapper.UploadedImageMapper;
import com.hankki.app.common.model.UploadedImageDto;
import java.util.HashMap;
import java.util.Map;

/** DB 없이 사진 검사와 변환만 시험할 때 쓰는 대역. 실제 SQL은 UploadedImageDatabaseTest가 확인한다. */
class MemoryUploadedImageMapper implements UploadedImageMapper {
    final Map<String, UploadedImageDto> rows = new HashMap<>();

    @Override public int insertImage(UploadedImageDto image) { rows.put(image.getFilePath(), image); return 1; }
    @Override public UploadedImageDto findImage(String filePath) { return rows.get(filePath); }
    @Override public int deleteImage(String filePath) { return rows.remove(filePath) == null ? 0 : 1; }
}
