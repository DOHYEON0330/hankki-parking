package com.hankki.app.restaurant.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hankki.app.chat.mapper.ChatMessageMapper;
import com.hankki.app.chat.mapper.ChatRoomMapper;
import com.hankki.app.chat.model.ChatMessageDto;
import com.hankki.app.chat.model.ChatRoomDto;
import com.hankki.app.facility.model.FacilityDto;
import com.hankki.app.facility.service.FacilityService;
import com.hankki.app.restaurant.mapper.RestaurantLiveMapper;
import com.hankki.app.restaurant.model.RestaurantHourlyDto;
import com.hankki.app.restaurant.model.RestaurantOwnerDto;

import lombok.RequiredArgsConstructor;

/**
 * 내 식당 홈의 실시간 칸 (F-38-01, F-38-02, F-06-02). 읽기만 한다.
 * 지금 현황 · 주변 주차장은 지도와 같은 조회(FacilityService)를 써서 이용자 화면과 값이 같다.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RestaurantLiveService {

	static final int NEAR_RADIUS = 1000;	// 지도 주변 찾기와 같은 최대 반경 (m)
	static final int NEAR_SHOW = 3;
	static final int CHAT_SHOW = 3;

	private final RestaurantLiveMapper mapper;
	private final FacilityService facilityService;
	private final ChatRoomMapper chatRoomMapper;
	private final ChatMessageMapper chatMessageMapper;

	/** 그래프 자료: today · week 마다 [{hour, wait, level, reports}] (제보가 있는 시간만) */
	public Map<String, List<Map<String, Object>>> hourly(RestaurantOwnerDto owner) {
		Map<String, List<Map<String, Object>>> out = new LinkedHashMap<>();
		out.put("today", rows(mapper.hourlyReports(owner.getFacilityId(), 0)));
		out.put("week", rows(mapper.hourlyReports(owner.getFacilityId(), 6)));
		return out;
	}

	private static List<Map<String, Object>> rows(List<RestaurantHourlyDto> list) {
		List<Map<String, Object>> rows = new ArrayList<>();
		for (RestaurantHourlyDto h : list) {
			if (h.getHour() == null) continue;
			Map<String, Object> row = new LinkedHashMap<>();
			row.put("hour", h.getHour());
			row.put("wait", h.getWaitMinutes());
			row.put("level", h.getLevel());
			row.put("reports", h.getReports());
			rows.add(row);
		}
		return rows;
	}

	/** 지도에서 이 식당을 열었을 때와 같은 값 (최근 20분 회원 제보 · 좌표) */
	public FacilityDto now(RestaurantOwnerDto owner) {
		return facilityService.findMapFacility(owner.getFacilityId());
	}

	/** 식당에서 가까운 주차장. 지도 '주변 주차장'과 같은 순서 */
	public List<Map<String, Object>> nearParking(FacilityDto me) {
		List<Map<String, Object>> out = new ArrayList<>();
		if (me == null || me.getLatitude() == null || me.getLongitude() == null) return out;
		for (FacilityDto p : facilityService.findNearFacilities(me.getLatitude(), me.getLongitude(), NEAR_RADIUS, "park").getFacilities()) {
			if (out.size() >= NEAR_SHOW) break;
			Map<String, Object> row = new LinkedHashMap<>();
			row.put("name", p.getFacilityName());
			row.put("facilityId", p.getFacilityId());
			row.put("meters", meters(me.getLatitude(), me.getLongitude(), p.getLatitude(), p.getLongitude()));
			row.put("status", parkingStatus(p));
			row.put("level", p.isParkingStatusExpired() ? null : p.getParkingCrowdLevel());
			out.add(row);
		}
		return out;
	}

	/** 지도 주차장 카드와 같은 기준의 한 줄 안내 */
	static String parkingStatus(FacilityDto p) {
		if (p.isParkingStatusExpired()) return "현황 만료";
		if (p.getParkingFreeSpaces() != null) return "빈자리 " + p.getParkingFreeSpaces() + "면";
		if ("Y".equals(p.getParkingSpaceAvailable())) return "주차 가능";
		if ("N".equals(p.getParkingSpaceAvailable())) return "만차";
		return "현황 정보 없음";
	}

	static Integer meters(BigDecimal lat1, BigDecimal lng1, BigDecimal lat2, BigDecimal lng2) {
		if (lat2 == null || lng2 == null) return null;
		double dy = (lat2.doubleValue() - lat1.doubleValue()) * 111195;
		double dx = (lng2.doubleValue() - lng1.doubleValue()) * 111195 * Math.cos(Math.toRadians(lat1.doubleValue()));
		return (int) Math.round(Math.sqrt(dx * dx + dy * dy) / 10.0) * 10;	// 10m 단위
	}

	/** 그룹톡 최근 몇 건. 방이 아직 없으면 만들지 않고 빈 목록 */
	public List<ChatMessageDto> recentChat(RestaurantOwnerDto owner) {
		ChatRoomDto room = chatRoomMapper.findRoomByFacilityId(owner.getFacilityId());
		if (room == null) return List.of();
		List<ChatMessageDto> all = chatMessageMapper.findRecentMessages(room.getRoomId());	// 시간순
		return all.size() <= CHAT_SHOW ? all : all.subList(all.size() - CHAT_SHOW, all.size());
	}

}
