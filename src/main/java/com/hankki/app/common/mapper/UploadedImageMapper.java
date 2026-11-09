package com.hankki.app.common.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.hankki.app.common.model.UploadedImageDto;

@Mapper
public interface UploadedImageMapper {

	int insertImage(UploadedImageDto image);					// 사진을 저장하고, 저장된 줄 수를 돌려준다
	UploadedImageDto findImage(@Param("filePath") String filePath);	// 없으면 null을 돌려준다
	int deleteImage(@Param("filePath") String filePath);		// 지운 줄 수를 돌려준다

}
