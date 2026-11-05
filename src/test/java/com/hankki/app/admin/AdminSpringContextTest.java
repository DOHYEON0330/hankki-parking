package com.hankki.app.admin;

import com.hankki.app.admin.security.AdminSessionIdentity;
import com.hankki.app.admin.security.ConfiguredSessionIdentity;
import com.hankki.app.admin.controller.AdminServiceNoticeErrors;
import com.hankki.app.servicenotice.service.NoticeProblem;
import com.hankki.app.facility.service.FacilityService;
import com.hankki.app.post.service.PostService;
import java.util.Map;
import java.util.UUID;
import javax.sql.DataSource;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.xml.XmlBeanDefinitionReader;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.FileSystemResourceLoader;
import org.springframework.mock.web.MockServletContext;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.support.GenericWebApplicationContext;
import org.springframework.web.context.support.XmlWebApplicationContext;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

/** Loads the real XML contexts and filter chain with an explicitly isolated test DataSource. */
class AdminSpringContextTest {
    @Test void productionContextsPreserveMapAndKeepUnconfiguredAdminClosed() throws Exception {
        MockServletContext servlet = new MockServletContext("src/main/webapp", new FileSystemResourceLoader());
        try (GenericWebApplicationContext root = new GenericWebApplicationContext();
             XmlWebApplicationContext mvcContext = new XmlWebApplicationContext()) {
            root.setServletContext(servlet);
            root.getEnvironment().getPropertySources().addFirst(new MapPropertySource("unconfiguredPoint", Map.of(
                "ADMIN_POINT_CANCELLATION_MODE","","ADMIN_POINT_REWARD_TRANSACTION_TYPE","",
                "ADMIN_POINT_CANCEL_TRANSACTION_TYPE","","ADMIN_POINT_CANCEL_SOURCE_TYPE","","ADMIN_POINT_TRANSACTION_ID_MODE","")));
            root.getEnvironment().getPropertySources().addFirst(new MapPropertySource("unconfiguredAdmin", Map.of(
                "ADMIN_SESSION_MEMBER_ID_ATTRIBUTE", "", "ADMIN_SERVICE_ROLE_ID", "", "ADMIN_SUGGESTION_TYPE", "",
                "ADMIN_NOTICE_ID_MODE", "", "ADMIN_REPLY_ID_MODE", "", "ADMIN_SUGGESTION_REPLY_MODE", "")));
            XmlBeanDefinitionReader reader = new XmlBeanDefinitionReader(root);
            reader.loadBeanDefinitions(new FileSystemResource("src/main/webapp/WEB-INF/spring/root-context.xml"));
            reader.loadBeanDefinitions(new FileSystemResource("src/main/webapp/WEB-INF/spring/security-context.xml"));
            JdbcDataSource memory = new JdbcDataSource();
            memory.setURL("jdbc:h2:mem:xml_" + UUID.randomUUID() + ";MODE=Oracle");
            root.registerBean("dataSource", DataSource.class, () -> memory);
            root.refresh();
            assertSame(memory,root.getBean(DataSource.class));
            assertInstanceOf(ConfiguredSessionIdentity.class,root.getBean(AdminSessionIdentity.class));
            assertTrue(AopUtils.isAopProxy(root.getBean(PostService.class)));
            assertFalse(root.containsBean("mapController"));
            mvcContext.setParent(root); mvcContext.setServletContext(servlet);
            mvcContext.setConfigLocation("/WEB-INF/spring/appServlet/servlet-context.xml"); mvcContext.refresh();
            assertSame(root.getBean(FacilityService.class),mvcContext.getBean(FacilityService.class));
            assertEquals(0,mvcContext.getBeanNamesForType(FacilityService.class).length);
            MockMvc mvc = MockMvcBuilders.webAppContextSetup(mvcContext)
                .addFilters(root.getBean(FilterChainProxy.class)).build();
            for (String path : new String[] {"/", "/map", "/index"}) {
                MvcResult map = mvc.perform(get(path)).andReturn();
                assertEquals(200,map.getResponse().getStatus(),path);
                assertEquals("map/index",map.getModelAndView().getViewName());
                assertNotNull(map.getModelAndView().getModel().get("time"));
            }
            MvcResult denied = mvc.perform(get("/admin/dashboard")).andReturn();
            assertEquals(503,denied.getResponse().getStatus());
            assertEquals("admin/error",denied.getModelAndView().getViewName());
            assertNotEquals(Boolean.TRUE,denied.getModelAndView().getModel().get("databaseUnavailable"));
            assertEquals("no-store",denied.getResponse().getHeader("Cache-Control"));
            assertFalse(root.getBean(com.hankki.app.point.service.PointService.class).isCancellationConfigured());
            assertEquals(503,mvc.perform(get("/admin/points/settings")).andReturn().getResponse().getStatus());
            assertEquals(503,mvc.perform(get("/admin/points")).andReturn().getResponse().getStatus());
            assertEquals(200,mvc.perform(get("/resources/css/admin/admin-reference.css")).andReturn().getResponse().getStatus());
            assertEquals(200,mvc.perform(get("/resources/css/common/layout.css")).andReturn().getResponse().getStatus());
        }
    }
    @Test void onlyDatabaseFailuresShowConnectionWarningAndNeverExposeDetails() {
        AdminServiceNoticeErrors advice=new AdminServiceNoticeErrors();
        ExtendedModelMap authModel=new ExtendedModelMap();
        MockHttpServletResponse authResponse=new MockHttpServletResponse();
        MockHttpServletRequest request=new MockHttpServletRequest("GET","/admin/points");
        advice.problem(new NoticeProblem(403,"권한 없음"),request,authResponse,authModel);
        assertEquals(403,authResponse.getStatus());
        assertNotEquals(Boolean.TRUE,authModel.get("databaseUnavailable"));
        ExtendedModelMap dbModel=new ExtendedModelMap();
        MockHttpServletResponse dbResponse=new MockHttpServletResponse();
        advice.database(new DataAccessResourceFailureException("private test-only connection detail"),request,dbResponse,dbModel);
        assertEquals(503,dbResponse.getStatus());
        assertEquals(Boolean.TRUE,dbModel.get("databaseUnavailable"));
        assertEquals("points",dbModel.get("activeMenu"));
        assertEquals("/admin/points",dbModel.get("errorReturnPath"));
        assertFalse(dbModel.get("errorMessage").toString().contains("private test-only"));
    }
}
