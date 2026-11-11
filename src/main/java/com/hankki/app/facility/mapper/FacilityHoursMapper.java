package com.hankki.app.facility.mapper;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.hankki.app.facility.model.FacilityDto;
import com.hankki.app.facility.model.FacilityHoursEditRequest.Schedule;

@Mapper
public interface FacilityHoursMapper {
    List<FacilityDto> managedFacilities(String memberId);
    String lockFacility(@Param("facilityId") String facilityId, @Param("memberId") String memberId);
    List<Schedule> days(String facilityId);
    List<Schedule> exceptions(String facilityId);
    int saveDay(@Param("facilityId") String facilityId, @Param("memberId") String memberId, @Param("row") Schedule row);
    int hideExceptions(@Param("facilityId") String facilityId, @Param("memberId") String memberId);
    int saveException(@Param("facilityId") String facilityId, @Param("memberId") String memberId, @Param("row") Schedule row);
}
