package com.hankki.app.admin;

import com.hankki.app.inquiry.mapper.UserInquiryMapper;
import com.hankki.app.inquiry.model.InquiryWriteRequest;
import com.hankki.app.inquiry.model.UserInquiryDto;
import com.hankki.app.inquiry.service.UserInquiryService;
import com.hankki.app.post.mapper.UserPostMapper;
import com.hankki.app.post.model.PostWriteRequest;
import com.hankki.app.post.model.UserCommentDto;
import com.hankki.app.post.model.UserPostDto;
import com.hankki.app.post.service.UserPostService;
import java.lang.reflect.Proxy;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UserInputRegressionTest {
    @Test void deletedOrHiddenParentPreventsCommentChanges() {
        AdminDatabaseIntegrationTest fixture = new AdminDatabaseIntegrationTest();
        fixture.setup();
        try {
            fixture.jdbc.update("INSERT INTO tblPost(post_id,post_type,title,content,created_by) VALUES (950,'QUESTION','test','test',2)");
            fixture.jdbc.update("INSERT INTO tblComment(comment_id,post_id,content,created_by) VALUES (951,950,'before',2)");
            UserPostMapper mapper = fixture.context.getBean(UserPostMapper.class);
            UserCommentDto comment = new UserCommentDto();
            comment.setCommentId(951L); comment.setPostId(950L); comment.setContent("allowed");
            assertEquals(1, mapper.updateComment(comment,2L));
            fixture.jdbc.update("UPDATE tblPost SET usable_flag='N' WHERE post_id=950");
            comment.setContent("denied");
            assertEquals(0, mapper.updateComment(comment,2L));
            assertEquals(0, mapper.deleteComment(comment,2L));
            fixture.jdbc.update("UPDATE tblPost SET usable_flag='Y',hidden_flag='Y' WHERE post_id=950");
            assertEquals(0, mapper.updateComment(comment,2L));
            assertEquals(0, mapper.deleteComment(comment,2L));
            assertEquals("allowed",fixture.jdbc.queryForObject("SELECT content FROM tblComment WHERE comment_id=951",String.class));
        } finally { fixture.close(); }
    }

    @Test void blockedAuthorPostAndCommentStayVisibleWithMark() {	// 차단돼도 글은 남기고 작성자에 표식만 붙인다
        AdminDatabaseIntegrationTest fixture = new AdminDatabaseIntegrationTest();
        fixture.setup();
        try {
            fixture.jdbc.execute("ALTER TABLE tblPost ADD COLUMN IF NOT EXISTS view_count NUMBER(10) DEFAULT 0");	// 관리자 시험 스키마에 없는 이용자 화면 칸
            fixture.jdbc.update("INSERT INTO tblPost(post_id,member_id,post_type,title,content,created_by) VALUES (960,2,'QUESTION','t','t',2)");
            fixture.jdbc.update("INSERT INTO tblComment(comment_id,post_id,content,created_by) VALUES (961,960,'c',2)");
            UserPostMapper mapper = fixture.context.getBean(UserPostMapper.class);
            assertEquals("N", mapper.findVisiblePost(960L).getAuthorBlockedFlag());
            fixture.jdbc.update("UPDATE tblMember SET blocked_flag='Y' WHERE member_id=2");
            assertEquals("Y", mapper.findVisiblePost(960L).getAuthorBlockedFlag());
            assertEquals("Y", mapper.findComments(960L).get(0).getAuthorBlockedFlag());
            assertEquals("Y", mapper.findVisiblePosts("QUESTION", 1, 10).stream().filter(x -> x.getPostId() == 960L).findFirst().get().getAuthorBlockedFlag());
        } finally { fixture.close(); }
    }

    @Test void postAndCommentLengthUseBrowserLineEndings() {
        final UserPostDto[] saved = new UserPostDto[1];
        final UserCommentDto[] savedComment = new UserCommentDto[1];
        UserPostMapper mapper = (UserPostMapper) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{UserPostMapper.class}, (self, method, args) -> {
                    if (method.getName().startsWith("next")) return 100L;
                    if (method.getName().equals("insertPost")) { saved[0]=(UserPostDto)args[0]; return 1; }
                    if (method.getName().equals("insertComment")) { savedComment[0]=(UserCommentDto)args[0]; return 1; }
                    throw new UnsupportedOperationException(method.getName());
                });
        UserPostService service = new UserPostService(mapper);
        PostWriteRequest request = new PostWriteRequest(); request.setType("share"); request.setTitle("title");
        request.setContent("가".repeat(2499)+"\r\n"+"나".repeat(2500));
        service.createPost(2L,request);
        assertEquals(5000,saved[0].getContent().length()); assertFalse(saved[0].getContent().contains("\r"));
        assertTrue(service.createComment(2L,950L,null,"가".repeat(499)+"\r\n"+"나".repeat(500)));
        assertEquals(1000,savedComment[0].getContent().length());
    }

    @Test void inquiryLengthUsesBrowserLineEndings() {
        final UserInquiryDto[] saved = new UserInquiryDto[1];
        UserInquiryMapper mapper = (UserInquiryMapper) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{UserInquiryMapper.class}, (self, method, args) -> {
                    if (method.getName().equals("nextInquiryId")) return 100L;
                    if (method.getName().equals("insertInquiry")) { saved[0]=(UserInquiryDto)args[0]; return 1; }
                    throw new UnsupportedOperationException(method.getName());
                });
        InquiryWriteRequest request = new InquiryWriteRequest(); request.setTitle("title");
        request.setContent("가".repeat(2499)+"\r\n"+"나".repeat(2500));
        new UserInquiryService(mapper).createInquiry(2L,request);
        assertEquals(5000,saved[0].getContent().length());
        assertFalse(saved[0].getContent().contains("\r"));
    }
}
