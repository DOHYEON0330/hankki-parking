package com.hankki.app.facility.model;

import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class FacilityHoursEditRequest {
    private String facilityId;
    private String revision;
    private List<Schedule> days;
    private List<Schedule> exceptions;

    @Getter @Setter
    public static class Schedule {
        private String dayType;
        private String applyDate;
        private String startTime;
        private String endTime;
        private Integer endDayOffset;
        private String closedFlag;
        private String allDayFlag;
        private String breakStartTime;
        private String breakEndTime;
        private String noticeText;
    }
}
