package com.hankki.app.admin.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.hankki.app.admin.model.AdminMemberBlockHistoryDto;
import com.hankki.app.admin.model.AdminMemberBlockRequest;
import com.hankki.app.admin.model.AdminMemberDto;
import com.hankki.app.admin.model.AdminMemberSearchRequest;
import com.hankki.app.admin.model.AdminMemberStatsDto;

@Mapper 
public interface AdminMemberMapper {

	List<AdminMemberDto> findList(AdminMemberSearchRequest search);

	long countList(AdminMemberSearchRequest search);

	AdminMemberStatsDto findStats();
	
	AdminMemberDto findById(Long memberId);
	
	int block(AdminMemberBlockRequest request);
	
	int unblock(AdminMemberBlockRequest request);
	
	int insertBlockHistory(@Param("memberId") Long memberId, @Param("actionType") String actionType,
			@Param("reason") String reason, @Param("adminMemberId") Long adminMemberId);
	
	List<AdminMemberBlockHistoryDto> findBlockHistory(Long memberId);
	
}
