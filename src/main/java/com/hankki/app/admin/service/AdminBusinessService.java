package com.hankki.app.admin.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.hankki.app.admin.mapper.AdminBusinessMapper;
import com.hankki.app.admin.model.AdminBusinessApplicationDto;
import com.hankki.app.admin.model.AdminBusinessSearchRequest;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminBusinessService {

	private final AdminBusinessMapper businessMapper;
	
	public List<AdminBusinessApplicationDto> findList(AdminBusinessSearchRequest search) {
		
		return businessMapper.findList(search);
	}
	
	public AdminBusinessApplicationDto findById(Long applicationId) {
		
		return businessMapper.findById(applicationId);
	}
}
