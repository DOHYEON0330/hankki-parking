package com.hankki.app.common.exception;

import javax.servlet.http.HttpServletRequest;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@ControllerAdvice
public class GlobalExceptionHandler {	// 컨트롤러에 닿기 전에 나는 오류를 안내로 바꾼다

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
