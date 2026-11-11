package com.hankki.app.servicenotice;

import com.hankki.app.servicenotice.model.*;
import com.hankki.app.servicenotice.mapper.ServiceNoticeMapper;
import com.hankki.app.admin.security.AdminAuthorization;
import com.hankki.app.servicenotice.service.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;
import static org.junit.jupiter.api.Assertions.*;

/** In-memory collaborator tests only; not evidence of Oracle CRUD. */
class ServiceNoticeServiceTest {
    @Test void everyOperationRejectsRevokedOrBlockedActorBeforeReadingContent() {
        Stub mapper = new Stub(); mapper.allowed = 0;
        ServiceNoticeService service = service(mapper);
        ServiceNoticeWriteRequest form = form();
        List<Runnable> operations = Arrays.asList(() -> service.authorize(7), () -> service.list(7, new ServiceNoticeQuery()),
                () -> service.detail(7, 1), () -> service.create(7, form), () -> service.update(7, 1, form),
                () -> service.visibility(7, 1, "N", "revision"));
        for (Runnable operation : operations) assertEquals(403, assertThrows(NoticeProblem.class, operation::run).getStatus());
        assertEquals(6, mapper.authCalls);
        assertEquals(0, mapper.dataCalls);
    }
    @Test void unsetRoleAndIdContractsDoNotEnableAccessOrInsert() {
        Stub mapper = new Stub();
        assertEquals(503, assertThrows(NoticeProblem.class, () -> new AdminAuthorization(mapper, null).requireAdmin(7)).getStatus());
        ServiceNoticeService service = new ServiceNoticeService(mapper, new AdminAuthorization(mapper, "9001"), new ConfiguredNoticeIdGenerator(null));
        assertEquals(503, assertThrows(NoticeProblem.class, () -> service.create(7, form())).getStatus());
        assertEquals(0, mapper.inserts);
    }
    @Test void missingCreationContractDoesNotPreventVerifiedExistingNoticeEdits() {
        for (String mode : Arrays.asList(null, "", "random_long", " RANDOM_LONG")) {
            Stub mapper = new Stub(); mapper.row = row();
            ServiceNoticeService service = new ServiceNoticeService(mapper, new AdminAuthorization(mapper, "9001"), new ConfiguredNoticeIdGenerator(mode));
            assertFalse(service.isCreationConfigured());
            assertEquals(503, assertThrows(NoticeProblem.class, () -> service.create(7, form())).getStatus());
            assertEquals(0, mapper.inserts); assertEquals(0, mapper.dataCalls);
            ServiceNoticeWriteRequest form = form(); form.setRevision(NoticeRevision.of(mapper.row));
            service.update(7, 1, form);
            service.visibility(7, 1, "Y", NoticeRevision.of(mapper.row));
            assertEquals(1, mapper.updates); assertEquals(1, mapper.visibilityUpdates);
            assertEquals(3L, mapper.row.getAdminMemberId()); assertEquals(7L, mapper.row.getUpdatedBy());
        }
        assertTrue(new ConfiguredNoticeIdGenerator("RANDOM_LONG").isConfigured());
        assertTrue(service(new Stub()).isCreationConfigured());
    }
    @Test void validatesUnicodeLimitsAndRejectsBlankOrUnexpectedState() {
        ServiceNoticeWriteRequest f = form(); f.setTitle("\u00a0 \t"); f.setContent("\n"); f.setUsableFlag("PUBLIC");
        assertEquals(Set.of("title", "content", "usableFlag"), f.validate().keySet());
        f = form(); f.setTitle("가".repeat(201)); assertTrue(f.validate().containsKey("title"));
        f = form(); f.setContent("가".repeat(10001)); assertTrue(f.validate().containsKey("content"));
        f = form(); f.setTitle("\uD800"); assertTrue(f.validate().containsKey("title"));
        f = form(); f.setTitle("🍚".repeat(50)); assertTrue(f.validate().isEmpty());
        f = form(); f.setTitle("🍚".repeat(51)); assertTrue(f.validate().containsKey("title"));
        f = form(); f.setTitle("가".repeat(66)+"ab"); assertTrue(f.validate().isEmpty());
        f = form(); f.setTitle("가".repeat(67)); assertTrue(f.validate().containsKey("title"));
    }
    @Test void invalidInputDoesNotReachWrites() {
        Stub mapper = new Stub(); ServiceNoticeWriteRequest f = form(); f.setContent("");
        assertThrows(IllegalArgumentException.class, () -> service(mapper).create(7, f));
        assertEquals(0, mapper.inserts);
    }
    @Test void registrationUsesVerifiedActorAndRecoversFromIdCollision() {
        Stub mapper = new Stub(); mapper.collisions = 1;
        long id = service(mapper).create(7, form());
        assertEquals(102, id); assertEquals(2, mapper.inserts);
        assertEquals(7L, mapper.row.getAdminMemberId()); assertEquals(7L, mapper.row.getCreatedBy());
        assertEquals("안내", mapper.row.getTitle()); assertEquals("N", mapper.row.getUsableFlag());
    }
    @Test void pageIsClampedAndFilterUsedForBothQueries() {
        Stub mapper = new Stub(); mapper.total = 11;
        ServiceNoticeQuery q = new ServiceNoticeQuery(); q.setQ("  100%_  "); q.setStatus("N"); q.setPage(Integer.MAX_VALUE);
        ServiceNoticePage page = service(mapper).list(7, q);
        assertEquals(2, page.getPage()); assertEquals(2, page.getTotalPages());
        assertEquals(10, mapper.offset); assertEquals(20, mapper.end);
        assertSame(q, mapper.countQuery); assertSame(q, mapper.searchQuery); assertEquals("100%_", q.getQ());
    }
    @Test void sameSecondConflictPreservesExistingContent() {
        Stub mapper = new Stub(); mapper.row = row(); String revision = NoticeRevision.of(mapper.row);
        mapper.row.setContent("다른 관리자가 먼저 저장한 내용");
        ServiceNoticeWriteRequest f = form(); f.setRevision(revision);
        assertEquals(409, assertThrows(NoticeProblem.class, () -> service(mapper).update(7, 1, f)).getStatus());
        assertEquals(0, mapper.updates); assertEquals("다른 관리자가 먼저 저장한 내용", mapper.row.getContent());
    }
    @Test void updateAndHidePreserveOriginalAuthorAndText() {
        Stub mapper = new Stub(); mapper.row = row(); ServiceNoticeWriteRequest f = form(); f.setRevision(NoticeRevision.of(mapper.row));
        service(mapper).update(7, 1, f);
        assertEquals(3L, mapper.row.getAdminMemberId()); assertEquals(7L, mapper.row.getUpdatedBy());
        String title = mapper.row.getTitle(), content = mapper.row.getContent();
        service(mapper).visibility(7, 1, "Y", NoticeRevision.of(mapper.row));
        assertEquals(title, mapper.row.getTitle()); assertEquals(content, mapper.row.getContent());
        assertEquals("Y", mapper.row.getUsableFlag()); assertEquals(1, mapper.visibilityUpdates);
    }
    @Test void missingRowsAndUnconfirmedWritesAreErrors() {
        Stub mapper = new Stub(); ServiceNoticeService s = service(mapper);
        assertEquals(404, assertThrows(NoticeProblem.class, () -> s.detail(7, 99)).getStatus());
        assertEquals(404, assertThrows(NoticeProblem.class, () -> s.visibility(7, 99, "N", "x")).getStatus());
        mapper.insertResult = 0;
        assertEquals(409, assertThrows(NoticeProblem.class, () -> s.create(7, form())).getStatus());
    }
    static ServiceNoticeWriteRequest form() { ServiceNoticeWriteRequest f = new ServiceNoticeWriteRequest(); f.setTitle("  안내  "); f.setContent("공지 내용"); return f; }
    static ServiceNoticeDto row() { ServiceNoticeDto n = new ServiceNoticeDto(); n.setNoticeId(1L); n.setAdminMemberId(3L); n.setCreatedBy(3L); n.setTitle("원래 제목"); n.setContent("원래 내용"); n.setUsableFlag("Y"); return n; }
    static ServiceNoticeService service(Stub mapper) {
        AtomicLong ids = new AtomicLong(100);
        return new ServiceNoticeService(mapper, new AdminAuthorization(mapper, "9001"), ids::incrementAndGet);
    }
    static class Stub implements ServiceNoticeMapper {
        @Override public long nextNoticeId() { throw new UnsupportedOperationException("This unit test supplies its own ID generator"); }
        int allowed = 1, authCalls, dataCalls, inserts, updates, visibilityUpdates, collisions, insertResult = 1;
        long total, offset, end; ServiceNoticeDto row; ServiceNoticeQuery countQuery, searchQuery;
        public int countAuthorizedAdmin(long id, long role) { authCalls++; return allowed; }
        public long count(ServiceNoticeQuery q) { dataCalls++; countQuery = q; return total; }
        public List<ServiceNoticeDto> search(ServiceNoticeQuery q, long o, long e) { dataCalls++; searchQuery = q; offset = o; end = e; return Collections.emptyList(); }
        public long countPublic() { return 0; }
        public List<ServiceNoticeDto> searchPublic(long o, long e) { return Collections.emptyList(); }
        public ServiceNoticeDto findPublic(long id) { return null; }
        public ServiceNoticeDto findNewerPublic(java.sql.Timestamp createdAt, long id) { return null; }
        public ServiceNoticeDto findOlderPublic(java.sql.Timestamp createdAt, long id) { return null; }
        public ServiceNoticeDto find(long id) { dataCalls++; return row; }
        public ServiceNoticeDto lock(long id) { dataCalls++; return row; }
        public int insert(ServiceNoticeDto n) { dataCalls++; inserts++; if (collisions-- > 0) throw new DuplicateKeyException("test collision"); row = n; return insertResult; }
        public int update(ServiceNoticeDto n) { dataCalls++; updates++; row = n; return 1; }
        public int updateVisibility(ServiceNoticeDto n) { dataCalls++; visibilityUpdates++; row = n; return 1; }
    }
}
