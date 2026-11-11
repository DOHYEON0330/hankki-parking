package com.hankki.app.facility.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hankki.app.facility.mapper.FacilityHoursMapper;
import com.hankki.app.facility.model.FacilityDto;
import com.hankki.app.facility.model.FacilityHoursEditRequest;
import com.hankki.app.facility.model.FacilityHoursEditRequest.Schedule;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class FacilityHoursService {
    private static final Set<String> DAYS = Set.of("MON","TUE","WED","THU","FRI","SAT","SUN","HOLIDAY");
    private final FacilityHoursMapper mapper;
    private final ObjectMapper json = new ObjectMapper();

    public List<FacilityDto> facilities(String memberId) {
        return mapper.managedFacilities(memberId);
    }

    @Transactional
    public FacilityHoursEditRequest load(String memberId, String facilityId) {
        authorize(memberId, facilityId);
        return snapshot(facilityId);
    }

    @Transactional
    public void save(String memberId, FacilityHoursEditRequest request) {
        String id = request.getFacilityId();
        authorize(memberId, id);
        FacilityHoursEditRequest current = snapshot(id);
        if (!current.getRevision().equals(request.getRevision())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "운영시간이 변경됐습니다. 새로고침 후 다시 확인해주세요.");
        }
        FacilityDto facility = facilities(memberId).stream().filter(f -> id.equals(String.valueOf(f.getFacilityId())))
            .findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN));
        boolean restaurant = "RESTAURANT".equals(facility.getFacilityType());
        if (request.getDays() == null || request.getDays().size() != 8 || request.getExceptions() == null
                || request.getExceptions().size() > 366) throw bad("요일과 특별 운영 목록을 확인해주세요.");
        Set<String> seen = new HashSet<>();
        for (Schedule day : request.getDays()) {
            if (day == null || !DAYS.contains(day.getDayType()) || !seen.add(day.getDayType())) {
                throw bad("월요일부터 공휴일까지 8개 구분을 중복 없이 보내주세요.");
            }
            validate(day, restaurant);
        }
        seen.clear();
        for (Schedule row : request.getExceptions()) {
            if (row == null || row.getApplyDate() == null) throw bad("특별 운영 날짜가 필요합니다.");
            try { LocalDate.parse(row.getApplyDate()); }
            catch (RuntimeException invalid) { throw bad("특별 운영 날짜를 확인해주세요."); }
            if (!seen.add(row.getApplyDate())) throw bad("특별 운영 날짜가 중복됐습니다.");
            if (row.getNoticeText() != null && row.getNoticeText().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 500) {
                throw bad("특별 운영 사유는 UTF-8 기준 500바이트 이내로 입력해주세요.");
            }
            if (has(row.getBreakStartTime()) || has(row.getBreakEndTime())) throw bad("특별 운영은 브레이크 타임을 지원하지 않습니다.");
            validate(row, false);
        }
        for (Schedule day : request.getDays()) requireOne(mapper.saveDay(id, memberId, day));
        mapper.hideExceptions(id, memberId);
        for (Schedule row : request.getExceptions()) requireOne(mapper.saveException(id, memberId, row));
    }

    private void authorize(String memberId, String id) {
        if (id == null || !id.matches("[0-9]{1,19}") || mapper.lockFacility(id, memberId) == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "담당 시설만 수정할 수 있습니다.");
        }
    }

    private FacilityHoursEditRequest snapshot(String id) {
        FacilityHoursEditRequest result = new FacilityHoursEditRequest();
        result.setFacilityId(id);
        result.setDays(mapper.days(id));
        result.setExceptions(mapper.exceptions(id));
        result = json.convertValue(result, FacilityHoursEditRequest.class);
        java.util.List<Schedule> fullWeek = new java.util.ArrayList<>();
        for (String code : List.of("MON","TUE","WED","THU","FRI","SAT","SUN","HOLIDAY")) {
            Schedule row = result.getDays().stream().filter(r -> code.equals(r.getDayType())).findFirst().orElse(null);
            if (row == null) {
                row = new Schedule();
                row.setDayType(code); row.setClosedFlag("Y"); row.setAllDayFlag("N"); row.setEndDayOffset(0);
            }
            fullWeek.add(row);
        }
        result.setDays(fullWeek);
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256").digest(json.writeValueAsBytes(result));
            StringBuilder hex = new StringBuilder();
            for (byte value : bytes) hex.append(String.format("%02x", value & 255));
            result.setRevision(hex.toString());
        } catch (Exception error) { throw new IllegalStateException("운영시간 버전 생성 실패", error); }
        return result;
    }

    private void validate(Schedule row, boolean allowBreak) {
        if (!Set.of("Y","N").contains(row.getClosedFlag() == null ? "" : row.getClosedFlag())
                || !Set.of("Y","N").contains(row.getAllDayFlag() == null ? "" : row.getAllDayFlag())) {
            throw bad("휴무·24시간 설정을 확인해주세요.");
        }
        if ("Y".equals(row.getClosedFlag())) {
            row.setAllDayFlag("N"); row.setStartTime(null); row.setEndTime(null); row.setEndDayOffset(0);
            row.setBreakStartTime(null); row.setBreakEndTime(null); return;
        }
        int start = 0, end = 1440;
        if ("Y".equals(row.getAllDayFlag())) {
            row.setStartTime(null); row.setEndTime(null); row.setEndDayOffset(0);
        } else {
            start = minute(row.getStartTime()); end = minute(row.getEndTime());
            if (row.getEndDayOffset() == null || row.getEndDayOffset() < 0 || row.getEndDayOffset() > 1) {
                throw bad("종료일은 당일 또는 다음날이어야 합니다.");
            }
            end += row.getEndDayOffset() * 1440;
            if (end <= start || end - start > 1440) throw bad("운영시간 순서를 확인해주세요. 24시간은 별도 설정을 사용하세요.");
        }
        if (!has(row.getBreakStartTime()) && !has(row.getBreakEndTime())) {
            row.setBreakStartTime(null); row.setBreakEndTime(null); return;
        }
        if (!allowBreak) throw bad("브레이크 타임은 식당 정규 운영시간에서 설정해주세요.");
        int breakStart = minute(row.getBreakStartTime()), breakEnd = minute(row.getBreakEndTime());
        if (breakEnd <= breakStart) throw bad("브레이크 타임 종료는 시작보다 늦어야 합니다.");
        if (end > 1440 && breakStart < start) { breakStart += 1440; breakEnd += 1440; }
        if (breakStart < start || breakEnd > end) throw bad("브레이크 타임은 운영시간 안에 있어야 합니다.");
    }

    private static boolean has(String value) { return value != null && !value.isBlank(); }
    private static int minute(String value) {
        if (value == null || !value.matches("[0-9]{2}:[0-9]{2}")) throw bad("시간을 HH:mm 형식으로 입력해주세요.");
        try { LocalTime t = LocalTime.parse(value); return t.getHour()*60 + t.getMinute(); }
        catch (RuntimeException invalid) { throw bad("시간 범위를 확인해주세요."); }
    }
    private static ResponseStatusException bad(String text) { return new ResponseStatusException(HttpStatus.BAD_REQUEST, text); }
    private static void requireOne(int count) {
        if (count != 1) throw new ResponseStatusException(HttpStatus.CONFLICT, "중복 운영시간 데이터를 확인해주세요.");
    }
}

