package com.hankki.app.parking.controller;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.hankki.app.parking.model.DrawingElementDto;
import com.hankki.app.parking.model.DrawingGroupDto;
import com.hankki.app.parking.model.ParkingDrawingDto;
import com.hankki.app.parking.service.ParkingService;

import lombok.RequiredArgsConstructor;

/** Supplies the selected parking facility's drawing fragment to the map detail pane. */
@Controller
@RequiredArgsConstructor
public class ParkingDrawingController {

    private final ParkingService parkingService;

    @GetMapping("/parking/facilities/{facilityId}/drawing")
    public String drawing(@PathVariable String facilityId, Model model) {
        List<ParkingDrawingDto> drawings = parkingService.getDrawing(facilityId);
        List<DrawingGroupDto> groups = new ArrayList<>();
        List<DrawingElementDto> elements = new ArrayList<>();

        for (ParkingDrawingDto drawing : drawings) {
            groups.addAll(parkingService.getGroupList(drawing.getDrawingId()));
            elements.addAll(parkingService.getDrawingElement(drawing.getDrawingId()));
        }

        model.addAttribute("drawingDtoList", drawings);
        model.addAttribute("groupDtoList", groups);
        model.addAttribute("elementDtoList", elements);
        model.addAttribute("elementTypeDtoList", parkingService.getElementType());
        // Until live per-space status is connected, the viewer renders every space as unknown.
        model.addAttribute("spaceStatusByElementId", Collections.emptyMap());
        model.addAttribute("statusValidUntilMillis", 0L);
        return "parking/fragment/drawing-viewer";
    }
}
