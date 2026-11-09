package com.hankki.app.parking.model;

import java.math.BigDecimal;
import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DrawingSaveRequest {
    private String drawingId;
    private String clientKey;
    private String floorName;
    private Integer floorOrder;
    private String drawingName;
    private BigDecimal width;
    private BigDecimal height;

    private List<DrawingGroupSaveRequest> groups; //층에 포함된 그룹 목록

    // 그룹에 속하지 않은 단독 요소
    private List<DrawingElementDto> elements;
    
    //삭제할 요소
    private List<String> deletedGroupIds = new java.util.ArrayList<>();
    private List<String> deletedElementIds = new java.util.ArrayList<>();
}
