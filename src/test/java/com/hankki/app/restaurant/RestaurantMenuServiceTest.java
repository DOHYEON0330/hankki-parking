package com.hankki.app.restaurant;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.hankki.app.restaurant.mapper.RestaurantMenuMapper;
import com.hankki.app.restaurant.model.RestaurantMenuDto;
import com.hankki.app.restaurant.model.RestaurantMenuForm;
import com.hankki.app.restaurant.model.RestaurantOwnerDto;
import com.hankki.app.restaurant.service.RestaurantMenuService;

class RestaurantMenuServiceTest {

	/** 한 식당의 메뉴만 가진 메모리 매퍼. 다른 식당 번호로는 아무 행도 바뀌지 않는다. */
	static class FakeMapper implements RestaurantMenuMapper {
		final List<RestaurantMenuDto> rows = new ArrayList<>();
		RestaurantMenuDto inserted;
		int locks;
		RestaurantOwnerDto owner;
		public Long lockRestaurant(Long restaurantId) { locks++; return restaurantId; }
		public List<RestaurantMenuDto> findMenus(Long restaurantId) {
			List<RestaurantMenuDto> list = new ArrayList<>();
			for (RestaurantMenuDto r : rows) if (r.getRestaurantId().equals(restaurantId)) list.add(r);
			list.sort((a, b) -> Integer.compare(a.getSortOrder(), b.getSortOrder()));
			return list;
		}
		public RestaurantMenuDto findMenu(Long restaurantId, Long menuId) {
			for (RestaurantMenuDto r : rows) if (r.getRestaurantId().equals(restaurantId) && r.getMenuId().equals(menuId)) return r;
			return null;
		}
		public int insertMenu(RestaurantMenuDto menu) { if (menu.getMenuId() == null) menu.setMenuId(900L); inserted = menu; return 1; }	// selectKey 대신 번호를 채운다
		public int updateMenu(RestaurantMenuDto menu) { return findMenu(menu.getRestaurantId(), menu.getMenuId()) == null ? 0 : 1; }
		public int disableMenu(Long restaurantId, Long menuId, Long memberId) { return rows.removeIf(r -> r.getRestaurantId().equals(restaurantId) && r.getMenuId().equals(menuId)) ? 1 : 0; }
		public int updateSortOrder(Long restaurantId, Long menuId, int sortOrder, Long memberId) {
			RestaurantMenuDto r = findMenu(restaurantId, menuId);
			if (r == null) return 0;
			r.setSortOrder(sortOrder);
			return 1;
		}
	}

	FakeMapper mapper;
	RestaurantMenuService service;
	RestaurantOwnerDto owner;

	@BeforeEach void setUp() {
		mapper = new FakeMapper();
		service = new RestaurantMenuService(mapper, RestaurantPhotoServiceTest.photos());
		owner = new RestaurantOwnerDto();
		owner.setMemberId(100L); owner.setFacilityId(5002L); owner.setRestaurantId(7002L);
		mapper.rows.add(menu(1L, 7002L, 1)); mapper.rows.add(menu(2L, 7002L, 2)); mapper.rows.add(menu(3L, 7002L, 2));
		mapper.rows.add(menu(9L, 8000L, 1));	// 다른 식당 메뉴
	}

	static RestaurantMenuDto menu(Long id, Long restaurantId, int order) {
		RestaurantMenuDto m = new RestaurantMenuDto();
		m.setMenuId(id); m.setRestaurantId(restaurantId); m.setSortOrder(order); m.setMenuName("메뉴" + id);
		return m;
	}

	static RestaurantMenuForm form(String name, String price, String desc) {
		RestaurantMenuForm f = new RestaurantMenuForm();
		f.setMenuName(name); f.setPrice(price); f.setDescription(desc);
		return f;
	}

	@Test void createTrimsValuesAllowsBlankPriceAndUsesSessionRestaurant() {
		service.create(owner, form("  김치찌개 ", "", "  "));
		assertEquals("김치찌개", mapper.inserted.getMenuName());
		assertNull(mapper.inserted.getPrice());
		assertNull(mapper.inserted.getDescription());
		assertEquals(7002L, mapper.inserted.getRestaurantId());
		assertEquals(100L, mapper.inserted.getMemberId());
		assertEquals(1, mapper.locks);
		service.create(owner, form("제육", "9,500", "매콤"));
		assertEquals(9500L, mapper.inserted.getPrice());
	}

	@Test void rejectsBadInputBeforeTouchingTheDatabase() {
		assertThrows(IllegalArgumentException.class, () -> service.create(owner, form(" ", "1000", null)));
		assertThrows(IllegalArgumentException.class, () -> service.create(owner, form("가".repeat(34), null, null)), "한글 34자는 102바이트");
		service.create(owner, form("가".repeat(33), null, null));
		assertThrows(IllegalArgumentException.class, () -> service.create(owner, form("a", "-1", null)));
		assertThrows(IllegalArgumentException.class, () -> service.create(owner, form("a", "12.5", null)));
		assertThrows(IllegalArgumentException.class, () -> service.create(owner, form("a", "1234567890123", null)));
		assertThrows(IllegalArgumentException.class, () -> service.create(owner, form("a", null, "나".repeat(167))));
		assertThrows(IllegalArgumentException.class, () -> service.create(owner, form("a\u0000", null, null)));
	}

	@Test void ownerWithoutRestaurantDetailCannotWrite() {
		owner.setRestaurantId(null);
		assertTrue(service.menus(owner).isEmpty());
		assertThrows(IllegalStateException.class, () -> service.create(owner, form("a", null, null)));
		assertThrows(IllegalStateException.class, () -> service.delete(owner, 1L));
	}

	@Test void otherRestaurantsMenuIsNotChangedOrShown() {
		assertNull(service.menu(owner, 9L));
		assertThrows(IllegalStateException.class, () -> service.update(owner, 9L, form("a", null, null)));
		assertThrows(IllegalStateException.class, () -> service.delete(owner, 9L));
		assertThrows(IllegalStateException.class, () -> service.move(owner, 9L, "up"));
		assertEquals(1, mapper.findMenu(8000L, 9L).getSortOrder());
	}

	@Test void moveSwapsNeighboursAndRenumbersFromOne() {
		assertTrue(service.move(owner, 3L, "up"));
		List<RestaurantMenuDto> list = mapper.findMenus(7002L);
		assertEquals(List.of(1L, 3L, 2L), List.of(list.get(0).getMenuId(), list.get(1).getMenuId(), list.get(2).getMenuId()));
		assertEquals(List.of(1, 2, 3), List.of(list.get(0).getSortOrder(), list.get(1).getSortOrder(), list.get(2).getSortOrder()));
		assertFalse(service.move(owner, 1L, "up"), "맨 위는 더 올라가지 않는다");
		assertThrows(IllegalArgumentException.class, () -> service.move(owner, 1L, "left"));
	}

	@Test void deleteHidesOnlyMyMenu() {
		service.delete(owner, 2L);
		assertNull(mapper.findMenu(7002L, 2L));
		assertThrows(IllegalStateException.class, () -> service.delete(owner, 2L), "두 번 삭제하면 안내");
	}
}
