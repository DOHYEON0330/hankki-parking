package com.hankki.app.restaurant;

import static org.junit.jupiter.api.Assertions.*;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.session.Configuration;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.hankki.app.restaurant.model.RestaurantMenuDto;

/** XML 구조와 소유 조건 확인. Oracle 실행 검사는 아니다. */
class RestaurantMenuMapperTest {
	private static final String NS = "com.hankki.app.restaurant.mapper.RestaurantMenuMapper.";
	private static Configuration config;

	@BeforeAll static void parse() throws Exception {
		config = new Configuration();
		config.setMapUnderscoreToCamelCase(true);
		try (InputStream stream = RestaurantMenuMapperTest.class.getResourceAsStream("/mappers/restaurant/RestaurantMenuMapper.xml")) {
			assertNotNull(stream);
			new XMLMapperBuilder(stream, config, "mappers/restaurant/RestaurantMenuMapper.xml", config.getSqlFragments()).parse();
		}
	}

	private static String sql(String id, Object param) {
		return config.getMappedStatement(NS + id).getBoundSql(param).getSql().replaceAll("\\s+", " ");
	}

	@Test void ownerLookupRequiresFoodRoleActiveMemberAndActiveLink() {
		String owner = sql("findOwner", Map.of("memberId", 1L));
		assertTrue(owner.contains("a.role_id = 2"));
		assertTrue(owner.contains("bm.usable_flag = 'Y'"));
		assertTrue(owner.contains("f.facility_type = 'RESTAURANT'"));
		assertTrue(owner.contains("m.blocked_flag = 'N'"));
		assertTrue(owner.contains("m.withdrawn_flag = 'N'"));
		assertTrue(owner.contains("ROWNUM = 1"));
	}

	@Test void everyWriteIsScopedToTheRestaurantAndActiveRows() {
		RestaurantMenuDto menu = new RestaurantMenuDto();
		menu.setRestaurantId(7L); menu.setMenuId(3L); menu.setMenuName("a"); menu.setMemberId(9L);
		Map<String, Object> ids = new HashMap<>(Map.of("restaurantId", 7L, "menuId", 3L, "memberId", 9L, "sortOrder", 1));
		for (String id : new String[] { "updateMenu", "disableMenu", "updateSortOrder" }) {
			String text = sql(id, "updateMenu".equals(id) ? menu : ids);
			assertTrue(text.contains("restaurant_id = ?"), id);
			assertTrue(text.contains("menu_id = ?"), id);
			assertTrue(text.contains("usable_flag = 'Y'"), id);
		}
		assertFalse(config.hasStatement(NS + "deleteMenu"), "메뉴는 행을 지우지 않고 사용 여부만 바꾼다");
		assertTrue(sql("disableMenu", ids).contains("SET usable_flag = 'N'"));
	}

	@Test void insertUsesSequenceAndAppendsToTheEnd() {
		RestaurantMenuDto menu = new RestaurantMenuDto();
		menu.setRestaurantId(7L); menu.setMenuName("a"); menu.setMemberId(9L);
		String insert = sql("insertMenu", menu);
		assertTrue(insert.contains("seq_restaurant_menu.NEXTVAL"));
		assertTrue(insert.contains("NVL(MAX(sort_order), 0) + 1"));
		assertTrue(sql("lockRestaurant", Map.of("restaurantId", 7L)).contains("FOR UPDATE WAIT 5"));
		assertTrue(sql("findMenus", Map.of("restaurantId", 7L)).contains("ORDER BY sort_order, menu_id"));
	}
}
