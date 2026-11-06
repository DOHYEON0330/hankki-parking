package com.hankki.app.admin.service;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hankki.app.admin.mapper.AdminMemberMapper;
import com.hankki.app.admin.model.AdminMemberBlockRequest;
import com.hankki.app.admin.model.AdminMemberDto;
import com.hankki.app.admin.model.AdminMemberSearchRequest;
import com.hankki.app.admin.model.AdminMemberStatsDto;
import com.hankki.app.admin.support.AdminRoles;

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

		AdminMemberDto target = aMapper.findById(request.getMemberId());
		if (isServiceAdmin(target)) {
			throw new IllegalArgumentException("서비스 관리자는 차단할 수 없습니다.");
		}

		request.setBlockReason(reason.trim());
		
		return aMapper.block(request) == 1;
		
	}
	
	public boolean unblock(AdminMemberBlockRequest request) {

		return aMapper.unblock(request) == 1;
	}

	//선택한 회원 일괄 차단. 본인과 처리할 수 없는 회원은 건너뛰고 바뀐 건수를 돌려준다
	@Transactional(rollbackFor = Exception.class)
	public int blockBatch(List<Long> memberIds, String reason, Long adminMemberId) {

		checkBatch(memberIds);

		int changed = 0;
		for (Long memberId : memberIds) {
			if (memberId.equals(adminMemberId) || isServiceAdmin(aMapper.findById(memberId))) {
				continue;
			}
			AdminMemberBlockRequest request = new AdminMemberBlockRequest();
			request.setMemberId(memberId);
			request.setBlockReason(reason);
			request.setAdminMemberId(adminMemberId);
			if (block(request)) {
				changed++;
			}
		}
		return changed;
	}

	//선택한 회원 일괄 해제. 차단 상태가 아닌 회원은 건너뛴다
	@Transactional(rollbackFor = Exception.class)
	public int unblockBatch(List<Long> memberIds, Long adminMemberId) {

		checkBatch(memberIds);

		int changed = 0;
		for (Long memberId : memberIds) {
			AdminMemberBlockRequest request = new AdminMemberBlockRequest();
			request.setMemberId(memberId);
			request.setAdminMemberId(adminMemberId);
			if (unblock(request)) {
				changed++;
			}
		}
		return changed;
	}

	private boolean isServiceAdmin(AdminMemberDto member) {

		return member != null && member.getRoleId() != null && member.getRoleId() == AdminRoles.SERVICE_ADMIN;
	}

	private void checkBatch(List<Long> memberIds) {

		if (memberIds == null || memberIds.isEmpty()) {
			throw new IllegalArgumentException("회원을 선택해 주세요.");
		}
		if (memberIds.size() > 100) {
			throw new IllegalArgumentException("한 번에 100건까지 처리할 수 있습니다.");
		}
	}

}
