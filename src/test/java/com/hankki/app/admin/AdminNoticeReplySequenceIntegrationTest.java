package com.hankki.app.admin;

import com.hankki.app.inquiry.mapper.InquiryMapper;
import com.hankki.app.servicenotice.model.ServiceNoticeWriteRequest;
import com.hankki.app.servicenotice.service.NoticeProblem;
import java.util.Map;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/** H2-only sequence fixtures; shared Oracle sequence creation belongs to the DB implementer. */
class AdminNoticeReplySequenceIntegrationTest {
    AdminDatabaseIntegrationTest fixture;
    @BeforeEach void setup() {setup(Map.of());}
    private void setup(Map<String,Object> extra) {
        fixture=new AdminDatabaseIntegrationTest();
        java.util.Map<String,Object> properties=new java.util.HashMap<>(extra);
        properties.put("ADMIN_NOTICE_ID_MODE","SEQUENCE");properties.put("ADMIN_REPLY_ID_MODE","SEQUENCE");
        fixture.setup(properties);
        fixture.jdbc.execute("CREATE SEQUENCE SEQ_SERVICE_NOTICE START WITH 100001");
        fixture.jdbc.execute("CREATE SEQUENCE SEQ_SUGGESTION_REPLY START WITH 200001");
    }
    @AfterEach void close() {fixture.close();}

    @Test void noticesUseTheirOwnSequenceAndPreserveServerActor() {
        ServiceNoticeWriteRequest form=new ServiceNoticeWriteRequest();
        form.setTitle("sequence notice");form.setContent("sequence content");form.setUsableFlag("Y");
        long first=fixture.notices.create(1,form),second=fixture.notices.create(1,form);
        assertEquals(100001L,first);assertEquals(100002L,second);
        assertEquals(1L,fixture.notices.detail(1,first).getAdminMemberId());
        assertEquals(2,fixture.jdbc.queryForObject("SELECT COUNT(*) FROM tblServiceNotice",Integer.class));
    }

    @Test void officialReplyUsesReplySequenceAndRejectsDuplicateWithoutAnotherId() {
        String revision=fixture.inquiries.detail(1,1).getRevision();
        long id=fixture.inquiries.reply(1,1,"sequence reply",revision);
        assertEquals(200001L,id);
        assertEquals(409,assertThrows(NoticeProblem.class,()->fixture.inquiries.reply(1,1,"duplicate reply",revision)).getStatus());
        assertEquals(1,fixture.inquiries.replies(1,1).size());
        assertEquals(200002L,fixture.context.getBean(InquiryMapper.class).nextReplyId());
    }

    @Test void knownSequenceDoesNotEnableAnUnconfirmedReplyPolicy() {
        fixture.close();setup(Map.of("ADMIN_SUGGESTION_REPLY_MODE",""));
        assertFalse(fixture.inquiries.isReplyPolicyConfigured());
        String revision=fixture.inquiries.detail(1,1).getRevision();
        assertEquals(503,assertThrows(NoticeProblem.class,()->fixture.inquiries.reply(1,1,"blocked reply",revision)).getStatus());
        assertTrue(fixture.inquiries.replies(1,1).isEmpty());
        assertEquals(200001L,fixture.context.getBean(InquiryMapper.class).nextReplyId());
    }
}
