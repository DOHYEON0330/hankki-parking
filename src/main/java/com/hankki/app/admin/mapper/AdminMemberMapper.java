package com.hankki.app.admin.mapper;

import java.util.List;

import com.hankki.app.admin.model.AdminMemberDto;

public interface AdminMemberMapper {

	List<AdminMemberDto> findList();
	
}
