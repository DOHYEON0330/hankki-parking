package com.hankki.app.parking.mapper;

import java.util.List;
import com.hankki.app.parking.model.ParkingSpaceStatusRequest;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.hankki.app.parking.model.ParkingSpaceStatusDto;
import com.hankki.app.parking.model.ParkingStatusDto;

@Mapper
public interface ParkingStatusMapper {
	String lockParking(@Param("memberId") String memberId, @Param("parkingId") String parkingId);

	List<java.util.Map<String, Object>> hourlyOccupancy(String parkingId);

	List<java.util.Map<String, Object>> dailyOccupancy(String parkingId);

	java.util.Map<String, Object> todayUpdates(String parkingId);

	Integer registeredCapacity(String parkingId);

	ParkingStatusDto latest(String parkingId);

	List<ParkingSpaceStatusDto> currentSpaces(@Param("parkingId") String parkingId);

	int insertStatus(ParkingStatusDto status);

	int updateStatus(ParkingStatusDto status);

	int insertSpace(@Param("space") ParkingSpaceStatusRequest space, @Param("memberId") String memberId);

	int updateSpace(@Param("id") String id, @Param("space") ParkingSpaceStatusRequest space,
			@Param("memberId") String memberId);

	int insertLog(@Param("parkingId") String parkingId, @Param("total") int total, @Param("available") int available,
			@Param("occupied") int occupied, @Param("unavailable") int unavailable,
			@Param("rate") java.math.BigDecimal rate);
}
