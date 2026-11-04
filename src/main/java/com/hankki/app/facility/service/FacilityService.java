package com.hankki.app.facility.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.hankki.app.facility.mapper.FacilityMapper;
import com.hankki.app.facility.model.FacilityDto;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FacilityService {

	private final FacilityMapper fMapper;

	public String test() {
		
		return fMapper.test();
	}

	public List<FacilityDto> findFacilities() {	// 지도와 목록에 보여 줄 시설
		return fMapper.findFacilities();
	}
	
}
