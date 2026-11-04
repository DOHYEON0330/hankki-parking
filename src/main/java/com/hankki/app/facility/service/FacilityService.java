package com.hankki.app.facility.service;

import org.springframework.stereotype.Service;

import com.hankki.app.facility.mapper.FacilityMapper;

import lombok.RequiredArgsConstructor;
import java.util.List;
import com.hankki.app.facility.model.FacilityDto;

@Service
@RequiredArgsConstructor
public class FacilityService {

	private final FacilityMapper fMapper;

	public List<FacilityDto> findDemoFacilities() {
	    return fMapper.findDemoFacilities();
	}
	
}
