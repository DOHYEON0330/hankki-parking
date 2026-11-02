package com.hankki.app.admin.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.hankki.app.admin.mapper.AdminMemberMapper;
import com.hankki.app.admin.model.AdminMemberBlockRequest;
import com.hankki.app.admin.model.AdminMemberDto;
import com.hankki.app.admin.model.AdminMemberSearchRequest;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminMemberService {

	private final AdminMemberMapper aMapper;
	
	public List<AdminMemberDto> findList(AdminMemberSearchRequest search) {
		
		return aMapper.findList(search);
	}
	
	public AdminMemberDto findById(Long memberId) {
		
		return aMapper.findById(memberId);
	}
	
	public boolean block(AdminMemberBlockRequest request) {
		
		String reason = request.getBlockReason();
		
		if (reason == null || reason.trim().isEmpty()) {
			throw new IllegalArgumentException("차단 사유를 입력해 주세요.");
		}
		if (reason.trim().length() > 500) {
			throw new IllegalArgumentException("차단 사유는 500자 이내로 입력해 주세요.");
		}
		
		request.setBlockReason(reason.trim());
		
		return aMapper.block(request) == 1;
		
	}
	
	public boolean unblock(Long memberId) {
		
		return aMapper.unblock(memberId) == 1;
	}
	
}
