package com.hankki.app.restaurant;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.hankki.app.chat.mapper.ChatMessageMapper;
import com.hankki.app.chat.mapper.ChatRoomMapper;
import com.hankki.app.chat.model.ChatMessageDto;
import com.hankki.app.chat.model.ChatRoomDto;
import com.hankki.app.facility.model.FacilityDto;
import com.hankki.app.restaurant.model.RestaurantHourlyDto;
import com.hankki.app.restaurant.model.RestaurantOwnerDto;
import com.hankki.app.restaurant.service.RestaurantLiveService;

/** 내 식당 홈 실시간 칸의 계산 */
class RestaurantLiveServiceTest {

	@Test void crowdLevelUsesTheMapBoundaries() {
		RestaurantHourlyDto h = new RestaurantHourlyDto();
		assertNull(h.getLevel());
		h.setCrowdScore(1.66); assertEquals("LOW", h.getLevel());
		h.setCrowdScore(2.0); assertEquals("MEDIUM", h.getLevel());
		h.setCrowdScore(2.34); assertEquals("HIGH", h.getLevel());
	}

	@Test void parkingLineFollowsTheMapCard() throws Exception {
		FacilityDto p = new FacilityDto();
		assertEquals("현황 정보 없음", status(p));
		p.setParkingSpaceAvailable("N"); assertEquals("만차", status(p));
		p.setParkingFreeSpaces(22L); assertEquals("빈자리 22면", status(p));
		p.setParkingStatusExpired(true); assertEquals("현황 만료", status(p), "만료된 현황은 숫자를 보여 주지 않는다");
	}

	@Test void distanceIsRoundedToTenMeters() throws Exception {
		java.lang.reflect.Method m = RestaurantLiveService.class.getDeclaredMethod("meters", BigDecimal.class, BigDecimal.class, BigDecimal.class, BigDecimal.class);
		m.setAccessible(true);
		Integer d = (Integer) m.invoke(null, new BigDecimal("37.5"), new BigDecimal("127.0"), new BigDecimal("37.5029"), new BigDecimal("127.0"));
		assertEquals(320, d, "위도 0.0029도 ≈ 322m");
		assertNull(m.invoke(null, new BigDecimal("37.5"), new BigDecimal("127.0"), null, null));
	}

	@Test void recentChatTakesTheLastThreeAndNeverCreatesARoom() {
		List<ChatMessageDto> messages = new ArrayList<>();
		for (long i = 1; i <= 5; i++) { ChatMessageDto d = new ChatMessageDto(); d.setMessageId(i); messages.add(d); }
		boolean[] created = { false };
		ChatRoomMapper rooms = new ChatRoomMapper() {
			public ChatRoomDto findRoomByFacilityId(Long f) { if (f != 5002L) return null; ChatRoomDto r = new ChatRoomDto(); r.setRoomId(9L); return r; }
			public ChatRoomDto findRoomById(Long r) { return null; }
			public Long lockFacilityForRoomCreation(Long f) { created[0] = true; return f; }
			public Long nextRoomId() { created[0] = true; return 1L; }
			public int insertRoom(Long r, Long f) { created[0] = true; return 1; }
			public java.util.Map<String, Object> countTodayActivity(Long r) { return java.util.Collections.emptyMap(); }
		};
		ChatMessageMapper chat = (ChatMessageMapper) java.lang.reflect.Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[] { ChatMessageMapper.class },
			(proxy, method, args) -> "findRecentMessages".equals(method.getName()) && Long.valueOf(9L).equals(args[0]) ? messages : null);
		RestaurantLiveService service = new RestaurantLiveService(null, null, rooms, chat);
		RestaurantOwnerDto owner = new RestaurantOwnerDto(); owner.setFacilityId(5002L);
		assertEquals(List.of(3L, 4L, 5L), service.recentChat(owner).stream().map(ChatMessageDto::getMessageId).collect(java.util.stream.Collectors.toList()));
		owner.setFacilityId(1L);
		assertTrue(service.recentChat(owner).isEmpty());
		assertFalse(created[0], "홈을 열었다고 그룹톡 방을 만들지 않는다");
	}

	private static String status(FacilityDto p) throws Exception {
		java.lang.reflect.Method m = RestaurantLiveService.class.getDeclaredMethod("parkingStatus", FacilityDto.class);
		m.setAccessible(true);
		return (String) m.invoke(null, p);
	}
}
