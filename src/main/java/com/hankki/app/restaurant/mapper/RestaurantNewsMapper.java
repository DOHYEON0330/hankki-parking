package com.hankki.app.restaurant.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.hankki.app.restaurant.model.RestaurantNewsDto;

@Mapper
public interface RestaurantNewsMapper {

	List<RestaurantNewsDto> findNews(@Param("restaurantId") Long restaurantId);	// 공개 중인 소식, 최신순

	RestaurantNewsDto findOne(@Param("restaurantId") Long restaurantId, @Param("newsId") Long newsId);

	int sequenceReady();	// 소식 번호 시퀀스가 공유 DB에 있으면 1

	int insertNews(RestaurantNewsDto news);

	int updateNews(RestaurantNewsDto news);

	int disableNews(@Param("restaurantId") Long restaurantId, @Param("newsId") Long newsId, @Param("memberId") Long memberId);

}
