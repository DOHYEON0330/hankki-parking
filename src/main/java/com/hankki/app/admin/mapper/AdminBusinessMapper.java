package com.hankki.app.admin.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.hankki.app.admin.model.AdminBusinessApplicationDto;
import com.hankki.app.admin.model.AdminBusinessStatsDto;
import com.hankki.app.admin.model.AdminBusinessManagerDto;
import com.hankki.app.admin.model.AdminBusinessManagerSearchRequest;
import com.hankki.app.admin.model.AdminBusinessReviewRequest;
import com.hankki.app.admin.model.AdminBusinessSearchRequest;

@Mapper
public interface AdminBusinessMapper {

	AdminBusinessStatsDto findStats();

	AdminBusinessManagerDto findManagerById(Long businessManagerId);

	List<AdminBusinessApplicationDto> findList(AdminBusinessSearchRequest search);

	long countList(AdminBusinessSearchRequest search);

	AdminBusinessApplicationDto findById(Long applicationId);

	// Stable lock order for both approval and revocation: facility -> applicant -> application.
	Long lockFacility(@Param("id") Long facilityId);
	Long lockApplicant(@Param("id") Long memberId);
	Long lockApplication(@Param("id") Long applicationId);

	int reject(AdminBusinessReviewRequest request);

	List<AdminBusinessManagerDto> findManagerList(AdminBusinessManagerSearchRequest search);

	//승인 (F-03-02): 신청 상태 → 역할 추가 → 담당 시설 연결. Service에서 한 트랜잭션으로 묶음
	int approve(@Param("applicationId") Long applicationId, @Param("reviewNote") String reviewNote,
				@Param("adminMemberId") Long adminMemberId);

	int insertAuth(@Param("memberId") Long memberId, @Param("roleId") int roleId);

	int insertManager(@Param("facilityId") Long facilityId, @Param("memberId") Long memberId,
					  @Param("adminMemberId") Long adminMemberId);

	//권한 회수 (F-03-03): 연결 사용 안 함 → 업체 역할 삭제 → 신청에 회수 기록. 한 트랜잭션
	int revokeManager(@Param("facilityId") Long facilityId, @Param("memberId") Long memberId,
					  @Param("adminMemberId") Long adminMemberId);

	int deleteBusinessAuth(@Param("memberId") Long memberId);

	int revoke(@Param("applicationId") Long applicationId, @Param("revokedReason") String revokedReason,
			   @Param("adminMemberId") Long adminMemberId);

}
