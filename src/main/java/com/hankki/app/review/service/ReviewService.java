package com.hankki.app.review.service;

import com.hankki.app.admin.security.AdminAuthorization;
import com.hankki.app.common.model.*;
import com.hankki.app.review.mapper.ReviewMapper;
import com.hankki.app.review.model.*;
import com.hankki.app.servicenotice.service.NoticeProblem;
import com.hankki.app.common.OracleVarchar;
import com.hankki.app.common.Revision;
import java.util.Set;
import java.util.Objects;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Moderation writes remain disabled until the public-read agreement and request codes are explicit. */
@Service
@Transactional(readOnly = true)
public class ReviewService {
    private final ReviewMapper mapper;
    private final AdminAuthorization auth;
    private final ReviewModerationContract contract;
    public ReviewService(ReviewMapper mapper, AdminAuthorization auth, Environment env) {
        this.mapper=mapper;this.auth=auth;this.contract=new ReviewModerationContract(env);
    }
    public boolean isVisibilityConfigured() {return contract.isVisibilityConfigured();}
    public boolean isRequestConfigured() {return contract.isRequestConfigured();}
    public ReviewRating rating(long actor,long facilityId) {auth.requireAdmin(actor);return mapper.visibleRating(facilityId);}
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
    @Transactional
    public void visibility(long actor,long id,String hidden,String reason,String revision) {
        auth.requireAdmin(actor);
        requireVisibility();
        if(!Set.of("Y","N").contains(hidden==null?"":hidden)) throw new IllegalArgumentException("올바른 숨김 상태를 선택해 주세요.");
        reason="Y".equals(hidden)?note(reason,500):"";
        ReviewDto row=found(mapper.lockReview(id));
        Revision.require(row.getRevision(),revision);active(row);
        if(hidden.equals(row.getHiddenFlag())) throw new NoticeProblem(409,"이미 요청한 공개 상태입니다. 상세 화면을 다시 열어 주세요.");
        changed(mapper.visibility(row,actor,hidden,reason));
    }
    @Transactional
    public void process(long actor,long id,String decision,String resultNote,String revision,String reviewRevision) {
        auth.requireAdmin(actor);
        if(!contract.isRequestConfigured()) throw new NoticeProblem(503,"업체 요청의 상태·종류 코드와 공개 조회 연동 계약이 준비되지 않았습니다.");
        if(!Set.of("APPROVE","REJECT").contains(decision==null?"":decision)) throw new IllegalArgumentException("승인 또는 반려를 선택해 주세요.");
        boolean approve="APPROVE".equals(decision);
        resultNote=note(resultNote,approve?500:1000);
        // Stable lock order for requests: request -> current business relationship -> review.
        ReviewActionRequestDto request=mapper.lockRequest(id);
        if(request==null) throw new NoticeProblem(404,"업체 요청을 찾을 수 없습니다.");
        Revision.require(request.getRevision(),revision);
        if(!"Y".equals(request.getUsableFlag()) || !"PENDING".equals(request.getProcessStatus()) || request.getProcessedAt()!=null)
            throw new NoticeProblem(409,"사용 중지 또는 이미 처리한 요청입니다.");
        if(!contract.accepts(request.getRequestType())) throw new NoticeProblem(409,"처리 계약이 확인되지 않은 요청 종류입니다.");
        ReviewRequestOwner owner=request.getBusinessManagerId()==null?null:mapper.lockRequestOwner(request.getBusinessManagerId());
        if(owner==null || !"Y".equals(owner.getUsableFlag()) || request.getReviewId()==null)
            throw new NoticeProblem(409,"업체와 대상 리뷰 연결을 확인해 주세요.");
        ReviewDto review=mapper.lockReview(request.getReviewId());
        if(review==null || !Objects.equals(owner.getFacilityId(),review.getFacilityId()))
            throw new NoticeProblem(409,"요청 업체의 시설과 대상 리뷰가 일치하지 않습니다.");
        Revision.require(review.getRevision(),reviewRevision);active(review);
        if(approve) {
            if(!"N".equals(review.getHiddenFlag())) throw new NoticeProblem(409,"이미 숨긴 리뷰입니다. 상태를 확인한 후 요청을 검토해 주세요.");
            changed(mapper.visibility(review,actor,"Y",resultNote));
        }
        changed(mapper.processRequest(id,contract.status(approve),resultNote,actor));
    }
    private void requireVisibility() {
        if(!contract.isVisibilityConfigured()) throw new NoticeProblem(503,"일반 화면의 리뷰 목록·상세·평점 연동 계약이 준비되지 않아 공개 상태를 변경할 수 없습니다.");
    }
    private static String note(String value,int bytes) {
        String clean=value==null?"":value.strip();
        if(clean.isBlank() || !OracleVarchar.fitsUtf8Bytes(clean,bytes)) throw new IllegalArgumentException("처리 사유를 1~"+bytes+"바이트로 입력해 주세요. 한글은 글자당 3바이트입니다.");
        return clean;
    }
    private static ReviewDto found(ReviewDto row) {if(row==null)throw new NoticeProblem(404,"리뷰를 찾을 수 없습니다.");return row;}
    private static void active(ReviewDto row) {
        if(!"Y".equals(row.getUsableFlag()) || !Set.of("Y","N").contains(row.getHiddenFlag()==null?"":row.getHiddenFlag()))
            throw new NoticeProblem(409,"사용 중지 또는 상태가 확인되지 않은 리뷰입니다.");
    }
    private static void changed(int rows) {if(rows!=1)throw new NoticeProblem(409,"변경 상태를 확인할 수 없습니다. 상세 화면을 다시 열어 주세요.");}
}
