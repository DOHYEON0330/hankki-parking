package com.hankki.app.favorite.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.hankki.app.favorite.model.FacilityFavoriteDto;

@Mapper
public interface FacilityFavoriteMapper {
	List<FacilityFavoriteDto> findByMemberId(@Param("memberId") Long memberId);
	List<Long> findFacilityIdsByMemberId(@Param("memberId") Long memberId);
	int insert(@Param("memberId") Long memberId, @Param("facilityId") Long facilityId);
	int delete(@Param("memberId") Long memberId, @Param("facilityId") Long facilityId);
}
