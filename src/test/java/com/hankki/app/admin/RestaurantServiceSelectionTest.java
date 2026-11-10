package com.hankki.app.admin;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.hankki.app.restaurant.mapper.RestaurantInfoMapper;

/** 식당 업체 시설 조건 저장 SQL을 H2에서 실행한다 (공유 DB에는 시험 값을 남기지 않는다) */
class RestaurantServiceSelectionTest {
	AdminDatabaseIntegrationTest fixture;
	RestaurantInfoMapper mapper;

	@BeforeEach void setup() {
		fixture = new AdminDatabaseIntegrationTest();
		fixture.setup();
		mapper = fixture.context.getBean(RestaurantInfoMapper.class);
		fixture.jdbc.update("INSERT INTO tblRestaurantService(service_id,service_name,sort_order) VALUES (1,'단체석',1)");
		fixture.jdbc.update("INSERT INTO tblRestaurantService(service_id,service_name,sort_order) VALUES (2,'유아용 의자',2)");
		fixture.jdbc.update("INSERT INTO tblRestaurantService(service_id,service_name,sort_order,usable_flag) VALUES (3,'안 쓰는 조건',3,'N')");
		// 다른 식당의 선택이 이미 있다 (번호 81003까지 쓰인 공유 DB처럼)
		fixture.jdbc.update("INSERT INTO tblRestaurantServiceSelection(service_selection_id,service_id,restaurant_id) VALUES (81003,1,900)");
	}
	@AfterEach void close() { fixture.close(); }

	@Test void selectionsAreAddedAndSwitchedWithoutDeletingRows() {
		assertEquals(List.of(1L, 2L), mapper.lockServices(), "쓰는 조건만 잠그고 돌려준다");

		assertEquals(1, mapper.insertSelection(7L, 2L, 100L));
		assertEquals(81004L, fixture.jdbc.queryForObject("SELECT service_selection_id FROM tblRestaurantServiceSelection WHERE restaurant_id=7", Long.class),
			"번호는 지금 가장 큰 번호 다음");
		assertTrue(mapper.findSelections(7L).get(0).isSelected());
		assertTrue(mapper.findServices(7L).stream().anyMatch(s -> s.getServiceId() == 2L && s.isSelected()));

		assertEquals(1, mapper.updateSelection(7L, 2L, "N", 100L));
		assertFalse(mapper.findSelections(7L).get(0).isSelected());
		assertFalse(mapper.findServices(7L).stream().anyMatch(s -> s.isSelected()), "끈 조건은 선택으로 보이지 않는다");
		assertEquals(1, fixture.jdbc.queryForObject("SELECT COUNT(*) FROM tblRestaurantServiceSelection WHERE restaurant_id=7", Integer.class), "행은 지우지 않는다");
		assertEquals(0, mapper.updateSelection(8L, 2L, "Y", 100L), "다른 식당의 행은 바꾸지 않는다");
		assertEquals("Y", fixture.jdbc.queryForObject("SELECT usable_flag FROM tblRestaurantServiceSelection WHERE restaurant_id=900", String.class));
	}
}
