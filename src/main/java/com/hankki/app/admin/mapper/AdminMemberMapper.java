package com.hankki.app.admin.mapper;

import java.util.List;

import com.hankki.app.admin.model.AdminMemberBlockRequest;
import com.hankki.app.admin.model.AdminMemberDto;
import com.hankki.app.admin.model.AdminMemberSearchRequest;

public interface AdminMemberMapper {

	List<AdminMemberDto> findList(AdminMemberSearchRequest search);
	
	AdminMemberDto findById(Long memberId);
	
	int block(AdminMemberBlockRequest request);
	
	int unblock(Long memberId);
	
}
