package com.hankki.app.common.exception;

import java.io.IOException;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Collections;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.servlet.view.json.MappingJackson2JsonView;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@ControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {	// 컨트롤러에 닿기 전에 나는 오류를 안내로 바꾼다

	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
	private static final String[] JSON_PATHS = { "/map/facilities", "/member/apply-places", "/member/mypage/data", "/member/mypage/points", "/member/check-id", "/member/check-nickname" };
	private static final String SERVER_ERROR = "요청을 처리하지 못했어요. 잠시 후 다시 시도해 주세요.";
	@ExceptionHandler(Exception.class)
	public ModelAndView unexpected(Exception exception, HttpServletRequest request) {
		HttpStatus status = exception instanceof ResponseStatusException
				? ((ResponseStatusException) exception).getStatus() : HttpStatus.INTERNAL_SERVER_ERROR;
		if (status.is5xxServerError()) log.error("요청 처리 실패: {}", request.getRequestURI(), exception);
		ModelAndView result = wantsJson(request)
				? new ModelAndView(new MappingJackson2JsonView(), Collections.singletonMap("message", status.is5xxServerError() ? SERVER_ERROR : "요청을 처리할 수 없어요."))
				: new ModelAndView("error", "errorStatus", status.value());
		result.setStatus(status);
		return result;
	}
	@Override
	protected ResponseEntity<Object> handleExceptionInternal(Exception exception, Object body,
			HttpHeaders headers, HttpStatus status, WebRequest request) {
		ServletWebRequest web = (ServletWebRequest) request;
		if (!wantsJson(web.getRequest()) && web.getResponse() != null) return errorPage(web.getResponse(), headers, status);
		String message = status.is5xxServerError() ? SERVER_ERROR : "요청 형식이 올바르지 않아요.";
		return new ResponseEntity<>(Collections.singletonMap("message", message), headers, status);
	}

	private ResponseEntity<Object> errorPage(HttpServletResponse response, HttpHeaders headers, HttpStatus status) {	// web.xml의 오류 화면으로 보낸다. 405의 Allow 같은 헤더는 유지한다
		headers.forEach((name, values) -> values.forEach(value -> response.addHeader(name, value)));
		try {
			response.sendError(status.value());
		} catch (IOException alreadyClosed) {
			log.debug("오류 화면을 보내지 못했습니다: {}", status);
		}
		return null;
	}

	private boolean wantsJson(HttpServletRequest request) {	// 화면이 fetch로 부르는 주소는 안내 문구를 JSON으로 돌려준다
		String path = request.getRequestURI().substring(request.getContextPath().length());
		String accept = request.getHeader("Accept");
		if (path.contains("/api/") || (accept != null && accept.contains("application/json"))) return true;
		for (String jsonPath : JSON_PATHS) {
			if (path.startsWith(jsonPath)) return true;
		}
		return false;
	}

	private static final String UPLOAD_FAILED = "파일을 올리지 못했어요. 2MB 이하의 사진을 골라 주세요.";

	@ExceptionHandler(MultipartException.class)	// 파일이 너무 크면 컨트롤러를 부르기 전에 실패한다
	public String uploadFailed(HttpServletRequest request, RedirectAttributes redirect) {
		String path = request.getRequestURI().substring(request.getContextPath().length());
		if ("/member/join".equals(path)) {
			redirect.addFlashAttribute("joinError", UPLOAD_FAILED);
			return "redirect:/member/join";
		}
		if ("/member/mypage/info".equals(path)) {
			redirect.addFlashAttribute("infoError", UPLOAD_FAILED);
			return "redirect:/member/mypage?tab=info";
		}
		if ("/business/parking/photo".equals(path)) {
			redirect.addFlashAttribute("error", UPLOAD_FAILED);
			return "redirect:/business/parking/dashboard";
		}
		redirect.addFlashAttribute("flash", UPLOAD_FAILED);
		return "redirect:/map";
	}

}
