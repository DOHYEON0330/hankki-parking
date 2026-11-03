package com.hankki.app.admin.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.hankki.app.admin.mapper.AdminBusinessMapper;
import com.hankki.app.admin.model.AdminBusinessApplicationDto;
import com.hankki.app.admin.model.AdminBusinessReviewRequest;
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
	
	public boolean reject(AdminBusinessReviewRequest request) {

		String note = request.getReviewNote();

		if (note == null || note.trim().isEmpty()) {
			throw new IllegalArgumentException("반려 사유(판단 메모)를 입력해 주세요.");
		}
		if (note.trim().length() > 1000) {
			throw new IllegalArgumentException("판단 메모는 1000자 이내로 입력해 주세요.");
		}

		request.setReviewNote(note.trim());

		return businessMapper.reject(request) == 1;
	}
	
}
