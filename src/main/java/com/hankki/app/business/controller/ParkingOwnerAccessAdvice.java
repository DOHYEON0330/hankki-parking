package com.hankki.app.business.controller;

import javax.servlet.http.HttpServletRequest;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.support.RequestContextUtils;

import com.hankki.app.common.exception.GlobalExceptionHandler;
import com.hankki.app.common.exception.PageAccessRedirects;
import com.hankki.app.parking.controller.ParkingController;
import com.hankki.app.parking.controller.ParkingStatusController;

import lombok.RequiredArgsConstructor;

/** 내 주차장 화면을 권한 없이 열면 식당 업체 화면처럼 로그인 화면이나 지도로 보낸다. 저장 · Ajax 요청은 기존 공통 처리 그대로 */
@ControllerAdvice(assignableTypes = { BusinessController.class, ParkingController.class, ParkingStatusController.class })
@Order(Ordered.HIGHEST_PRECEDENCE)
@RequiredArgsConstructor
public class ParkingOwnerAccessAdvice {

	private final GlobalExceptionHandler common;

	@ExceptionHandler(ResponseStatusException.class)
	public ModelAndView denied(ResponseStatusException exception, HttpServletRequest request) {
		int status = exception.getStatus().value();
		if (PageAccessRedirects.isPageNavigation(request)) {
			if (status == 401) return new ModelAndView("redirect:" + PageAccessRedirects.loginPath(request));
			if (status == 403) {
				RequestContextUtils.getOutputFlashMap(request).put("flash", "주차장 업체로 승인된 계정만 내 주차장을 관리할 수 있어요.");
				return new ModelAndView("redirect:/map");
			}
		}
		return common.unexpected(exception, request);
	}
}
