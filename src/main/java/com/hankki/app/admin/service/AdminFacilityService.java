package com.hankki.app.admin.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.hankki.app.admin.mapper.AdminFacilityMapper;
import com.hankki.app.admin.model.AdminFacilityDto;
import com.hankki.app.admin.model.AdminFacilityHoursDto;
import com.hankki.app.admin.model.AdminFacilitySearchRequest;
import com.hankki.app.admin.model.AdminFacilityServiceDto;
import com.hankki.app.admin.model.AdminFacilityStatsDto;
import com.hankki.app.admin.model.AdminFacilityUsableRequest;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminFacilityService {

	private final AdminFacilityMapper facilityMapper;

	public List<AdminFacilityDto> findList(AdminFacilitySearchRequest search) {

		search.normalizePage();

		//탭 값이 없거나 이상하면 맛집 탭
		if (!"PARKING".equals(search.getFacilityType())) {
			search.setFacilityType("RESTAURANT");
		}

		return facilityMapper.findList(search);
	}

	public long countList(AdminFacilitySearchRequest search) {

		return facilityMapper.countList(search);
	}

	public AdminFacilityStatsDto findStats() {

		return facilityMapper.findStats();
	}

	public List<String> findDistricts(String facilityType) {

		return facilityMapper.findDistricts(facilityType);
	}

	public AdminFacilityDto findById(Long facilityId) {

		return facilityMapper.findById(facilityId);
	}

	public List<AdminFacilityHoursDto> findHours(Long facilityId) {

		return facilityMapper.findHours(facilityId);
	}

	public List<AdminFacilityServiceDto> findServices(Long facilityId) {

		return facilityMapper.findServices(facilityId);
	}

	public boolean updateUsable(AdminFacilityUsableRequest request) {

		if (!"Y".equals(request.getUsableFlag()) && !"N".equals(request.getUsableFlag())) {
			throw new IllegalArgumentException("서비스 노출 값이 올바르지 않습니다.");
		}

		return facilityMapper.updateUsable(request) == 1;
	}

}
