package com.hankki.app.parking.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.hankki.app.parking.model.ParkingSpaceStatusDto;
import com.hankki.app.parking.model.ParkingStatusDto;

@Mapper
public interface ParkingStatusMapper {
    String lockParking(@Param("memberId") String memberId, @Param("parkingId") String parkingId);
    Integer registeredCapacity(String parkingId);
    List<String> spaceIds(String parkingId);
    ParkingStatusDto latest(String parkingId);
    List<ParkingSpaceStatusDto> currentSpaces(@Param("parkingId") String parkingId, @Param("statusId") String statusId);
    int insertStatus(ParkingStatusDto status);
    int insertSpace(@Param("status") ParkingStatusDto status, @Param("space") ParkingSpaceStatusDto space);
}
