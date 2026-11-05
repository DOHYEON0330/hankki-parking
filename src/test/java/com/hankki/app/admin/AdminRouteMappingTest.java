package com.hankki.app.admin;


import com.hankki.app.admin.controller.*;
import java.lang.reflect.Proxy;
import java.util.*;
import javax.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.StaticApplicationContext;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerExecutionChain;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import static org.junit.jupiter.api.Assertions.*;

/** Spring route resolution only, without calling controllers, authentication, or Oracle. */
class AdminRouteMappingTest {
    @Test void noticeAndReviewServletPrefixesResolveToDifferentControllers() throws Exception {
        try (StaticApplicationContext context = new StaticApplicationContext()) {
            context.getBeanFactory().registerSingleton("notice", new AdminServiceNoticeController(null));
            context.getBeanFactory().registerSingleton("review", new AdminContentController(null));
            context.getBeanFactory().registerSingleton("request", new AdminReviewActionRequestController(null));
            context.refresh();
            PathMatchConfigurer path = new PathMatchConfigurer();
            path.setUrlPathHelper(new org.springframework.web.util.UrlPathHelper());
            RequestMappingHandlerMapping mapping = new RequestMappingHandlerMapping();
            mapping.setApplicationContext(context);
            path.getUrlPathHelper().setAlwaysUseFullPath(true);
            mapping.setUrlPathHelper(path.getUrlPathHelper());
            mapping.afterPropertiesSet();
            expect(mapping, "/admin/notices", "/admin/notices", AdminServiceNoticeController.class, "list");
            expect(mapping, "/admin/notices/1", "/admin/notices", AdminServiceNoticeController.class, "detail");
            expect(mapping, "/admin/notices/new", "/admin/notices", AdminServiceNoticeController.class, "createForm");
            expect(mapping, "/admin/reviews", "/admin/reviews", AdminContentController.class, "list");
            expect(mapping, "/admin/reviews/1", "/admin/reviews", AdminContentController.class, "detail");
            expect(mapping, "/admin/reviews/requests", "/admin/reviews", AdminReviewActionRequestController.class, "list");
            expect(mapping, "/admin/reviews/requests/1", "/admin/reviews", AdminReviewActionRequestController.class, "detail");
        }
    }
    private static void expect(RequestMappingHandlerMapping mapping, String path, String servlet,
                               Class<?> type, String method) throws Exception {
        org.springframework.mock.web.MockHttpServletRequest request = new org.springframework.mock.web.MockHttpServletRequest("GET", "/hankki" + path);
        request.setContextPath("/hankki"); request.setServletPath(path);
        HandlerExecutionChain chain = mapping.getHandler(request);
        assertNotNull(chain, path);
        HandlerMethod handler = (HandlerMethod) chain.getHandler();
        assertEquals(type, handler.getBeanType(), path);
        assertEquals(method, handler.getMethod().getName(), path);
    }
}
