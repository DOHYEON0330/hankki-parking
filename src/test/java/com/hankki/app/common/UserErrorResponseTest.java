package com.hankki.app.common;

import com.hankki.app.common.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.view.InternalResourceViewResolver;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.junit.jupiter.api.Assertions.*;

class UserErrorResponseTest {
    MockMvc mvc;
    @BeforeEach void setup() {
        InternalResourceViewResolver views = new InternalResourceViewResolver();
        views.setPrefix("/WEB-INF/views/"); views.setSuffix(".jsp");
        mvc = MockMvcBuilders.standaloneSetup(new FaultController())
                .setControllerAdvice(new GlobalExceptionHandler()).setViewResolvers(views).build();
    }
    @Test void apiFailureReturnsGenericJsonWithoutSqlDetails() throws Exception {
        MvcResult result = mvc.perform(get("/map/facilities")).andReturn();
        assertEquals(500, result.getResponse().getStatus());
        assertTrue(result.getResponse().getContentType().contains("application/json"));
        assertFalse(result.getResponse().getContentAsString().contains("ORA-"));
        assertFalse(result.getResponse().getContentAsString().contains("private_table"));
        assertTrue(result.getResponse().getContentAsString().contains("message"));
    }
    @Test void pageFailureUsesGenericErrorView() throws Exception {
        MvcResult result = mvc.perform(get("/page").accept(MediaType.TEXT_HTML)).andReturn();
        assertEquals(500, result.getResponse().getStatus());
        assertEquals("error", result.getModelAndView().getViewName());
        assertFalse(result.getModelAndView().getModel().containsKey("exception"));
    }
    @Test void malformedParameterRemainsBadRequest() throws Exception {
        assertEquals(400, mvc.perform(get("/number").param("value","bad")).andReturn().getResponse().getStatus());
    }
    @Test void unsupportedMethodRemainsMethodNotAllowed() throws Exception {
        MvcResult result = mvc.perform(post("/number")).andReturn();
        assertEquals(405, result.getResponse().getStatus());
        assertTrue(result.getResponse().getHeader("Allow").contains("GET"));
    }
    @Test void malformedPageParameterUsesErrorPageNotJson() throws Exception {
        MvcResult result = mvc.perform(get("/number").param("value","bad").accept(MediaType.TEXT_HTML)).andReturn();
        assertEquals(400, result.getResponse().getStatus());
        assertEquals("", result.getResponse().getContentAsString());
    }
    @Test void malformedFetchParameterStaysJson() throws Exception {
        MvcResult result = mvc.perform(get("/member/mypage/points").param("before","bad")).andReturn();
        assertEquals(400, result.getResponse().getStatus());
        assertTrue(result.getResponse().getContentAsString().contains("message"));
    }
    @Test void unsupportedMethodOnPageKeepsAllowHeader() throws Exception {
        MvcResult result = mvc.perform(post("/number").accept(MediaType.TEXT_HTML)).andReturn();
        assertEquals(405, result.getResponse().getStatus());
        assertTrue(result.getResponse().getHeader("Allow").contains("GET"));
        assertEquals("", result.getResponse().getContentAsString());
    }
    @Test void explicitNotFoundStatusIsPreserved() throws Exception {
        assertEquals(404, mvc.perform(get("/status")).andReturn().getResponse().getStatus());
    }

    @Controller
    @Profile("user-regression-test-only")
    static class FaultController {
        @GetMapping({"/map/facilities","/page"}) @ResponseBody
        public String failure() { throw new IllegalStateException("ORA-00942: private_table"); }
        @GetMapping("/number") @ResponseBody
        public String number(@RequestParam("value") int value) { return String.valueOf(value); }
        @GetMapping("/member/mypage/points") @ResponseBody
        public String points(@RequestParam("before") long before) { return String.valueOf(before); }
        @GetMapping("/status") @ResponseBody
        public String missing() { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "private details"); }
    }
}
