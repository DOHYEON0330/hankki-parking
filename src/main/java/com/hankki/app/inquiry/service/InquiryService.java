package com.hankki.app.inquiry.service;

import com.hankki.app.admin.security.AdminAuthorization;
import com.hankki.app.common.Revision;
import com.hankki.app.common.OracleVarchar;
import com.hankki.app.common.model.*;
import com.hankki.app.inquiry.mapper.InquiryMapper;
import com.hankki.app.inquiry.model.*;
import com.hankki.app.servicenotice.service.*;
import java.util.*;
import org.springframework.core.env.Environment;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class InquiryService {
    private final InquiryMapper mapper;
    private final AdminAuthorization auth;
    private final String type;
    private final NoticeIdGenerator ids;
    private final String replyMode;
    @org.springframework.beans.factory.annotation.Autowired
    public InquiryService(InquiryMapper mapper, AdminAuthorization auth, Environment env) {
        this(mapper, auth, env.getProperty("ADMIN_SUGGESTION_TYPE"),
            "SEQUENCE".equals(env.getProperty("ADMIN_REPLY_ID_MODE"))
                ? new SequenceNoticeIdGenerator(mapper::nextReplyId)
                : new ConfiguredNoticeIdGenerator(env.getProperty("ADMIN_REPLY_ID_MODE")),
            env.getProperty("ADMIN_SUGGESTION_REPLY_MODE"));
    }
    public InquiryService(InquiryMapper mapper, AdminAuthorization auth, String type, NoticeIdGenerator ids, String replyMode) {
        this.mapper = mapper; this.auth = auth; this.type = type; this.ids = ids; this.replyMode = replyMode;
    }
    private void authorize(long actor) {
        auth.requireAdmin(actor);
        if (type == null || type.isBlank()) throw new NoticeProblem(503, "건의 종류 코드가 설정되지 않았습니다. 문의 담당자와 연동해 주세요.");
    }
    public AdminPage<InquiryDto> list(long actor, AdminPageQuery query) {
        authorize(actor); query.normalize(Set.of("ALL", "WAITING", "ANSWERED"));
        if (!Set.of("ALL", "Y", "N").contains(query.getPublicFlag() == null ? "" : query.getPublicFlag()))
            throw new IllegalArgumentException("올바른 공개 범위를 선택해 주세요.");
        if (query.getPeriod() == null) query.setPeriod("");
        if (!Set.of("", "MONTH_RECEIVED", "MONTH_ANSWERED").contains(query.getPeriod()))
            throw new IllegalArgumentException("올바른 기간을 선택해 주세요.");
        long total = mapper.count(query, type); int pages = query.pages(total); query.setPage(Math.min(query.getPage(), pages));
        return new AdminPage<>(mapper.search(query, type), total, query.getPage(), pages);
    }
    public InquirySummary summary(long actor) { authorize(actor); return mapper.summary(type); }
    public InquiryDto detail(long actor, long id) { authorize(actor); return found(mapper.find(id, type)); }
    public List<SuggestionReplyDto> replies(long actor, long id) {
        // Every entry point checks the inquiry type and current admin status before reading private replies.
        detail(actor, id); return mapper.replies(id);
    }
    public boolean isReplyPolicyConfigured() { return "SINGLE_ACTIVE".equals(replyMode) && ids.isConfigured(); }
    @Transactional
    public long reply(long actor, long id, String content, String revision) {
        authorize(actor);
        if (!isReplyPolicyConfigured()) throw new NoticeProblem(503, "공식 답변 등록 연동이 준비되지 않아 현재 저장할 수 없습니다.");
        content = content == null ? "" : content.strip();
        if (content.isBlank() || content.codePointCount(0, content.length()) > 5000 || !OracleVarchar.isValidText(content))
            throw new IllegalArgumentException("답변은 1~5,000자로 입력해 주세요.");
        InquiryDto inquiry = found(mapper.lock(id, type));
        Revision.require(inquiry.getRevision(), revision);
        if (!"Y".equals(inquiry.getUsableFlag())) throw new NoticeProblem(409, "사용 중지 건의에는 답변할 수 없습니다.");
        // Serialize on the parent inquiry: duplicate submissions cannot create two active replies.
        if (!mapper.replies(id).isEmpty()) throw new NoticeProblem(409, "이미 공식 답변이 등록되어 있습니다. 상세 화면을 다시 열어 주세요.");
        SuggestionReplyDto row = new SuggestionReplyDto();
        row.setInquiryId(id); row.setAdminMemberId(actor); row.setContent(content);
        // Keep the parent lock and original request within the same transaction during bounded ID retries.
        for (int attempt = 0; attempt < 3; attempt++) {
            row.setReplyId(ids.nextId());
            if (row.getReplyId() <= 0) throw new NoticeProblem(503, "답변 번호 발급 연동을 확인해 주세요.");
            try {
                if (mapper.insertReply(row, actor) != 1) throw new NoticeProblem(409, "답변 저장을 확인할 수 없습니다.");
                return row.getReplyId();
            } catch (DuplicateKeyException collision) {
                if (attempt == 2) throw collision;
            }
        }
        throw new IllegalStateException("Unreachable");
    }
    private static InquiryDto found(InquiryDto row) {
        if (row == null) throw new NoticeProblem(404, "건의를 찾을 수 없습니다.");
        return row;
    }
}
