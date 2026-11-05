package com.hankki.app.admin.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.hankki.app.admin.mapper.AdminDataMapper;
import com.hankki.app.admin.model.AdminDataSourceDto;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminDataService {

	private final AdminDataMapper dataMapper;

	public List<AdminDataSourceDto> findSources() {

		return dataMapper.findSources();
	}

}
