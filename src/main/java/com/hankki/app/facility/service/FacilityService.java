package com.hankki.app.facility.service;

import org.springframework.stereotype.Service;

import com.hankki.app.facility.mapper.FacilityMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FacilityService {

	private final FacilityMapper fMapper;

	public String test() {
		
		return fMapper.test();
	}
	
}
