package com.hankki.app.admin.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.hankki.app.admin.model.AdminBusinessApplicationDto;
import com.hankki.app.admin.model.AdminBusinessManagerDto;
import com.hankki.app.admin.model.AdminBusinessManagerSearchRequest;
import com.hankki.app.admin.model.AdminBusinessReviewRequest;
import com.hankki.app.admin.model.AdminBusinessSearchRequest;

@Mapper
public interface AdminBusinessMapper {

	List<AdminBusinessApplicationDto> findList(AdminBusinessSearchRequest search);
	
	AdminBusinessApplicationDto findById(Long applicationId);
	
	int reject(AdminBusinessReviewRequest request);
	
	List<AdminBusinessManagerDto> findManagerList(AdminBusinessManagerSearchRequest search);
	
}
