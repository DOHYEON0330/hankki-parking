package com.hankki.app.business.mapper;

import java.util.HashMap;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.hankki.app.business.model.FacilityViewPathCountDto;
import com.hankki.app.facility.model.FacilityDto;
import com.hankki.app.review.model.ReviewRating;
@Mapper
public interface BusinessMapper {

	FacilityDto getManagedParkingDetail(String facilityId);

	FacilityViewPathCountDto getViewPathCount(HashMap<String, String> viewPathMap);

	ReviewRating getReviewRating(String facilityId);

	int updateManagedFacility(@Param("memberId") Long memberId, @Param("facilityId") Long facilityId,
			@Param("facilityName") String facilityName, @Param("address") String address, @Param("phone") String phone);

	int updateManagedParkingDetail(@Param("memberId") Long memberId, @Param("facilityId") Long facilityId,
			@Param("feeText") String feeText, @Param("guideText") String guideText,
			@Param("freeFlag") String freeFlag, @Param("largeCarFlag") String largeCarFlag);

	int updateManagedFacilityPhoto(@Param("memberId") Long memberId, @Param("facilityId") Long facilityId,
			@Param("fileName") String fileName, @Param("filePath") String filePath);

}
