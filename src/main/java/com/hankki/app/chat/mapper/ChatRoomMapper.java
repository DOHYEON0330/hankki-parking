package com.hankki.app.chat.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.hankki.app.chat.model.ChatRoomDto;

@Mapper
public interface ChatRoomMapper {
    ChatRoomDto findRoomByFacilityId(@Param("facilityId") Long facilityId);
    ChatRoomDto findRoomById(@Param("roomId") Long roomId);
}