package com.hankki.app.review.service;

import com.hankki.app.admin.security.AdminAuthorization;
import com.hankki.app.common.model.*;
import com.hankki.app.review.mapper.ReviewMapper;
import com.hankki.app.review.model.*;
import com.hankki.app.servicenotice.service.NoticeProblem;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Read integration only; write contracts and public rating policy remain a team decision. */
@Service
@Transactional(readOnly = true)
public class ReviewService {
    private final ReviewMapper mapper;
    private final AdminAuthorization auth;
    public ReviewService(ReviewMapper mapper, AdminAuthorization auth) { this.mapper = mapper; this.auth = auth; }
    public ReviewSummary summary(long actor) { auth.requireAdmin(actor); return mapper.summary(); }
    public AdminPage<ReviewDto> list(long actor, AdminPageQuery query) {
        auth.requireAdmin(actor); query.normalize(Set.of("ALL", "VISIBLE", "HIDDEN", "INACTIVE"));
        long total = mapper.count(query); int pages = query.pages(total); query.setPage(Math.min(query.getPage(), pages));
        return new AdminPage<>(mapper.search(query), total, query.getPage(), pages);
    }
    public ReviewDto detail(long actor, long id) {
        auth.requireAdmin(actor); ReviewDto row = mapper.find(id);
        if (row == null) throw new NoticeProblem(404, "리뷰를 찾을 수 없습니다.");
        return row;
    }
    public AdminPage<ReviewActionRequestDto> requests(long actor, AdminPageQuery query) {
        auth.requireAdmin(actor); query.normalize(Set.of("ALL", "PENDING", "PROCESSED"));
        long total = mapper.countRequests(query); int pages = query.pages(total); query.setPage(Math.min(query.getPage(), pages));
        return new AdminPage<>(mapper.searchRequests(query), total, query.getPage(), pages);
    }
    public ReviewActionRequestDto request(long actor, long id) {
        auth.requireAdmin(actor); ReviewActionRequestDto row = mapper.findRequest(id);
        if (row == null) throw new NoticeProblem(404, "업체 요청을 찾을 수 없습니다.");
        return row;
    }
}
