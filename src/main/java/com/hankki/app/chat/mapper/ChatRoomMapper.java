package com.hankki.app.chat.mapper;

import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.hankki.app.chat.model.ChatRoomDto;

@Mapper
public interface ChatRoomMapper {
    ChatRoomDto findRoomByFacilityId(@Param("facilityId") Long facilityId);
    ChatRoomDto findRoomById(@Param("roomId") Long roomId);
    Long lockFacilityForRoomCreation(@Param("facilityId") Long facilityId);
    Long nextRoomId();
    int insertRoom(@Param("roomId") Long roomId, @Param("facilityId") Long facilityId);
    Map<String, Object> countTodayActivity(@Param("roomId") Long roomId);
}
