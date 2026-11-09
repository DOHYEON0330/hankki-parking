package com.hankki.app.parking.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import com.hankki.app.parking.model.DrawingGroupSaveRequest;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.hankki.app.parking.mapper.ParkingMapper;
import com.hankki.app.parking.model.DrawingElementDto;
import com.hankki.app.parking.model.DrawingGroupDto;
import com.hankki.app.parking.model.DrawingSaveRequest;
import com.hankki.app.parking.model.ElementTypeDto;
import com.hankki.app.parking.model.ParkingDetailDto;
import com.hankki.app.parking.model.ParkingDrawingDto;
import com.hankki.app.parking.model.ParkingDrawingSaveRequest;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ParkingService {

	private final ParkingMapper pmapper;

	public List<ParkingDrawingDto> getDrawing(String facilityId) {
		
		return pmapper.getDrawing(facilityId);
	}

	public List<ElementTypeDto> getElementType() {
		
		return pmapper.getElementType();
	}

	public List<DrawingGroupDto> getGroupList(String drawingId) {
		
	    return pmapper.getGroupList(drawingId);
	}

	public List<DrawingElementDto> getDrawingElement(String drawingId) {
		
	    return pmapper.getDrawingElement(drawingId);
	}

	public ParkingDetailDto getParkingDetail(String facilityId) {
		
		return pmapper.getParkingDetail(facilityId);
	}

	
	@Transactional
	public void saveDrawing(String loginId, ParkingDrawingSaveRequest request) {
	    
		String parkingId = request.getParkingId();
		
		List<String> deletedDrawingIds = request.getDeletedDrawingIds();
	    List<DrawingSaveRequest> drawings = request.getDrawings();
	

	    // 빈 배열은 정상. 마지막 층을 삭제하면 drawings는 []가 됨.
	    if (parkingId == null || deletedDrawingIds == null || drawings == null) {
	        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "주차장 번호와 도면 목록이 필요합니다.");
	    }
	    
	 // 로그인한 회원이 관리하는 주차장인지 확인하고 저장이 끝날 때까지 잠금
	    String managedParkingId = pmapper.lockManagedParking(loginId, parkingId);

	    if (managedParkingId == null) {
	        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "이 주차장의 도면을 수정할 권한이 없습니다.");
	    }

	    // 현재 DB에서 이 주차장에 속하는 활성 도면 번호
	    Set<String> existingIds = new HashSet<>(pmapper.getActiveDrawingIds(parkingId));

	    // 삭제·수정 목록을 통틀어 같은 도면이 두 번 들어오는지도 검사
	    Set<String> requestedIds = new HashSet<>();

	    for (String drawingId : deletedDrawingIds) {
	    	validateExistingDrawing(drawingId, existingIds, requestedIds);
	    }

	    for (DrawingSaveRequest drawing : drawings) {
	        if (drawing == null || drawing.getFloorName() == null
	                || drawing.getFloorName().trim().isEmpty()
	                || drawing.getWidth() == null || drawing.getWidth().signum() <= 0
	                || drawing.getHeight() == null || drawing.getHeight().signum() <= 0) {
	            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "층 이름과 도면 크기를 확인해주세요.");
	        }

	        // 신규 도면은 drawingId가 null이므로 기존 ID 검사를 건너뜀
	        if (drawing.getDrawingId() != null) {
	            validateExistingDrawing(drawing.getDrawingId(), existingIds, requestedIds);
	        }
	        
	    }

	    // 1. 사용자가 삭제한 기존 층만 비활성화
	    for (String drawingId : deletedDrawingIds) {
	        checkChangedRow(pmapper.disableDrawing(parkingId, drawingId));
	    }

	    // 2. 남은 층을 신규 또는 기존으로 나누어 저장
	    for (DrawingSaveRequest drawing : drawings) {
	        if (drawing.getDrawingId() == null) {
	            checkChangedRow(pmapper.insertDrawing(parkingId, drawing));
	        } else {
	            checkChangedRow(pmapper.updateDrawing(parkingId, drawing));
	        }

	        String drawingId = drawing.getDrawingId();
	        
	     // 단독 요소 또는 그룹에서 개별적으로 삭제한 주차면
	        for (String elementId : drawing.getDeletedElementIds()) {
	            checkChangedRow(pmapper.disableElement(drawingId, elementId));
	        }

	        // 그룹 전체 삭제: 남아 있는 소속 요소부터 비활성화
	        for (String groupId : drawing.getDeletedGroupIds()) {
	            pmapper.disableGroupElements(drawingId, groupId);
	            checkChangedRow(pmapper.disableGroup(drawingId, groupId));
	        }
	        
            if (drawing.getGroups() != null) {
                for (DrawingGroupSaveRequest group : drawing.getGroups()) {
                    if (group.getDrawingGroupId() == null) {
                        checkChangedRow(pmapper.insertGroup(drawingId, group));
                    } else {
                        checkChangedRow(pmapper.updateGroup(drawingId, group));
                    }
                    saveElements(drawingId, group.getDrawingGroupId(), group.getElements());
                }
            }
            saveElements(drawingId, null, drawing.getElements());
	    }
	    
	
	}
	
	
	private void saveElements(String drawingId, String groupId, List<DrawingElementDto> elements) {
        if (elements == null) return;
        for (DrawingElementDto element : elements) {
            element.setDrawingId(drawingId);
            element.setDrawingGroupId(groupId);
            if (element.getElementId() == null) {
                checkChangedRow(pmapper.insertElement(element));
            } else {
                checkChangedRow(pmapper.updateElement(element));
            }
        }
    }

    private void validateExistingDrawing(
	        String drawingId, Set<String> existingIds, Set<String> requestedIds) {

	    if (!existingIds.contains(drawingId)) {
	        throw new ResponseStatusException(
	                HttpStatus.CONFLICT, "현재 주차장에서 수정할 수 없는 도면입니다.");
	    }

	    if (!requestedIds.add(drawingId)) {
	        throw new ResponseStatusException(
	                HttpStatus.BAD_REQUEST, "동일한 도면이 요청에 중복되어 있습니다.");
	    }
	}

	private void checkChangedRow(int changedRows) {
	    if (changedRows != 1) {
	        throw new ResponseStatusException(
	                HttpStatus.CONFLICT, "도면 상태가 변경되었습니다. 다시 조회해주세요.");
	    }
	}
}
