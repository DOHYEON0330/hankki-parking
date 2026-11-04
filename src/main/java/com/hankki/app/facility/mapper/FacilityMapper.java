package com.hankki.app.facility.mapper;

import java.util.List;

import com.hankki.app.facility.model.FacilityDto;

@org.apache.ibatis.annotations.Mapper
public interface FacilityMapper {

	String test();
	List<FacilityDto> findFacilities();	// 지도와 목록에 보여 줄 시설

}
