package com.hankki.app.parking.mapper;

import java.util.List;
import com.hankki.app.parking.model.DrawingGroupSaveRequest;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.hankki.app.parking.model.DrawingElementDto;
import com.hankki.app.parking.model.DrawingGroupDto;
import com.hankki.app.parking.model.DrawingSaveRequest;
import com.hankki.app.parking.model.ElementTypeDto;
import com.hankki.app.parking.model.ParkingDetailDto;
import com.hankki.app.parking.model.ParkingDrawingDto;
import com.hankki.app.parking.model.ParkingDrawingSaveRequest;

@Mapper
public interface ParkingMapper {

	List<ParkingDrawingDto> getDrawing(String facilityId);

	List<ElementTypeDto> getElementType();

	List<DrawingGroupDto> getGroupList(String drawingId);

	List<DrawingElementDto> getDrawingElement(String drawingId);

	ParkingDetailDto getParkingDetail(String facilityId);

	Integer saveDrawing(ParkingDrawingSaveRequest request);

	String lockManagedParking(
	        @Param("loginId") String loginId,
	        @Param("parkingId") String parkingId);

	List<String> getActiveDrawingIds(String parkingId);

	int disableDrawing(
	        @Param("parkingId") String parkingId,
	        @Param("drawingId") String drawingId);

	int insertDrawing(
	        @Param("parkingId") String parkingId,
	        @Param("drawing") DrawingSaveRequest drawing);

	int updateDrawing(
	        @Param("parkingId") String parkingId,
	        @Param("drawing") DrawingSaveRequest drawing);

    int insertGroup(@Param("drawingId") String drawingId, @Param("group") DrawingGroupSaveRequest group);
    
    int updateGroup(@Param("drawingId") String drawingId, @Param("group") DrawingGroupSaveRequest group);
    
    int insertElement(DrawingElementDto element);
    
    int updateElement(DrawingElementDto element);
    
    int disableElement(
            @Param("drawingId") String drawingId,
            @Param("elementId") String elementId);

    int disableGroupElements(
            @Param("drawingId") String drawingId,
            @Param("groupId") String groupId);

    int disableGroup(
            @Param("drawingId") String drawingId,
            @Param("groupId") String groupId);
}
