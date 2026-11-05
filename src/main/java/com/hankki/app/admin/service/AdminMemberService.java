package com.hankki.app.admin.service;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.stereotype.Service;

import com.hankki.app.admin.mapper.AdminMemberMapper;
import com.hankki.app.admin.model.AdminMemberBlockRequest;
import com.hankki.app.admin.model.AdminMemberDto;
import com.hankki.app.admin.model.AdminMemberSearchRequest;
import com.hankki.app.admin.model.AdminMemberStatsDto;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminMemberService {

	private final AdminMemberMapper aMapper;
	
	public List<AdminMemberDto> findList(AdminMemberSearchRequest search) {

		search.normalize();

		return aMapper.findList(search);
	}

	public long countList(AdminMemberSearchRequest search) {

		return aMapper.countList(search);
	}

	public AdminMemberStatsDto findStats() {

		return aMapper.findStats();
	}
	
	public AdminMemberDto findById(Long memberId) {

		AdminMemberDto dto = aMapper.findById(memberId);

		if (dto != null && dto.getPhone() != null) {
			dto.setPhone(maskPhone(dto.getPhone()));
		}

		return dto;
	}

	//전화번호 가운데 자리를 *로 가림: 010-1234-5678 → 010-****-5678
	private String maskPhone(String phone) {
		return phone.replaceAll("(\\d{2,3})-?(\\d{3,4})-?(\\d{4})", "$1-****-$3");
	}
	
	public boolean block(AdminMemberBlockRequest request) {
		
		String reason = request.getBlockReason();
		
		if (reason == null || reason.trim().isEmpty()) {
			throw new IllegalArgumentException("차단 사유를 입력해 주세요.");
		}
		//DB(block_reason)가 500 BYTE라서 바이트로 셈. 한글은 1자에 3바이트(약 160자)
		if (reason.trim().getBytes(StandardCharsets.UTF_8).length > 500) {
			throw new IllegalArgumentException("차단 사유가 너무 깁니다. (한글 약 160자 이내)");
		}
		
		//본인을 차단하면 관리자 화면에 다시 들어올 수 없음
		if (request.getMemberId() != null && request.getMemberId().equals(request.getAdminMemberId())) {
			throw new IllegalArgumentException("본인 계정은 차단할 수 없습니다.");
		}

		request.setBlockReason(reason.trim());
		
		return aMapper.block(request) == 1;
		
	}
	
	public boolean unblock(AdminMemberBlockRequest request) {

		return aMapper.unblock(request) == 1;
	}
	
}
