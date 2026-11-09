package com.hankki.app.parking.model;

import java.math.BigDecimal;
import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DrawingGroupSaveRequest {
    private String drawingGroupId; //저장할 도면 내의 그룹ID
    private String groupName;
    private BigDecimal posX;
    private BigDecimal posY;
    private BigDecimal width;
    private BigDecimal height;
    private BigDecimal angle;

    // 이 그룹에 속한 요소
    private List<DrawingElementDto> elements;
}
