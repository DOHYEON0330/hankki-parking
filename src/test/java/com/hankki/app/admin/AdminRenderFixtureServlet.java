package com.hankki.app.admin;

import com.hankki.app.servicenotice.model.ServiceNoticeWriteRequest;
import java.io.IOException;
import javax.servlet.*;
import javax.servlet.http.*;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MvcResult;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

/** Test sources only: renders production controller models using isolated memory data.
 * No production login, shared DB, or write HTTP endpoint is available in this fixture. */
public class AdminRenderFixtureServlet extends HttpServlet {
    private static final long serialVersionUID=1L;
    private AdminDatabaseIntegrationTest fixture;
    private MockHttpSession session;
    @Override public void init() {
        fixture=new AdminDatabaseIntegrationTest(); fixture.setup();
        PointFixtureData.seed(fixture.jdbc);
        fixture.jdbc.update("INSERT INTO tblBusinessApplication(application_id,facility_id,member_id,place_type) VALUES (1,1,2,'RESTAURANT')");
        fixture.jdbc.update("INSERT INTO tblFacility(facility_id,facility_type,facility_name,address,operation_status) VALUES (902,'PARKING','화면 확인 주차장','서울 예시구 예시로 1','OPEN')");
        fixture.jdbc.update("INSERT INTO tblFacility(facility_id,facility_type,facility_name,address,operation_status) VALUES (903,'RESTAURANT','화면 확인 식당','서울 예시구 예시로 2','OPEN')");
        for(int id=903;id<=924;id++) fixture.jdbc.update("INSERT INTO tblMember(member_id,login_id,password_hash,nickname,member_name,email) VALUES (?,?,'unused',?,'테스트',?)",id,"view"+id,"화면"+id,"view"+id+"@example.invalid");
        DashboardFixtureData.seed(fixture.jdbc);
        session=new MockHttpSession();session.setAttribute("TEST_MEMBER_ID",1L);
        ServiceNoticeWriteRequest notice=new ServiceNoticeWriteRequest();notice.setTitle("화면 검증용 공지");notice.setContent("격리된 메모리 DB의 예시입니다. 실제 운영 자료가 아닙니다.");
        fixture.notices.create(1,notice);
        for(int id=2;id<=13;id++) fixture.jdbc.update("INSERT INTO tblPost(post_id,post_type,title,content) VALUES (?,'TEST','화면 확인 게시글','예시 원문')",id);
        for(int id=2;id<=12;id++) fixture.jdbc.update("INSERT INTO tblReview(review_id,facility_id,score,content) VALUES (?,1,4,'화면 확인 예시')",id);
    }
    @Override protected void doGet(HttpServletRequest request,HttpServletResponse response) throws ServletException,IOException {
        response.setHeader("Cache-Control","no-store");response.setHeader("X-Content-Type-Options","nosniff");
        String path=request.getRequestURI().substring(request.getContextPath().length());
        try {
            org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder builder=get(path).session(session);
            request.getParameterMap().forEach(builder::param);
            MvcResult result=fixture.mvc.perform(builder).andReturn();
            response.setStatus(result.getResponse().getStatus());
            if(result.getModelAndView()==null) {response.sendError(404);return;}
            result.getModelAndView().getModel().forEach(request::setAttribute);
            request.setAttribute("csrfToken",result.getRequest().getAttribute("csrfToken"));
            request.setAttribute("preview",true);request.setAttribute("dbConnected",false);
            request.getRequestDispatcher("/WEB-INF/views/"+result.getModelAndView().getViewName()+".jsp").forward(request,response);
        } catch(Exception e) {throw new ServletException("Read-only fixture rendering failed",e);}
    }
    @Override protected void doPost(HttpServletRequest request,HttpServletResponse response) throws IOException {response.sendError(405);}
    @Override protected void doPut(HttpServletRequest request,HttpServletResponse response) throws IOException {response.sendError(405);}
    @Override protected void doDelete(HttpServletRequest request,HttpServletResponse response) throws IOException {response.sendError(405);}
    @Override public void destroy() {if(fixture!=null)fixture.close();}
}
