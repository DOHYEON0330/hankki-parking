package com.hankki.app.facility.mapper;

import java.util.List;
import com.hankki.app.facility.model.FacilityDto;

public interface FacilityMapper {
    List<FacilityDto> findDemoFacilities();
}