package com.hankki.app.favorite.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.hankki.app.favorite.mapper.FacilityFavoriteMapper;
import com.hankki.app.favorite.model.FacilityFavoriteDto;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FacilityFavoriteService {
	private final FacilityFavoriteMapper mapper;

	public List<FacilityFavoriteDto> findByMemberId(Long memberId) {
		return mapper.findByMemberId(memberId);
	}

	public List<Long> findFacilityIdsByMemberId(Long memberId) {
		return mapper.findFacilityIdsByMemberId(memberId);
	}

	public boolean add(Long memberId, Long facilityId) {
		if (facilityId == null || facilityId <= 0) throw new IllegalArgumentException("시설을 확인해 주세요.");
		return mapper.insert(memberId, facilityId) == 1;
	}

	public boolean remove(Long memberId, Long facilityId) {
		if (facilityId == null || facilityId <= 0) throw new IllegalArgumentException("시설을 확인해 주세요.");
		return mapper.delete(memberId, facilityId) == 1;
	}
}
