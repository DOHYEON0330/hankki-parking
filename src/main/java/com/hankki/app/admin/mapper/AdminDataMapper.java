package com.hankki.app.admin.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.hankki.app.admin.model.AdminDataSourceDto;

@Mapper
public interface AdminDataMapper {

	List<AdminDataSourceDto> findSources();

}
