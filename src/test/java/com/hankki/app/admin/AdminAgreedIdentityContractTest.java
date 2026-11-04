package com.hankki.app.admin;

import com.hankki.app.point.model.PointPolicy;
import com.hankki.app.point.service.PointService;
import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.*;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MvcResult;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

/** Agreed memberId(Long)/role4, using isolated H2 and MockMvc; not the team's real login. */
class AdminAgreedIdentityContractTest {
    AdminDatabaseIntegrationTest fixture;

    @BeforeEach void setup() {
        fixture=new AdminDatabaseIntegrationTest();
        fixture.setup(Map.of("ADMIN_SESSION_MEMBER_ID_ATTRIBUTE","memberId","ADMIN_SERVICE_ROLE_ID","4"));
        fixture.jdbc.update("UPDATE tblAuth SET role_id=4 WHERE member_id=1");
        PointFixtureData.seed(fixture.jdbc);
    }
    @AfterEach void close() {fixture.close();}

    @Test void agreedLongAndRole4AllowPolicyReadAndCsrfProtectedUpdate() throws Exception {
        MockHttpSession session=admin();
        MvcResult page=fixture.mvc.perform(get("/admin/points/settings").session(session)).andReturn();
        assertEquals(200,page.getResponse().getStatus());
        PointPolicy before=fixture.context.getBean(PointService.class).policies(1).get(0);
        MvcResult saved=fixture.mvc.perform(post("/admin/points/settings/1").session(session)
            .param("_csrf",(String)page.getRequest().getAttribute("csrfToken"))
            .param("pointAmount","75").param("limitAmount","500").param("usableFlag","Y")
            .param("revision",before.getRevision()).param("updatedBy","2")).andReturn();
        assertEquals(302,saved.getResponse().getStatus());
        assertEquals(new BigDecimal("75"),fixture.jdbc.queryForObject("SELECT point_amount FROM tblPointPolicy WHERE policy_id=1",BigDecimal.class));
        assertEquals(1L,fixture.jdbc.queryForObject("SELECT updated_by FROM tblPointPolicy WHERE policy_id=1",Long.class));
    }

    @Test void displayAuthAndWrongMemberIdTypesCannotAuthenticate() throws Exception {
        for(Object value:new Object[]{Integer.valueOf(1),"1",Map.of("memberId",1L)}) {
            MockHttpSession session=new MockHttpSession();session.setAttribute("memberId",value);
            session.setAttribute("auth",Map.of("memberId",1L,"role_id",4));
            assertEquals(401,fixture.mvc.perform(get("/admin/points").session(session)).andReturn().getResponse().getStatus());
        }
        MockHttpSession displayOnly=new MockHttpSession();displayOnly.setAttribute("auth",Map.of("memberId",1L,"role_id",4));
        assertEquals(401,fixture.mvc.perform(get("/admin/points").session(displayOnly)).andReturn().getResponse().getStatus());
    }

    @Test void restaurantParkingAndHistoricalFixtureRolesCannotBecomeServiceAdmin() throws Exception {
        for(int role:new int[]{2,3,9001}) {
            fixture.jdbc.update("UPDATE tblAuth SET role_id=? WHERE member_id=1",role);
            assertEquals(403,fixture.mvc.perform(get("/admin/points").session(admin())).andReturn().getResponse().getStatus());
        }
    }

    @Test void revokedRoleRejectsAnAlreadyOpenPolicyFormWithoutWrites() throws Exception {
        MockHttpSession session=admin();
        MvcResult page=fixture.mvc.perform(get("/admin/points/settings").session(session)).andReturn();
        PointPolicy before=fixture.context.getBean(PointService.class).policies(1).get(0);
        fixture.jdbc.update("DELETE FROM tblAuth WHERE member_id=1");
        MvcResult denied=fixture.mvc.perform(post("/admin/points/settings/1").session(session)
            .param("_csrf",(String)page.getRequest().getAttribute("csrfToken"))
            .param("pointAmount","75").param("limitAmount","500").param("usableFlag","Y")
            .param("revision",before.getRevision())).andReturn();
        assertEquals(403,denied.getResponse().getStatus());
        assertEquals(new BigDecimal("50"),fixture.jdbc.queryForObject("SELECT point_amount FROM tblPointPolicy WHERE policy_id=1",BigDecimal.class));
    }

    @Test void agreementDoesNotIntroduceProductionConfigurationDefaults() throws Exception {
        fixture.close();
        fixture.setup(Map.of("ADMIN_SESSION_MEMBER_ID_ATTRIBUTE","","ADMIN_SERVICE_ROLE_ID",""));
        assertEquals(503,fixture.mvc.perform(get("/admin/points").session(admin())).andReturn().getResponse().getStatus());
    }

    private static MockHttpSession admin() {
        MockHttpSession session=new MockHttpSession();session.setAttribute("memberId",1L);return session;
    }
}
