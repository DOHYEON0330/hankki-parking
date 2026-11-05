package com.hankki.app.facility.mapper;

import java.math.BigDecimal;
import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.hankki.app.facility.model.FacilityDto;

@org.apache.ibatis.annotations.Mapper
public interface FacilityMapper {

	String test();
	List<FacilityDto> findMapFacilities(@Param("facilityType") String facilityType,	// 지도 영역이나 검색어에 맞는 시설. 값이 없는 조건은 쓰지 않는다
			@Param("swLat") BigDecimal swLat, @Param("swLng") BigDecimal swLng,
			@Param("neLat") BigDecimal neLat, @Param("neLng") BigDecimal neLng,
			@Param("keywordPatterns") List<String> keywordPatterns, @Param("fetchSize") int fetchSize);
	FacilityDto findMapFacility(@Param("facilityId") Long facilityId);	// 없거나 쓰지 않는 시설이면 null을 돌려준다

}
