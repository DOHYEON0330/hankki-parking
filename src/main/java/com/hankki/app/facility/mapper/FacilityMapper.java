package com.hankki.app.facility.mapper;

import java.math.BigDecimal;
import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.hankki.app.facility.model.FacilityDto;
import com.hankki.app.facility.model.FacilityOpenAt;
import com.hankki.app.facility.model.MapFacilityFilter;

@org.apache.ibatis.annotations.Mapper
public interface FacilityMapper {

	List<FacilityDto> findMapFacilities(@Param("facilityType") String facilityType,	// 지도 영역이나 검색어에 맞는 시설. 값이 없는 조건은 쓰지 않는다
			@Param("swLat") BigDecimal swLat, @Param("swLng") BigDecimal swLng,
			@Param("neLat") BigDecimal neLat, @Param("neLng") BigDecimal neLng,
			@Param("keywordPatterns") List<String> keywordPatterns, @Param("filter") MapFacilityFilter filter, @Param("openAt") FacilityOpenAt openAt, @Param("fetchSize") int fetchSize);
	List<FacilityDto> findNearFacilities(@Param("facilityType") String facilityType, @Param("lat") BigDecimal lat, @Param("lng") BigDecimal lng,
			@Param("lngMeters") BigDecimal lngMeters, @Param("radius") int radius, @Param("openAt") FacilityOpenAt openAt, @Param("fetchSize") int fetchSize);	// 고른 시설에서 가까운 순
	int countNearFacilities(@Param("facilityType") String facilityType, @Param("lat") BigDecimal lat, @Param("lng") BigDecimal lng,
			@Param("lngMeters") BigDecimal lngMeters, @Param("radius") int radius);
	FacilityDto findMapFacility(@Param("facilityId") Long facilityId, @Param("openAt") FacilityOpenAt openAt);	// 없거나 쓰지 않는 시설이면 null을 돌려준다
	int recordFacilityView(@Param("facilityId") Long facilityId, @Param("viewPath") String viewPath);

}
