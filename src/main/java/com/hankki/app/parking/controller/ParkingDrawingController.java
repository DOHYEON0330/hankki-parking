package com.hankki.app.parking.controller;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.hankki.app.parking.model.DrawingElementDto;
import com.hankki.app.parking.model.DrawingGroupDto;
import com.hankki.app.parking.model.ParkingDetailDto;
import com.hankki.app.parking.model.ParkingDrawingDto;
import com.hankki.app.parking.model.ParkingSpaceStatusDto;
import com.hankki.app.parking.model.ParkingStatusDto;
import com.hankki.app.parking.service.ParkingService;
import com.hankki.app.parking.service.ParkingStatusService;

import lombok.RequiredArgsConstructor;

/** Supplies the selected parking facility's drawing fragment to the map detail pane. */
@Controller
@RequiredArgsConstructor
public class ParkingDrawingController {

    private final ParkingService parkingService;
    private final ParkingStatusService parkingStatusService;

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

        Map<String, String> spaceStatusByElementId = new LinkedHashMap<>();
        long statusValidUntilMillis = 0L;
        ParkingDetailDto parking = parkingService.getParkingDetail(facilityId);
        if (parking != null && parking.getParkingId() != null) {
            ParkingStatusDto latest = parkingStatusService.latest(parking.getParkingId());
            if (latest != null && "SPACE".equals(latest.getInputMode())
                    && latest.getValidUntil() != null
                    && latest.getValidUntil().getTime() > System.currentTimeMillis()) {
                for (ParkingSpaceStatusDto status : parkingStatusService.currentSpaces(parking.getParkingId()).values()) {
                    spaceStatusByElementId.put(status.getElementId(), status.getSpaceStatus());
                }
                statusValidUntilMillis = latest.getValidUntil().getTime();
            }
        }
        model.addAttribute("spaceStatusByElementId", spaceStatusByElementId.isEmpty()
                ? Collections.emptyMap() : spaceStatusByElementId);
        model.addAttribute("statusValidUntilMillis", statusValidUntilMillis);
        return "parking/fragment/drawing-viewer";
    }
}