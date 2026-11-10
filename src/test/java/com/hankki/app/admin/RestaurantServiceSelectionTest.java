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

	@Test void seedScriptAddsTheFiveMapFilterNamesOnce() {
		// 고정 자료: 1 단체석, 2 유아용 의자, 3 안 쓰는 조건. 스크립트는 없는 이름 3개만 4번부터 넣는다
		fixture.jdbc.update("UPDATE tblRestaurantService SET usable_flag='N' WHERE service_id=2");	// 꺼져 있던 조건도 다시 켠다
		for (int i = 0; i < 2; i++) {	// 두 번 실행해도 한 번만 들어간다
			org.springframework.jdbc.datasource.init.ResourceDatabasePopulator seed = new org.springframework.jdbc.datasource.init.ResourceDatabasePopulator(
				new org.springframework.core.io.FileSystemResource("sql/restaurant-service.sql"));
			seed.setSqlScriptEncoding("UTF-8");
			seed.execute(fixture.context.getBean(javax.sql.DataSource.class));
		}
		for (String n : new String[] { "단체석", "개별 룸", "유아용 의자", "유모차", "반려동물" })
			assertEquals(1, fixture.jdbc.queryForObject("SELECT COUNT(*) FROM tblRestaurantService WHERE service_name=?", Integer.class, n), n);
		assertEquals(6, fixture.jdbc.queryForObject("SELECT COUNT(*) FROM tblRestaurantService", Integer.class));
		assertEquals(List.of(4L, 5L, 6L), fixture.jdbc.queryForList(
			"SELECT service_id FROM tblRestaurantService WHERE service_name IN ('개별 룸','유모차','반려동물') ORDER BY service_id", Long.class));
		assertEquals("단체석", mapper.findServices(7L).get(0).getServiceName(), "단체석이 맨 앞");
		assertEquals(List.of("단체석", "룸", "아기 의자", "유모차 진입", "반려동물 동반"), mapper.findServices(7L).stream()
			.map(com.hankki.app.restaurant.model.RestaurantServiceDto::getLabel).collect(java.util.stream.Collectors.toList()), "업체 화면은 시안 글자");
	}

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
