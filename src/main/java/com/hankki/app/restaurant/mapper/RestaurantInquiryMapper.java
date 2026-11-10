package com.hankki.app.restaurant.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.hankki.app.restaurant.model.RestaurantInquiryDto;

@Mapper
public interface RestaurantInquiryMapper {

	/** 내가 쓴 건의 최근 limit개 (지운 건의 제외). 등록 · 수정 · 삭제는 팀 건의게시판(UserInquiryService)이 맡는다 */
	List<RestaurantInquiryDto> findMine(@Param("memberId") Long memberId, @Param("limit") int limit);

}
