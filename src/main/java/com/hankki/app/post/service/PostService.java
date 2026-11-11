package com.hankki.app.post.service;

import com.hankki.app.admin.security.AdminAuthorization;
import com.hankki.app.common.Revision;
import com.hankki.app.common.OracleVarchar;
import com.hankki.app.common.model.*;
import com.hankki.app.post.mapper.PostMapper;
import com.hankki.app.post.model.PostDto;
import com.hankki.app.servicenotice.service.NoticeProblem;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class PostService {
    private final PostMapper mapper;
    private final AdminAuthorization auth;
    public PostService(PostMapper mapper, AdminAuthorization auth) { this.mapper = mapper; this.auth = auth; }
    public AdminPage<PostDto> list(long actor, AdminPageQuery query, boolean comments) {
        auth.requireAdmin(actor);
        query.normalize(Set.of("ALL", "ACTIVE", "VISIBLE", "HIDDEN", "INACTIVE"));
        long total = mapper.count(query, comments);
        int pages = query.pages(total); query.setPage(Math.min(query.getPage(), pages));
        return new AdminPage<>(mapper.search(query, comments), total, query.getPage(), pages);
    }
    public PostDto detail(long actor, long id, boolean comments) {
        auth.requireAdmin(actor); return found(mapper.find(id, comments));
    }
    public AdminPage<PostDto> comments(long actor, long postId) {
        detail(actor, postId, false);
        AdminPageQuery query = new AdminPageQuery(); query.setPostId(postId);
        return list(actor, query, true);
    }
    @Transactional
    public void visibility(long actor, long id, boolean comments, String hidden, String reason, String revision) {
        auth.requireAdmin(actor);
        if (!Set.of("Y", "N").contains(hidden == null ? "" : hidden)) throw new IllegalArgumentException("올바른 숨김 상태를 선택해 주세요.");
        reason = reason == null ? "" : reason.strip();
        if (!comments && "Y".equals(hidden) && (reason.isBlank() || !OracleVarchar.fitsUtf8Bytes(reason, 500)))
            throw new IllegalArgumentException("게시글 숨김 사유를 1~500바이트로 입력해 주세요. 한글은 글자당 3바이트입니다.");
        PostDto row = found(mapper.lock(id, comments));
        Revision.require(row.getRevision(), revision);
        if (!"Y".equals(row.getUsableFlag())) throw new NoticeProblem(409, "사용 중지 자료는 공개 상태를 변경할 수 없습니다.");
        if (hidden.equals(row.getHiddenFlag())) throw new NoticeProblem(409, "이미 요청한 상태입니다. 상세 화면을 다시 열어 주세요.");
        if (mapper.visibility(row, comments, actor, hidden, reason) != 1) throw new NoticeProblem(409, "변경 상태를 확인할 수 없습니다.");
    }
    private static PostDto found(PostDto row) {
        if (row == null) throw new NoticeProblem(404, "콘텐츠를 찾을 수 없습니다.");
        return row;
    }
}
