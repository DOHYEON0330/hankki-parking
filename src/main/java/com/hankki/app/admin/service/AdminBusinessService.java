package com.hankki.app.admin.service;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hankki.app.admin.mapper.AdminBusinessMapper;
import com.hankki.app.admin.model.AdminBusinessApplicationDto;
import com.hankki.app.admin.model.AdminBusinessStatsDto;
import com.hankki.app.admin.model.AdminBusinessManagerDto;
import com.hankki.app.admin.model.AdminBusinessManagerSearchRequest;
import com.hankki.app.admin.model.AdminBusinessReviewRequest;
import com.hankki.app.admin.model.AdminBusinessRevokeRequest;
import com.hankki.app.admin.model.AdminBusinessSearchRequest;
import com.hankki.app.admin.support.AdminRoles;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminBusinessService {

	private final AdminBusinessMapper businessMapper;
	
	public AdminBusinessStatsDto findStats() {

		return businessMapper.findStats();
	}

	public AdminBusinessManagerDto findManagerById(Long businessManagerId) {

		return businessMapper.findManagerById(businessManagerId);
	}

	public List<AdminBusinessApplicationDto> findList(AdminBusinessSearchRequest search) {

		search.normalizePage();

		return businessMapper.findList(search);
	}

	public long countList(AdminBusinessSearchRequest search) {

		return businessMapper.countList(search);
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

	//업체 신청 승인 (F-03-02)
	//신청 상태 → 업체 역할(tblAuth) → 담당 시설 연결(tblBusinessManager)을 한 트랜잭션으로 처리
	//중간에 하나라도 실패하면(예외) 앞의 변경까지 모두 되돌림
	@Transactional
	public void approve(AdminBusinessReviewRequest request) {

		AdminBusinessApplicationDto dto = lockForDecision(request.getApplicationId());

		List<String> problems = findApproveProblems(dto);
		if (!problems.isEmpty()) {
			throw new IllegalArgumentException(problems.get(0));
		}

		//승인 판단 메모는 선택. 쓰면 반려와 같은 길이 검사
		String note = request.getReviewNote() == null ? null : request.getReviewNote().trim();
		if (note != null && note.isEmpty()) {
			note = null;
		}
		if (note != null && note.getBytes(StandardCharsets.UTF_8).length > 1000) {
			throw new IllegalArgumentException("판단 메모가 너무 깁니다. (한글 약 330자 이내)");
		}

		//검사와 처리 사이에 다른 관리자가 먼저 처리했으면 0건 → 되돌림
		if (businessMapper.approve(dto.getApplicationId(), note, request.getAdminMemberId()) != 1) {
			throw new IllegalStateException("그사이 다른 관리자가 처리한 신청입니다.");
		}
		businessMapper.insertAuth(dto.getMemberId(), AdminRoles.forPlaceType(dto.getPlaceType()));
		businessMapper.insertManager(dto.getFacilityId(), dto.getMemberId(), request.getAdminMemberId());
	}

	//업체 권한 회수 (F-03-03)
	//담당 시설 연결은 지우지 않고 사용 안 함, 업체 역할은 삭제, 신청에는 회수 사유 · 시각을 남김. 한 트랜잭션
	@Transactional
	public void revoke(AdminBusinessRevokeRequest request) {

		String reason = request.getRevokedReason() == null ? "" : request.getRevokedReason().trim();
		if (reason.isEmpty()) {
			throw new IllegalArgumentException("회수 사유를 입력해 주세요.");
		}
		//DB(revoked_reason)가 500 BYTE. 한글 약 160자
		if (reason.getBytes(StandardCharsets.UTF_8).length > 500) {
			throw new IllegalArgumentException("회수 사유가 너무 깁니다. (한글 약 160자 이내)");
		}

		AdminBusinessApplicationDto dto = lockForDecision(request.getApplicationId());
		if (!"APPROVED".equals(dto.getApprovalStatus())) {
			throw new IllegalArgumentException("승인된 신청만 권한을 회수할 수 있습니다.");
		}

		//하나라도 0건이면 데이터가 어긋난 것 → 예외로 모두 되돌림
		if (businessMapper.revokeManager(dto.getFacilityId(), dto.getMemberId(), request.getAdminMemberId()) != 1) {
			throw new IllegalStateException("담당 시설 연결을 찾을 수 없습니다. (이미 회수된 계정)");
		}
		if (businessMapper.deleteBusinessAuth(dto.getMemberId()) != 1) {
			throw new IllegalStateException("업체 역할을 찾을 수 없습니다.");
		}
		if (businessMapper.revoke(dto.getApplicationId(), reason, request.getAdminMemberId()) != 1) {
			throw new IllegalStateException("그사이 다른 관리자가 처리한 신청입니다.");
		}
	}

	private AdminBusinessApplicationDto lockForDecision(Long applicationId) {
		if (applicationId == null || applicationId <= 0) {
			throw new IllegalArgumentException("올바른 신청 번호를 선택해 주세요.");
		}
		// The first read identifies lock targets only; it must never authorize the mutation.
		AdminBusinessApplicationDto observed = businessMapper.findById(applicationId);
		if (observed == null || observed.getFacilityId() == null || observed.getMemberId() == null) {
			throw new IllegalArgumentException("신청을 찾을 수 없습니다.");
		}
		// Shared facility/applicant rows serialize different applications too, not just one request.
		if (businessMapper.lockFacility(observed.getFacilityId()) == null
				|| businessMapper.lockApplicant(observed.getMemberId()) == null
				|| businessMapper.lockApplication(applicationId) == null) {
			throw new IllegalStateException("신청 대상이 변경되었습니다. 다시 조회해 주세요.");
		}
		AdminBusinessApplicationDto current = businessMapper.findById(applicationId);
		if (current == null || !Objects.equals(observed.getFacilityId(), current.getFacilityId())
				|| !Objects.equals(observed.getMemberId(), current.getMemberId())) {
			throw new IllegalStateException("신청 대상이 변경되었습니다. 다시 조회해 주세요.");
		}
		return current;
	}

	//승인할 수 없는 이유 목록 (비어 있으면 승인 가능). F-03-02, 팀 규칙(2026-11-04)
	public List<String> findApproveProblems(AdminBusinessApplicationDto dto) {

		List<String> problems = new ArrayList<>();

		if (!"PENDING".equals(dto.getApprovalStatus())) {
			problems.add("이미 처리된 신청입니다.");
		}
		if (AdminRoles.forPlaceType(dto.getPlaceType()) == null) {
			problems.add("업체 종류를 알 수 없어 줄 역할을 정할 수 없습니다.");
		}
		if ("N".equals(dto.getFacilityUsableFlag())) {
			problems.add("대상 시설이 사용 중지 상태입니다.");
		}
		if ("Y".equals(dto.getWithdrawnFlag())) {
			problems.add("신청자가 탈퇴했습니다.");
		}
		if ("Y".equals(dto.getBlockedFlag())) {
			problems.add("신청자가 차단된 회원입니다.");
		}
		//회원당 역할은 1개(tblAuth.member_id UNIQUE): 이미 업체이거나 관리자면 승인 불가
		if (dto.getMemberRoleId() != null) {
			problems.add("신청자에게 이미 역할이 있습니다. (" + roleName(dto.getMemberRoleId()) + ")");
		}
		if (dto.getFacilityManagerCount() != null && dto.getFacilityManagerCount() > 0) {
			problems.add("대상 시설에 이미 연결된 업체 계정이 있습니다. (" + dto.getFacilityManagerLoginId() + ")");
		}
		if (dto.getMemberFacilityName() != null) {
			problems.add("신청자가 이미 다른 시설을 맡고 있습니다. (" + dto.getMemberFacilityName() + ")");
		}

		return problems;
	}

	private String roleName(Integer roleId) {

		if (roleId == AdminRoles.RESTAURANT) {
			return "음식점 업체";
		}
		if (roleId == AdminRoles.PARKING) {
			return "주차장 업체";
		}
		if (roleId == AdminRoles.SERVICE_ADMIN) {
			return "서비스 관리자";
		}
		return "역할 " + roleId;
	}

	public List<AdminBusinessManagerDto> findManagerList(AdminBusinessManagerSearchRequest search) {

		return businessMapper.findManagerList(search);
	}
	
}
