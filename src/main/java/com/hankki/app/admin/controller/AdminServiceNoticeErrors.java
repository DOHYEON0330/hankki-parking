package com.hankki.app.admin.controller;

import com.hankki.app.servicenotice.service.NoticeProblem;
import javax.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.validation.BindException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@ControllerAdvice(basePackageClasses = AdminServiceNoticeController.class)
public class AdminServiceNoticeErrors {
    private static final Logger log = LoggerFactory.getLogger(AdminServiceNoticeErrors.class);
    @ExceptionHandler(NoticeProblem.class)
    public String problem(NoticeProblem e, HttpServletResponse response, Model model) {
        return error(e.getStatus(), e.getMessage(), response, model);
    }
    @ExceptionHandler({IllegalArgumentException.class, BindException.class, ServletRequestBindingException.class, MethodArgumentTypeMismatchException.class})
    public String input(Exception e, HttpServletResponse response, Model model) {
        return error(400, e instanceof IllegalArgumentException ? e.getMessage() : "요청 값이 올바르지 않습니다. 입력을 확인해 주세요.", response, model);
    }
    @ExceptionHandler(DataAccessException.class)
    public String database(DataAccessException e, HttpServletResponse response, Model model) {
        log.warn("Admin notice database operation failed: {}", e.getClass().getSimpleName());
        model.addAttribute("databaseUnavailable", true);
        return error(503, "데이터베이스 작업을 완료하지 못했습니다. 연결과 관리자 테이블 구성을 확인해 주세요.", response, model);
    }
    private static String error(int status, String message, HttpServletResponse response, Model model) {
        response.setStatus(status);
        model.addAttribute("errorMessage", message);
        model.addAttribute("pageTitle", "요청 확인"); model.addAttribute("activeMenu", "notices");
        model.addAttribute("dbConnected", false);
        return "admin/error";
    }
}
