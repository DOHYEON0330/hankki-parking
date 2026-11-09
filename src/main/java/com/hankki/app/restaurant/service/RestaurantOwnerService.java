package com.hankki.app.restaurant.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hankki.app.restaurant.mapper.RestaurantOwnerMapper;
import com.hankki.app.restaurant.model.RestaurantOwnerDto;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RestaurantOwnerService {	// 음식점 업체 화면 공통: 세션의 회원 번호로 담당 식당을 정한다

	private final RestaurantOwnerMapper mapper;

	public RestaurantOwnerDto findOwner(Long memberId) {	// 담당 식당이 없으면 null
		return memberId == null ? null : mapper.findOwner(memberId);
	}

}
