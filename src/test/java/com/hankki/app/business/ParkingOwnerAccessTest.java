package com.hankki.app.business;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.DispatcherServlet;
import org.springframework.web.servlet.FlashMap;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.support.SessionFlashMapManager;

import com.hankki.app.business.controller.ParkingOwnerAccessAdvice;
import com.hankki.app.common.exception.GlobalExceptionHandler;
import com.hankki.app.facility.controller.FacilityHoursController;

/** 업체 화면을 권한 없이 열면 식당 업체 화면처럼 로그인 화면이나 지도로 보내고, 저장 · Ajax는 상태 코드를 그대로 받는다 */
class ParkingOwnerAccessTest {

	private final ParkingOwnerAccessAdvice advice = new ParkingOwnerAccessAdvice(new GlobalExceptionHandler());
	private final FacilityHoursController hours = new FacilityHoursController(null);

	private static MockHttpServletRequest page(String method, String uri, String accept) {
		MockHttpServletRequest request = new MockHttpServletRequest(method, uri);
		request.setContextPath("/app");
		request.setRequestURI("/app" + uri);
		if (accept != null) request.addHeader("Accept", accept);
		request.setAttribute(DispatcherServlet.OUTPUT_FLASH_MAP_ATTRIBUTE, new FlashMap());
		request.setAttribute(DispatcherServlet.FLASH_MAP_MANAGER_ATTRIBUTE, new SessionFlashMapManager());
		return request;
	}

	@Test void parkingPageWithoutLoginGoesToLoginAndComesBack() {
		MockHttpServletRequest request = page("GET", "/business/parking/drawing", "text/html,application/xhtml+xml");
		ModelAndView result = advice.denied(new ResponseStatusException(HttpStatus.UNAUTHORIZED), request);
		assertEquals("redirect:/auth/login?back=%2Fbusiness%2Fparking%2Fdrawing", result.getViewName());
	}

	@Test void parkingPageForOtherRolesGoesToMapWithNotice() {
		MockHttpServletRequest request = page("GET", "/business/parking/dashboard", "text/html");
		ModelAndView result = advice.denied(new ResponseStatusException(HttpStatus.FORBIDDEN), request);
		assertEquals("redirect:/map", result.getViewName());
		FlashMap flash = (FlashMap) request.getAttribute(DispatcherServlet.OUTPUT_FLASH_MAP_ATTRIBUTE);
		assertEquals("주차장 업체로 승인된 계정만 내 주차장을 관리할 수 있어요.", flash.get("flash"));
	}

	@Test void parkingSaveAndAjaxKeepStatus() {
		ModelAndView save = advice.denied(new ResponseStatusException(HttpStatus.FORBIDDEN),
				page("POST", "/business/parking/status/save", "text/html"));
		assertEquals(HttpStatus.FORBIDDEN, save.getStatus());
		MockHttpServletRequest ajax = page("GET", "/business/parking/info", "text/html");
		ajax.addHeader("X-Requested-With", "XMLHttpRequest");
		assertEquals(HttpStatus.UNAUTHORIZED, advice.denied(new ResponseStatusException(HttpStatus.UNAUTHORIZED), ajax).getStatus());
	}

	@Test void hoursPageRedirectsButSaveKeepsJson() {
		MockHttpServletRequest request = page("GET", "/business/facility/hours", "text/html");
		ResponseEntity<?> login = hours.problem(new ResponseStatusException(HttpStatus.UNAUTHORIZED), request, new MockHttpServletResponse());
		assertEquals(HttpStatus.FOUND, login.getStatusCode());
		assertEquals("/app/auth/login?back=%2Fbusiness%2Ffacility%2Fhours", login.getHeaders().getLocation().toString());

		MockHttpServletRequest other = page("GET", "/business/facility/hours", "text/html");
		ResponseEntity<?> map = hours.problem(new ResponseStatusException(HttpStatus.FORBIDDEN, "담당 시설만"), other, new MockHttpServletResponse());
		assertEquals("/app/map", map.getHeaders().getLocation().toString());

		ResponseEntity<?> save = hours.problem(new ResponseStatusException(HttpStatus.FORBIDDEN, "담당 시설만"),
				page("POST", "/business/facility/hours/save", "application/json"), new MockHttpServletResponse());
		assertEquals(HttpStatus.FORBIDDEN, save.getStatusCode());
	}
}
