package com.hankki.app.restaurant;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.hankki.app.auth.model.AuthDto;
import com.hankki.app.chat.model.ChatRoomDto;
import com.hankki.app.chat.service.ChatRoomService;
import com.hankki.app.restaurant.controller.RestaurantChatController;
import com.hankki.app.restaurant.controller.RestaurantPhotoController;
import com.hankki.app.restaurant.service.RestaurantMenuService;
import com.hankki.app.restaurant.controller.RestaurantHomeController;
import com.hankki.app.restaurant.controller.RestaurantInfoController;
import com.hankki.app.restaurant.controller.RestaurantNewsController;
import com.hankki.app.restaurant.controller.RestaurantReviewController;
import com.hankki.app.restaurant.mapper.RestaurantHomeMapper;
import com.hankki.app.restaurant.mapper.RestaurantPublicMapper;
import com.hankki.app.restaurant.model.RestaurantHomeDto;
import com.hankki.app.restaurant.model.RestaurantMenuDto;
import com.hankki.app.restaurant.model.RestaurantOwnerDto;
import com.hankki.app.restaurant.model.RestaurantViewPathDto;
import com.hankki.app.restaurant.service.RestaurantHomeService;
import com.hankki.app.restaurant.service.RestaurantInfoService;
import com.hankki.app.restaurant.service.RestaurantNewsService;
import com.hankki.app.restaurant.service.RestaurantOwnerService;
import com.hankki.app.restaurant.service.RestaurantPublicService;
import com.hankki.app.restaurant.service.RestaurantReviewService;

/** 음식점 업체 화면 공통 흐름: 로그인 · 권한 · 화면 이름 · 이동 */
class RestaurantOwnerPagesTest {
	RestaurantOwnerDto owner;
	MockMvc mvc;
	MockHttpSession session;

	@BeforeEach void setUp() {
		RestaurantOwnerService ownerService = new RestaurantOwnerService(id -> owner);
		RestaurantHomeMapper home = new RestaurantHomeMapper() {
			public RestaurantHomeDto summary(Long f, Long r, Long b) { return new RestaurantHomeDto(); }
			public List<RestaurantViewPathDto> viewPaths(Long f) {
				RestaurantViewPathDto map = new RestaurantViewPathDto(); map.setViewPath("MAP"); map.setViews(3);
				RestaurantViewPathDto search = new RestaurantViewPathDto(); search.setViewPath("SEARCH"); search.setViews(1);
				return List.of(map, search);
			}
		};
		RestaurantInfoService info = new RestaurantInfoService(new RestaurantOwnerServicesTest.InfoFake());
		RestaurantReviewService reviews = new RestaurantReviewService(new RestaurantOwnerServicesTest.ReviewFake());
		RestaurantNewsService news = new RestaurantNewsService(new RestaurantOwnerServicesTest.NewsFake());
		mvc = MockMvcBuilders.standaloneSetup(
				new RestaurantHomeController(ownerService, new RestaurantHomeService(home), info, reviews),
				new RestaurantInfoController(ownerService, info),
				new RestaurantNewsController(ownerService, news),
				new RestaurantReviewController(ownerService, reviews),
				new RestaurantChatController(ownerService, new ChatRoomService(null, null) {
					@Override public ChatRoomDto findRoomByFacility(Long facilityId) {
						ChatRoomDto room = new ChatRoomDto(); room.setRoomId(900L); room.setFacilityId(facilityId);
						return room;
					}
				}, roomId -> roomId == 900L ? 4 : 0),
				new RestaurantPhotoController(ownerService, RestaurantPhotoServiceTest.photos(),
						new RestaurantMenuService(new RestaurantMenuServiceTest.FakeMapper(), RestaurantPhotoServiceTest.photos()))).build();
		session = new MockHttpSession();
		session.setAttribute(AuthDto.SESSION_MEMBER_ID, 100L);
	}

	private void beOwner() {
		owner = new RestaurantOwnerDto();
		owner.setMemberId(100L); owner.setBusinessManagerId(7L); owner.setFacilityId(5002L); owner.setRestaurantId(7002L);
		owner.setFacilityType("RESTAURANT"); owner.setFacilityName("한끼 식당");
	}

	@Test void loggedOutGoesToLoginAndComesBackToTheSamePage() throws Exception {
		mvc.perform(get("/business/restaurant/info")).andExpect(redirectedUrl("/auth/login?back=%2Fbusiness%2Frestaurant%2Finfo"));
		mvc.perform(get("/business/restaurant/reviews")).andExpect(redirectedUrl("/auth/login?back=%2Fbusiness%2Frestaurant%2Freviews"));
		mvc.perform(post("/business/restaurant/news")).andExpect(redirectedUrl("/auth/login?back=%2Fbusiness%2Frestaurant%2Fnews%2Flist"));
		mvc.perform(post("/business/restaurant/reviews/3/request")).andExpect(redirectedUrl("/auth/login?back=%2Fbusiness%2Frestaurant%2Freviews"));
		mvc.perform(get("/business/restaurant")).andExpect(redirectedUrl("/business/restaurant/dashboard"));
	}

	@Test void nonOwnerIsSentToTheMapWithAMessage() throws Exception {
		for (String url : new String[] { "/business/restaurant/dashboard", "/business/restaurant/info", "/business/restaurant/news/list",
				"/business/restaurant/reviews", "/business/restaurant/photos", "/business/restaurant/chat" }) {
			mvc.perform(get(url).session(session)).andExpect(redirectedUrl("/map")).andExpect(flash().attributeExists("flash"));
		}
		mvc.perform(post("/business/restaurant/info").session(session).param("facilityName", "x")).andExpect(redirectedUrl("/map"));
	}

	@Test void ownerPagesRenderWithSidebarState() throws Exception {
		beOwner();
		mvc.perform(get("/business/restaurant/dashboard").session(session))
			.andExpect(view().name("business/restaurant/dashboard"))
			.andExpect(model().attribute("bizMenu", "dashboard"))
			.andExpect(model().attributeExists("fdto", "home", "viewPaths", "todayHours", "recentReviews", "todayText"));
		mvc.perform(get("/business/restaurant/info").session(session))
			.andExpect(view().name("business/restaurant/info")).andExpect(model().attribute("bizMenu", "info"))
			.andExpect(model().attributeExists("info", "hours", "services"));
		mvc.perform(get("/business/restaurant/news/list").session(session))
			.andExpect(view().name("business/restaurant/news")).andExpect(model().attribute("newsReady", true));
		mvc.perform(get("/business/restaurant/reviews").session(session))
			.andExpect(model().attribute("tab", "all")).andExpect(model().attributeExists("reviewList", "stats"));
		mvc.perform(get("/business/restaurant/reviews").param("tab", "req").session(session))
			.andExpect(model().attribute("tab", "req")).andExpect(model().attributeExists("requestList"));
		// 요약 카드를 누르면 그 항목만 보인다. 모르는 값은 전체로 본다
		mvc.perform(get("/business/restaurant/reviews").param("show", "month").session(session))
			.andExpect(model().attribute("tab", "all")).andExpect(model().attribute("show", "month"));
		mvc.perform(get("/business/restaurant/reviews").param("show", "x'--").session(session)).andExpect(model().attribute("show", (Object) null));
		mvc.perform(get("/business/restaurant/reviews").param("tab", "req").param("status", "done").session(session))
			.andExpect(model().attribute("status", "done")).andExpect(model().attributeExists("statuses"));
		// 그룹톡 관리는 지도로 나가지 않고 업체 화면 안에서 열린다
		mvc.perform(get("/business/restaurant/chat/room").session(session)).andExpect(redirectedUrl("/business/restaurant/chat"));
		ChatRoomDto room = (ChatRoomDto) mvc.perform(get("/business/restaurant/chat").param("roomId", "1").param("facilityId", "1").session(session))
			.andExpect(view().name("business/restaurant/chat")).andExpect(model().attribute("bizMenu", "chat")).andExpect(model().attribute("todayMessages", 4))
			.andReturn().getModelAndView().getModel().get("room");
		assertEquals(900L, room.getRoomId());
		assertEquals(5002L, room.getFacilityId(), "요청 값이 아니라 세션의 담당 식당 방을 연다");
		mvc.perform(get("/business/restaurant/photos").session(session))
			.andExpect(view().name("business/restaurant/photos")).andExpect(model().attribute("bizMenu", "photos"))
			.andExpect(model().attributeExists("menuList"));
		mvc.perform(post("/business/restaurant/photos/main").session(session))
			.andExpect(redirectedUrl("/business/restaurant/photos")).andExpect(flash().attribute("photoError", "올릴 사진을 골라 주세요."));
		mvc.perform(get("/uploads/restaurants/" + "c".repeat(32) + ".png")).andExpect(status().isNotFound());
		mvc.perform(get("/uploads/restaurants/x.svg")).andExpect(status().isNotFound());
		mvc.perform(get("/business/restaurant/inquiry/list").session(session)).andExpect(redirectedUrl("/inquiry/list"));
	}

	@Test void invalidSaveKeepsTheFormAndExplains() throws Exception {
		beOwner();
		mvc.perform(post("/business/restaurant/info").session(session).param("facilityName", "a").param("operationStatus", "NOPE"))
			.andExpect(redirectedUrl("/business/restaurant/info"))
			.andExpect(flash().attributeExists("infoError", "form"));
		mvc.perform(post("/business/restaurant/info").session(session).param("facilityName", "새 이름").param("operationStatus", "OPEN")
				.param("hours[0].dayType", "MON").param("hours[0].mode", "OPEN").param("hours[0].open", "09:00").param("hours[0].close", "21:00"))
			.andExpect(flash().attributeExists("flash")).andExpect(flash().attributeCount(1));
		mvc.perform(post("/business/restaurant/reviews/1/request").session(session).param("requestType", "DELETE").param("reason", "짧"))
			.andExpect(redirectedUrl("/business/restaurant/reviews")).andExpect(flash().attribute("openReview", 1L));
	}

	@Test void viewPathPercentagesAddUp() {
		beOwner();
		RestaurantHomeService service = new RestaurantHomeService(new RestaurantHomeMapper() {
			public RestaurantHomeDto summary(Long f, Long r, Long b) { return null; }
			public List<RestaurantViewPathDto> viewPaths(Long f) {
				RestaurantViewPathDto a = new RestaurantViewPathDto(); a.setViewPath("MAP"); a.setViews(3);
				RestaurantViewPathDto b = new RestaurantViewPathDto(); b.setViewPath("ETC"); b.setViews(1);
				return List.of(a, b);
			}
		});
		List<RestaurantViewPathDto> paths = service.viewPaths(owner);
		assertEquals(75, paths.get(0).getPercent());
		assertEquals("기타", paths.get(1).getLabel());
		RestaurantHomeDto home = new RestaurantHomeDto(); home.setMonthViews(110); home.setLastMonthViews(100);
		assertEquals(10, home.getViewChange());
		home.setLastMonthViews(0);
		assertNull(home.getViewChange());
	}

	@Test void publicExtrasOnlyForActiveRestaurants() {
		RestaurantMenuServiceTest.FakeMapper menus = new RestaurantMenuServiceTest.FakeMapper();
		menus.rows.add(RestaurantMenuServiceTest.menu(1L, 7002L, 1));
		RestaurantPublicMapper publicMapper = facilityId -> facilityId == 5002L ? 7002L : null;
		RestaurantPublicService service = new RestaurantPublicService(publicMapper, menus, new RestaurantOwnerServicesTest.NewsFake(), new RestaurantPhotoServiceTest.Photos());
		Map<String, Object> found = service.extras(5002L);
		assertEquals(1, ((List<?>) found.get("menus")).size());
		Map<String, Object> none = service.extras(999L);
		assertTrue(((List<?>) none.get("menus")).isEmpty());
		assertTrue(((List<?>) none.get("news")).isEmpty());
		RestaurantMenuDto menu = menus.rows.get(0);
		assertEquals("메뉴1", ((Map<?, ?>) ((List<?>) found.get("menus")).get(0)).get("name"), menu.getMenuName());
	}
}
