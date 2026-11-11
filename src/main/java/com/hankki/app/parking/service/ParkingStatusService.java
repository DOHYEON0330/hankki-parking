package com.hankki.app.parking.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.hankki.app.parking.mapper.ParkingStatusMapper;
import com.hankki.app.parking.model.ParkingSpaceStatusDto;
import com.hankki.app.parking.model.ParkingSpaceStatusRequest;
import com.hankki.app.parking.model.ParkingStatusDto;
import com.hankki.app.parking.model.ParkingStatusSaveRequest;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ParkingStatusService {
	
    private static final Set<String> STATES = Set.of("AVAILABLE", "OCCUPIED", "UNAVAILABLE", "UNKNOWN");
    
    private final ParkingStatusMapper pmapper;

    public List<Map<String, Object>> hourlyOccupancy(String parkingId) {
        return pmapper.hourlyOccupancy(parkingId);
    }

    public List<Map<String, Object>> dailyOccupancy(String parkingId) {
        return pmapper.dailyOccupancy(parkingId);
    }

    public Map<String, Object> todayUpdates(String parkingId) {
        return pmapper.todayUpdates(parkingId);
    }

    public ParkingStatusDto latest(String parkingId) {
        return pmapper.latest(parkingId);
    }

    public Map<String, ParkingSpaceStatusDto> currentSpaces(String parkingId) {
        Map<String, ParkingSpaceStatusDto> result = new LinkedHashMap<>();
        for (ParkingSpaceStatusDto seat : pmapper.currentSpaces(parkingId)) {
            result.put(seat.getElementId(), seat);
        }
        return result;
    }

    @Transactional
    public void save(String memberId, ParkingStatusSaveRequest request) {
        String parkingId = request.getParkingId();
        if (parkingId == null || !parkingId.matches("[0-9]{1,19}")) throw bad("주차장 번호를 확인해주세요.");
        if (pmapper.lockParking(memberId, parkingId) == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "담당 주차장만 갱신할 수 있습니다.");
        }
        String mode = request.getInputMode();
        if (mode == null || !Set.of("SPACE", "MANUAL", "PRESENCE").contains(mode)) throw bad("입력 방식을 확인해주세요.");
        Map<String, ParkingSpaceStatusDto> seats = currentSpaces(parkingId);
        List<ParkingSpaceStatusRequest> changes = request.getSpaces() == null ? Collections.emptyList() : request.getSpaces();
        ParkingStatusDto previous = latest(parkingId);
        if (expiredUnchanged(previous, mode, request, seats, changes)) return;
        if ("SPACE".equals(mode)) {
            if (seats.isEmpty()) throw bad("도면에 주차면을 먼저 등록해주세요.");
            applyChanges(memberId, seats, changes);
        } else if (!changes.isEmpty()) {
            throw bad("자리별 입력 방식에서만 주차면을 변경할 수 있습니다.");
        }

        int total = seats.size();
        int available = 0, occupied = 0, unavailable = 0;
        // 잠근 주차장의 전체 도면을 기준으로, 이번 트랜잭션에 반영한 변경도 포함한다.
        for (ParkingSpaceStatusDto seat : seats.values()) {
            switch (seat.getSpaceStatus()) {
                case "AVAILABLE": available++; break;
                case "OCCUPIED": occupied++; break;
                case "UNAVAILABLE": unavailable++; break;
                default: break;
            }
        }
        if (total > 99999) throw bad("도면 면수가 현황 이력의 저장 범위를 초과했습니다.");
        BigDecimal drawingRate = rate(occupied, total);
        ParkingStatusDto publication = new ParkingStatusDto();
        publication.setParkingId(parkingId);
        publication.setCreatedBy(memberId);
        publication.setInputMode(mode);
        if ("PRESENCE".equals(mode)) {
            String flag = request.getHasFreeSpace();
            if (!"Y".equals(flag) && !"N".equals(flag)) throw bad("빈자리 유무를 선택해주세요.");
            publication.setSpaceAvailable(flag);
        } else {
            int capacity = total;
            int free = available;
            BigDecimal publishedRate = drawingRate;
            if ("MANUAL".equals(mode)) {
                if (capacity == 0) {
                    Integer registered = pmapper.registeredCapacity(parkingId);
                    capacity = registered == null ? 0 : registered;
                }
                Integer input = request.getFreeSpaces();
                if (capacity <= 0 || input == null || input < 0 || input > capacity) {
                    throw bad("빈자리 수와 기준 면수를 확인해주세요.");
                }
                free = input;
                publishedRate = rate(capacity - free, capacity);
            }
            publication.setBaseSpaces(capacity);
            publication.setFreeSpaces(free);
            publication.setSpaceAvailable(free > 0 ? "Y" : "N");
            publication.setOccupiedRate(publishedRate);
            publication.setCrowdLevel(publishedRate.compareTo(BigDecimal.valueOf(40)) < 0 ? "LOW" :
                    publishedRate.compareTo(BigDecimal.valueOf(80)) < 0 ? "MEDIUM" : "HIGH");
        }
        if (previous == null) {
            requireWrite(pmapper.insertStatus(publication));
        } else {
            publication.setParkingStatusId(previous.getParkingStatusId());
            requireWrite(pmapper.updateStatus(publication));
        }
        requireWrite(pmapper.insertLog(parkingId, total, available, occupied, unavailable, drawingRate));
    }

    private boolean expiredUnchanged(ParkingStatusDto previous, String mode, ParkingStatusSaveRequest request,
            Map<String, ParkingSpaceStatusDto> seats, List<ParkingSpaceStatusRequest> changes) {
        if (previous == null || !mode.equals(previous.getInputMode())) return false;
        if (previous.getValidUntil() != null && previous.getValidUntil().after(new Date())) return false;
        for (ParkingSpaceStatusRequest change : changes) {
            if (change == null || change.getElementId() == null) continue;
            ParkingSpaceStatusDto current = seats.get(change.getElementId());
            if (current != null && change.getSpaceStatus() != null && !change.getSpaceStatus().equals(current.getSpaceStatus())) {
                return false;
            }
        }
        if ("MANUAL".equals(mode)) return request.getFreeSpaces() != null && request.getFreeSpaces().equals(previous.getFreeSpaces());
        if ("PRESENCE".equals(mode)) return request.getHasFreeSpace() != null && request.getHasFreeSpace().equals(previous.getSpaceAvailable());
        return true;
    }

    private void applyChanges(String memberId, Map<String, ParkingSpaceStatusDto> seats, List<ParkingSpaceStatusRequest> changes) {
        Set<String> seen = new HashSet<>();
        for (ParkingSpaceStatusRequest change : changes) {
            if (change == null || !seen.add(change.getElementId()) || change.getSpaceStatus() == null
                    || !STATES.contains(change.getSpaceStatus()) || change.getChangeNo() == null || change.getChangeNo() < 0) {
                throw bad("주차면 번호, 상태, 변경 번호를 확인해주세요.");
            }
            ParkingSpaceStatusDto current = seats.get(change.getElementId());
            if (current == null || !current.getChangeNo().equals(change.getChangeNo())) throw conflict();
            if (current.getSpaceStatus().equals(change.getSpaceStatus())) continue;
            if (current.getSpaceStatusId() == null) {
                requireWrite(pmapper.insertSpace(change, memberId));
            } else {
                requireWrite(pmapper.updateSpace(current.getSpaceStatusId(), change, memberId));
            }
            current.setSpaceStatus(change.getSpaceStatus());
        }
    }

    private static BigDecimal rate(int count, int total) {
        return total == 0 ? BigDecimal.ZERO : BigDecimal.valueOf(100L * count)
                .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);
    }
    private static ResponseStatusException bad(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
    private static ResponseStatusException conflict() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "주차면이 변경되었습니다. 새로고침 후 다시 선택해주세요.");
    }
    private static void requireWrite(int count) {
        if (count != 1) throw conflict();
    }
}
