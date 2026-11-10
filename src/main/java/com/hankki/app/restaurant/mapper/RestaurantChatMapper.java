package com.hankki.app.restaurant.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface RestaurantChatMapper {	// 그룹톡 관리 현황 (대화 목록 · 보내기 · 제보 집계는 그룹톡 기능을 그대로 쓴다)

	int countTodayMessages(@Param("roomId") Long roomId);	// 오늘 0시부터 이 방에 보이는 메시지 수 (숨김 · 삭제 제외)

}
