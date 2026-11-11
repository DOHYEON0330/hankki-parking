package com.hankki.app.admin;

import com.hankki.app.member.mapper.MyPageMapper;
import com.hankki.app.member.service.MemberService;
import com.hankki.app.point.mapper.PointGrantMapper;
import com.hankki.app.point.service.PointGrantService;
import com.hankki.app.review.mapper.UserReviewMapper;
import com.hankki.app.review.model.UserReviewLastDto;
import com.hankki.app.review.service.ReviewPhotoStorageService;
import com.hankki.app.review.service.UserReviewService;
import com.hankki.app.review.service.UserReviewChangeService;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.AnnotationTransactionAttributeSource;
import org.springframework.transaction.interceptor.TransactionInterceptor;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;
import static org.junit.jupiter.api.Assertions.*;

/** 실제 @Transactional 프록시로 리뷰 저장을 H2에서 확인한다. Oracle과 공유 DB는 건드리지 않는다.
 * findLastReview의 DATE 뺄셈은 H2에서 실행되지 않아 대체한다. 그 SQL은 Oracle 조회 점검으로 확인한다. */
class UserReviewWriteTest {
    private static final long FACILITY = 50, MEMBER = 50;
    @TempDir Path uploads;
    AdminDatabaseIntegrationTest fixture;
    UserReviewService service;
    UserReviewChangeService changes;
    UserReviewLastDto last;
    boolean failSummary;

    @BeforeEach void setup() {
        fixture = new AdminDatabaseIntegrationTest();
        fixture.setup();
        fixture.jdbc.execute("CREATE SEQUENCE seq_review START WITH 100");
        fixture.jdbc.execute("CREATE SEQUENCE seq_review_photo START WITH 100");
        fixture.jdbc.update("INSERT INTO tblMember(member_id,login_id,password_hash,nickname,member_name,email) VALUES (?,?,?,?,?,?)",
                MEMBER, "review_user", "hash", "리뷰회원", "리뷰회원", "review@test.local");
        fixture.jdbc.update("INSERT INTO tblFacility(facility_id,facility_type,facility_name) VALUES (?,'RESTAURANT','리뷰 식당')", FACILITY);
        UserReviewMapper real = fixture.context.getBean(UserReviewMapper.class);
        UserReviewMapper mapper = (UserReviewMapper) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[] {UserReviewMapper.class}, (self, method, args) -> {
                    if (method.getName().equals("findLastReview")) return last;
                    if (failSummary && method.getName().equals("findSummary")) throw new IllegalStateException("test summary failure");
                    try {
                        return method.invoke(real, args);
                    } catch (InvocationTargetException e) {
                        throw e.getCause();
                    }
                });
        UserReviewService target = new UserReviewService(mapper, new ReviewPhotoStorageService(fixture.context.getBean(com.hankki.app.common.mapper.UploadedImageMapper.class), uploads.toString()),
                new PointGrantService(fixture.context.getBean(PointGrantMapper.class)));
        ProxyFactory proxy = new ProxyFactory(target);
        proxy.setProxyTargetClass(true);
        proxy.addAdvice(new TransactionInterceptor(fixture.context.getBean(PlatformTransactionManager.class),
                new AnnotationTransactionAttributeSource()));
        service = (UserReviewService) proxy.getProxy();
        MemberService members = new MemberService(null, null, fixture.context.getBean(MyPageMapper.class), null, null);
        ProxyFactory changeProxy = new ProxyFactory(new UserReviewChangeService(mapper,
                new ReviewPhotoStorageService(fixture.context.getBean(com.hankki.app.common.mapper.UploadedImageMapper.class), uploads.toString()), members));
        changeProxy.setProxyTargetClass(true);
        changeProxy.addAdvice(new TransactionInterceptor(fixture.context.getBean(PlatformTransactionManager.class),
                new AnnotationTransactionAttributeSource()));
        changes = (UserReviewChangeService) changeProxy.getProxy();
    }
    @AfterEach void close() { fixture.close(); }

    @Test void failedPhotoRowRollsBackReviewAndRemovesFile() throws Exception {
        // tblReviewPhoto가 없는 스키마라 리뷰 저장 뒤의 사진 행 저장이 실패한다.
        assertThrows(RuntimeException.class, () -> service.write(FACILITY, MEMBER, 5, "맛있어요", photo()));
        assertEquals(0, reviewCount());
        assertEquals(0, fileCount());
        assertEquals(0, pointRows());
        assertEquals(0, balance());
    }

    @Test void grantsPolicyPointsOnceWithTheReview() throws Exception {
        createPhotoTable();
        policy();
        java.sql.Timestamp profileEditedAt = java.sql.Timestamp.valueOf("2026-01-02 03:04:05");
        fixture.jdbc.update("UPDATE tblMember SET updated_at=?,updated_by=1 WHERE member_id=?", profileEditedAt, MEMBER);
        assertEquals(1, service.write(FACILITY, MEMBER, 4, "맛있어요", photo()).getReviewCount().intValue());
        assertEquals(1, pointRows());
        assertEquals(10, balance());
        assertEquals(profileEditedAt, fixture.jdbc.queryForObject("SELECT updated_at FROM tblMember WHERE member_id=?", java.sql.Timestamp.class, MEMBER));
        assertEquals(1L, fixture.jdbc.queryForObject("SELECT updated_by FROM tblMember WHERE member_id=?", Long.class, MEMBER));
    }

    @Test void photoFailureAlsoRollsBackThePointGrant() throws Exception {
        policy();
        assertThrows(RuntimeException.class, () -> service.write(FACILITY, MEMBER, 5, "맛있어요", photo()));
        assertEquals(0, reviewCount());
        assertEquals(0, pointRows());
        assertEquals(0, balance());
    }

    @Test void savesReviewWithPhotoAndStopsWhileThirtyDayRuleApplies() throws Exception {
        createPhotoTable();
        assertEquals(1, service.write(FACILITY, MEMBER, 4, "맛있어요", photo()).getReviewCount().intValue());
        assertEquals(1, reviewCount());
        assertEquals(1, fixture.jdbc.queryForObject("SELECT COUNT(*) FROM tblReviewPhoto", Integer.class));
        last = new UserReviewLastDto();
        last.setReviewId(100L);
        last.setRemainDays(5);
        assertThrows(IllegalStateException.class, () -> service.write(FACILITY, MEMBER, 5, "또 왔어요", null));
        assertEquals(1, reviewCount());
    }

    @Test void summaryFailureRollsBackReviewPhotoAndPointsAndRemovesNewFile() throws Exception {
        createPhotoTable();
        policy();
        failSummary = true;
        assertThrows(IllegalStateException.class, () -> service.write(FACILITY, MEMBER, 5, "새 리뷰", photo()));
        assertRolledBack();
    }

    @Test void updateSummaryFailurePreservesOriginalReviewAndPhoto() throws Exception {
        createPhotoTable();
        service.write(FACILITY, MEMBER, 4, "원래 리뷰", photo());
        String originalPath = fixture.jdbc.queryForObject("SELECT file_path FROM tblReviewPhoto WHERE review_id=100", String.class);
        failSummary = true;
        assertThrows(IllegalStateException.class, () -> changes.update(100L, MEMBER, 2, "바꾼 리뷰", photo(), false));
        assertEquals("원래 리뷰", fixture.jdbc.queryForObject("SELECT content FROM tblReview WHERE review_id=100", String.class));
        assertEquals(4, fixture.jdbc.queryForObject("SELECT score FROM tblReview WHERE review_id=100", Integer.class));
        assertEquals(1, fixture.jdbc.queryForObject("SELECT COUNT(*) FROM tblReviewPhoto WHERE review_id=100 AND usable_flag='Y'", Integer.class));
        assertEquals(1, fixture.jdbc.queryForObject("SELECT COUNT(*) FROM tblReviewPhoto WHERE review_id=100", Integer.class));
        assertEquals(1, fileCount());
        assertEquals(1, imageRows(originalPath));
    }

    @Test void successfulUpdateKeepsNewFileAfterCommit() throws Exception {
        createPhotoTable();
        service.write(FACILITY, MEMBER, 4, "원래 리뷰", photo());
        assertEquals(1, changes.update(100L, MEMBER, 5, "바꾼 리뷰", photo(), false).getReviewCount().intValue());
        assertEquals("바꾼 리뷰", fixture.jdbc.queryForObject("SELECT content FROM tblReview WHERE review_id=100", String.class));
        String activePath = fixture.jdbc.queryForObject("SELECT file_path FROM tblReviewPhoto WHERE review_id=100 AND usable_flag='Y'", String.class);
        assertEquals(1, imageRows(activePath));
        assertEquals(2, fileCount()); // 기존 사진 보관 정책은 유지한다.
    }

    @Test void failureAtCommitStageAlsoRollsBackAndRemovesNewFile() throws Exception {
        createPhotoTable();
        policy();
        MockMultipartFile image = photo();
        TransactionTemplate transaction = new TransactionTemplate(fixture.context.getBean(PlatformTransactionManager.class));
        assertThrows(IllegalStateException.class, () -> transaction.execute(status -> {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override public void beforeCommit(boolean readOnly) {
                    throw new IllegalStateException("test failure before commit");
                }
            });
            assertEquals(1, service.write(FACILITY, MEMBER, 5, "새 리뷰", image).getReviewCount().intValue());
            try { assertEquals(1, fileCount()); }
            catch (Exception e) { throw new IllegalStateException(e); }
            return null;
        }));
        assertRolledBack();
    }

    private void assertRolledBack() throws Exception {
        assertEquals(0, reviewCount());
        assertEquals(0, fixture.jdbc.queryForObject("SELECT COUNT(*) FROM tblReviewPhoto", Integer.class));
        assertEquals(0, pointRows());
        assertEquals(0, balance());
        assertEquals(0, fileCount());
    }

    private long fileCount() {	// 사진은 DB에 저장한다
        return fixture.jdbc.queryForObject("SELECT COUNT(*) FROM tblUploadedImage", Long.class);
    }
    private int imageRows(String path) {
        return fixture.jdbc.queryForObject("SELECT COUNT(*) FROM tblUploadedImage WHERE file_path=?", Integer.class, path);
    }

    private void policy() {
        fixture.jdbc.execute("CREATE SEQUENCE seq_point_transaction START WITH 500");
        fixture.jdbc.update("INSERT INTO tblPointRewardType(reward_type_id,reward_type) VALUES (900,'REVIEW')");
        fixture.jdbc.update("INSERT INTO tblPointPolicy(policy_id,reward_type_id,point_amount,limit_amount,limit_period) VALUES (900,900,10,100,'DAILY')");
    }
    private int pointRows() {
        return fixture.jdbc.queryForObject("SELECT COUNT(*) FROM tblPointTransaction WHERE member_id=?", Integer.class, MEMBER);
    }
    private int balance() {
        return fixture.jdbc.queryForObject("SELECT point_balance FROM tblMember WHERE member_id=?", Integer.class, MEMBER);
    }
    private int reviewCount() {
        return fixture.jdbc.queryForObject("SELECT COUNT(*) FROM tblReview WHERE facility_id=?", Integer.class, FACILITY);
    }
    private void createPhotoTable() {
        fixture.jdbc.execute("CREATE TABLE tblReviewPhoto (photo_id NUMBER(19) PRIMARY KEY, review_id NUMBER(19) NOT NULL,"
                + " file_name VARCHAR2(200), file_path VARCHAR2(500), file_type VARCHAR2(100), file_size NUMBER(19),"
                + " sort_order NUMBER(3), created_at DATE, usable_flag CHAR(1), created_by NUMBER(19), updated_at DATE, updated_by NUMBER(19))");
    }
    private MockMultipartFile photo() throws Exception {
        ByteArrayOutputStream png = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB), "png", png);
        return new MockMultipartFile("photo", "a.png", "image/png", png.toByteArray());
    }
}
