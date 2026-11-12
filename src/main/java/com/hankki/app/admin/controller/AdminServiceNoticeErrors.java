package com.hankki.app.admin.controller;

import com.hankki.app.admin.security.AdminNoticeInterceptor;
import com.hankki.app.servicenotice.service.NoticeProblem;
import javax.servlet.http.HttpServletRequest;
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
import org.springframework.web.servlet.support.RequestContextUtils;

@ControllerAdvice(basePackageClasses = AdminServiceNoticeController.class)
public class AdminServiceNoticeErrors {
    private static final Logger log = LoggerFactory.getLogger(AdminServiceNoticeErrors.class);
    @ExceptionHandler(NoticeProblem.class)
    public String problem(NoticeProblem e, HttpServletRequest request, HttpServletResponse response, Model model) {
        return error(e.getStatus(), e.getMessage(), request, response, model);
    }
    @ExceptionHandler({IllegalArgumentException.class, BindException.class, ServletRequestBindingException.class, MethodArgumentTypeMismatchException.class})
    public String input(Exception e, HttpServletRequest request, HttpServletResponse response, Model model) {
        return error(400, e instanceof IllegalArgumentException ? e.getMessage() : "요청 값이 올바르지 않습니다. 입력을 확인해 주세요.", request, response, model);
    }
    @ExceptionHandler(DataAccessException.class)
    public String database(DataAccessException e, HttpServletRequest request, HttpServletResponse response, Model model) {
        log.warn("Admin notice database operation failed: {}", e.getClass().getSimpleName());
        model.addAttribute("databaseUnavailable", true);
        return error(503, "데이터베이스 작업을 완료하지 못했습니다. 연결과 관리자 테이블 구성을 확인해 주세요.", request, response, model);
    }
    private static String error(int status, String message, HttpServletRequest request, HttpServletResponse response, Model model) {
        String path=request.getRequestURI().substring(request.getContextPath().length());
        // Only fixed application paths are returned. Never trust returnUrl, Referer, or submitted model fields.
        String[][] destinations={
            {"/admin/points/settings","point-settings","포인트 설정으로"},
            {"/admin/points","points","포인트 관리로"},
            {"/admin/reviews/requests","reviews","업체 요청 목록으로"},
            {"/admin/reviews","reviews","리뷰 목록으로"},
            {"/admin/community","community","콘텐츠 목록으로"},
            {"/admin/suggestions","suggestions","건의 목록으로"},
            {"/admin/notices","notices","공지사항 목록으로"},
            {"/admin/member","member","회원 목록으로","/admin/member/list"},
            {"/admin/business/manager","business","업체 계정 목록으로","/admin/business/manager/list"},
            {"/admin/business","business","업체 신청 목록으로","/admin/business/application/list"},
            {"/admin/facility","facility","시설 목록으로","/admin/facility/list"},
            {"/admin/data","data","데이터 수집으로","/admin/data/list"},
            {"/admin/dashboard","dashboard","서비스 관리자 홈으로"}
        };
        String[] destination=destinations[destinations.length-1];
        for(String[] candidate:destinations) {
            if(path.equals(candidate[0]) || path.startsWith(candidate[0]+"/")) {destination=candidate;break;}
        }
        // A fourth value is the menu page when the matched prefix has no page of its own.
        String returnPath=destination.length>3?destination[3]:destination[0];

        // 관리자 확인(인터셉터)을 통과하지 못한 화면 이동은 관리자 화면 모양으로 보여 주지 않고 다른 곳으로 보낸다.
        // 로그인 안 함 → 로그인 화면(로그인 후 이 메뉴로 복귀), 관리자 아님 → 메인 지도와 안내.
        // Ajax 요청과 저장(POST) 요청은 화면 스크립트가 처리할 수 있게 상태 코드를 그대로 돌려준다.
        if(request.getAttribute(AdminNoticeInterceptor.MEMBER)==null && isPageNavigation(request)) {
            if(status==401) return "redirect:/auth/login?back="+returnPath;
            if(status==403) {
                RequestContextUtils.getOutputFlashMap(request).put("flash","서비스 관리자만 이용할 수 있어요.");
                return "redirect:/map";
            }
        }

        response.setStatus(status);
        model.addAttribute("errorMessage", message);
        model.addAttribute("pageTitle", "요청 확인");
        model.addAttribute("activeMenu",destination[1]);
        model.addAttribute("errorReturnPath",returnPath);
        model.addAttribute("errorReturnLabel",destination[2]);
        // returnPath is a fixed path above, so the login form's back value never echoes request input.
        if(status==401) model.addAttribute("errorLoginPath","/auth/login?back="+returnPath);
        model.addAttribute("dbConnected", false);
        return "admin/error";
    }
    /** 브라우저 주소창 · 링크로 화면을 여는 요청인지 (fetch · Ajax · 저장 요청은 제외) */
    private static boolean isPageNavigation(HttpServletRequest request) {
        String method=request.getMethod();
        String accept=request.getHeader("Accept");
        return ("GET".equals(method) || "HEAD".equals(method))
            && accept!=null && accept.contains("text/html")
            && request.getHeader("X-Requested-With")==null;
    }
}
