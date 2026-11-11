package com.hankki.app.restaurant;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.hankki.app.auth.model.AuthDto;
import com.hankki.app.restaurant.controller.RestaurantMenuController;
import com.hankki.app.restaurant.model.RestaurantOwnerDto;
import com.hankki.app.restaurant.service.RestaurantMenuService;
import com.hankki.app.restaurant.service.RestaurantOwnerService;

class RestaurantMenuControllerTest {
	RestaurantMenuServiceTest.FakeMapper mapper;
	MockMvc mvc;
	MockHttpSession session;

	@BeforeEach void setUp() {
		mapper = new RestaurantMenuServiceTest.FakeMapper();
		mvc = MockMvcBuilders.standaloneSetup(new RestaurantMenuController(new RestaurantOwnerService(id -> mapper.owner), new RestaurantMenuService(mapper, RestaurantPhotoServiceTest.photos()))).build();
		session = new MockHttpSession();
		session.setAttribute(AuthDto.SESSION_MEMBER_ID, 100L);
	}

	private void owner() {
		RestaurantOwnerDto owner = new RestaurantOwnerDto();
		owner.setMemberId(100L); owner.setFacilityId(5002L); owner.setRestaurantId(7002L); owner.setFacilityType("RESTAURANT");
		mapper.owner = owner;
		mapper.rows.add(RestaurantMenuServiceTest.menu(1L, 7002L, 1));
	}

	@Test void loginIsRequiredAndReturnsToMenus() throws Exception {
		mvc.perform(get("/business/restaurant/menus"))
			.andExpect(redirectedUrl("/auth/login?back=%2Fbusiness%2Frestaurant%2Fmenus"));
		mvc.perform(post("/business/restaurant/menus").param("menuName", "a"))
			.andExpect(redirectedUrl("/auth/login?back=%2Fbusiness%2Frestaurant%2Fmenus"));
	}

	@Test void accountWithoutRestaurantIsSentToMap() throws Exception {
		mvc.perform(get("/business/restaurant/menus").session(session))
			.andExpect(redirectedUrl("/map"))
			.andExpect(flash().attributeExists("flash"));
		mvc.perform(post("/business/restaurant/menus/1/delete").session(session))
			.andExpect(redirectedUrl("/map"));
	}

	@Test void ownerSeesMenusWithSidebarFacility() throws Exception {
		owner();
		mvc.perform(get("/business/restaurant/menus").session(session))
			.andExpect(status().isOk())
			.andExpect(view().name("business/restaurant/menus"))
			.andExpect(model().attributeExists("fdto", "menuList"))
			.andExpect(model().attribute("bizMenu", "menus"));
		mvc.perform(get("/business/restaurant/menus").param("edit", "1").session(session))
			.andExpect(model().attributeExists("editing"));
		mvc.perform(get("/business/restaurant/menus").param("edit", "999").session(session))
			.andExpect(redirectedUrl("/business/restaurant/menus"));
	}

	@Test void invalidInputKeepsTheFormAndShowsTheReason() throws Exception {
		owner();
		mvc.perform(post("/business/restaurant/menus").session(session).param("menuName", " ").param("price", "abc"))
			.andExpect(redirectedUrl("/business/restaurant/menus"))
			.andExpect(flash().attributeExists("menuError", "form"));
		mvc.perform(post("/business/restaurant/menus/1/edit").session(session).param("menuName", "").param("price", ""))
			.andExpect(redirectedUrl("/business/restaurant/menus?edit=1"));
		mvc.perform(post("/business/restaurant/menus").session(session).param("menuName", "김밥").param("price", "5000"))
			.andExpect(redirectedUrl("/business/restaurant/menus"))
			.andExpect(flash().attribute("flash", "메뉴를 등록했어요."));
	}
}
