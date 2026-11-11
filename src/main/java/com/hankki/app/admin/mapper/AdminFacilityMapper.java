package com.hankki.app.admin.mapper;

import java.math.BigDecimal;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.hankki.app.admin.model.AdminFacilityDto;
import com.hankki.app.admin.model.AdminFacilityHoursDto;
import com.hankki.app.admin.model.AdminFacilityOperationRequest;
import com.hankki.app.admin.model.AdminFacilitySearchRequest;
import com.hankki.app.admin.model.AdminFacilityServiceDto;
import com.hankki.app.admin.model.AdminFacilityStatsDto;
import com.hankki.app.admin.model.AdminFacilityUpdateRequest;
import com.hankki.app.admin.model.AdminFacilityUsableRequest;

@Mapper
public interface AdminFacilityMapper {

	List<AdminFacilityDto> findList(AdminFacilitySearchRequest search);

	long countList(AdminFacilitySearchRequest search);

	AdminFacilityStatsDto findStats();

	List<String> findDistricts(String facilityType);

	AdminFacilityDto findById(Long facilityId);

	List<AdminFacilityHoursDto> findHours(Long facilityId);

	List<AdminFacilityServiceDto> findServices(Long facilityId);

	int updateUsable(AdminFacilityUsableRequest request);

	int updateInfo(@Param("request") AdminFacilityUpdateRequest request,
			@Param("latitude") BigDecimal latitude, @Param("longitude") BigDecimal longitude);

	int updateOperation(AdminFacilityOperationRequest request);

}
