package com.hankki.app.admin.service;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.stereotype.Service;

import com.hankki.app.admin.mapper.AdminBusinessMapper;
import com.hankki.app.admin.model.AdminBusinessApplicationDto;
import com.hankki.app.admin.model.AdminBusinessManagerDto;
import com.hankki.app.admin.model.AdminBusinessManagerSearchRequest;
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
		//DB(review_note)가 1000 BYTE라서 바이트로 셈. 한글은 1자에 3바이트(약 330자)
		if (note.trim().getBytes(StandardCharsets.UTF_8).length > 1000) {
			throw new IllegalArgumentException("판단 메모가 너무 깁니다. (한글 약 330자 이내)");
		}

		request.setReviewNote(note.trim());

		return businessMapper.reject(request) == 1;
	}
	
	public List<AdminBusinessManagerDto> findManagerList(AdminBusinessManagerSearchRequest search) {

		return businessMapper.findManagerList(search);
	}
	
}
