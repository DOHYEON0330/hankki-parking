package com.hankki.app.servicenotice.service;

import com.hankki.app.servicenotice.model.*;
import com.hankki.app.servicenotice.mapper.ServiceNoticeMapper;
import com.hankki.app.admin.security.AdminAuthorization;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.transaction.annotation.Transactional;

@Transactional(readOnly = true)
public class ServiceNoticeService {
    private final ServiceNoticeMapper mapper;
    private final AdminAuthorization authorization;
    private final NoticeIdGenerator ids;
    public ServiceNoticeService(ServiceNoticeMapper mapper, AdminAuthorization authorization, NoticeIdGenerator ids) {
        this.mapper = mapper;
        this.authorization = authorization;
        this.ids = ids;
    }
    public void authorize(long actor) { authorization.requireAdmin(actor); }
    public boolean isCreationConfigured() { return ids.isConfigured(); }

    public ServiceNoticePage list(long actor, ServiceNoticeQuery query) {
        authorize(actor);
        query.normalize();
        long total = mapper.count(query);
        int pages = (int) Math.min(Integer.MAX_VALUE, Math.max(1, (total + ServiceNoticeQuery.PAGE_SIZE - 1) / ServiceNoticeQuery.PAGE_SIZE));
        int page = Math.min(query.getPage(), pages);
        query.setPage(page);
        long offset = (long) (page - 1) * ServiceNoticeQuery.PAGE_SIZE;
        return new ServiceNoticePage(mapper.search(query, offset, offset + ServiceNoticeQuery.PAGE_SIZE), total, page, pages);
    }
    public ServiceNoticeDto detail(long actor, long id) {
        authorize(actor);
        return requireFound(mapper.find(id));
    }
    @Transactional
    public long create(long actor, ServiceNoticeWriteRequest form) {
        authorize(actor);
        if (!isCreationConfigured()) throw new NoticeProblem(503, "공지사항 등록 연동이 준비되지 않아 현재 저장할 수 없습니다.");
        validate(form);
        ServiceNoticeDto notice = new ServiceNoticeDto();
        notice.setAdminMemberId(actor);
        notice.setCreatedBy(actor);
        apply(notice, form);
        for (int attempt = 0; attempt < 3; attempt++) {
            notice.setNoticeId(ids.nextId());
            if (notice.getNoticeId() <= 0) throw new NoticeProblem(503, "공지사항 번호 발급 연동을 확인해 주세요.");
            try {
                requireChanged(mapper.insert(notice));
                return notice.getNoticeId();
            } catch (DuplicateKeyException collision) {
                if (attempt == 2) throw collision;
            }
        }
        throw new IllegalStateException("Unreachable");
    }
    @Transactional
    public void update(long actor, long id, ServiceNoticeWriteRequest form) {
        authorize(actor);
        validate(form);
        ServiceNoticeDto notice = requireFound(mapper.lock(id));
        NoticeRevision.requireUnchanged(notice, form.getRevision());
        apply(notice, form);
        notice.setUpdatedBy(actor);
        requireChanged(mapper.update(notice));
    }
    @Transactional
    public void visibility(long actor, long id, String usableFlag, String revision) {
        authorize(actor);
        if (!"Y".equals(usableFlag) && !"N".equals(usableFlag)) throw new IllegalArgumentException("올바른 사용 상태를 선택해 주세요.");
        ServiceNoticeDto notice = requireFound(mapper.lock(id));
        NoticeRevision.requireUnchanged(notice, revision);
        notice.setUsableFlag(usableFlag);
        notice.setUpdatedBy(actor);
        requireChanged(mapper.updateVisibility(notice));
    }
    private static void validate(ServiceNoticeWriteRequest form) {
        if (!form.validate().isEmpty()) throw new IllegalArgumentException("공지 제목, 내용 및 사용 상태를 확인해 주세요.");
    }
    private static ServiceNoticeDto requireFound(ServiceNoticeDto notice) {
        if (notice == null) throw new NoticeProblem(404, "공지사항을 찾을 수 없습니다.");
        return notice;
    }
    private static void requireChanged(int rows) {
        if (rows != 1) throw new NoticeProblem(409, "공지사항 변경을 확인할 수 없습니다. 목록을 다시 조회해 주세요.");
    }
    private static void apply(ServiceNoticeDto notice, ServiceNoticeWriteRequest form) {
        notice.setTitle(form.getTitle());
        notice.setContent(form.getContent());
        notice.setUsableFlag(form.getUsableFlag());
    }
}
