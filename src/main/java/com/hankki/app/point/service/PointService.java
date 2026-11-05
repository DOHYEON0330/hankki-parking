package com.hankki.app.point.service;

import com.hankki.app.admin.security.AdminAuthorization;
import com.hankki.app.common.OracleVarchar;
import com.hankki.app.common.Revision;
import com.hankki.app.common.model.AdminPage;
import com.hankki.app.point.mapper.PointMapper;
import com.hankki.app.point.model.*;
import com.hankki.app.servicenotice.service.*;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly=true)
public class PointService {
    private static final BigDecimal MAX_STORED_BALANCE=new BigDecimal("9999999999999999999");
    private final PointMapper mapper;
    private final AdminAuthorization auth;
    private final PointCancellationContract contract;
    private final NoticeIdGenerator ids;
    @Autowired public PointService(PointMapper mapper, AdminAuthorization auth, Environment env) {
        this(mapper,auth,new PointCancellationContract(env),
            "SEQUENCE".equals(env.getProperty("ADMIN_POINT_TRANSACTION_ID_MODE"))
                ? new SequenceNoticeIdGenerator(mapper::nextTransactionId)
                : new ConfiguredNoticeIdGenerator(env.getProperty("ADMIN_POINT_TRANSACTION_ID_MODE")));
    }
    public PointService(PointMapper mapper, AdminAuthorization auth, PointCancellationContract contract, NoticeIdGenerator ids) {
        this.mapper=mapper;this.auth=auth;this.contract=contract;this.ids=ids;
    }
    public void authorize(long actor) { auth.requireAdmin(actor); }
    public boolean isCancellationConfigured() { return contract.isConfigured() && ids.isConfigured(); }
    public String getRewardTransactionType() { return contract.getRewardType(); }
    public List<PointPolicy> policies(long actor) { authorize(actor);return mapper.policies(); }
    public PointSummary summary(long actor) { authorize(actor);return mapper.summary(); }
    public List<String> sourceTypes(long actor) { authorize(actor);return mapper.sourceTypes(); }
    public PointMember member(long actor,long id) { authorize(actor);return found(mapper.member(id),"회원을 찾을 수 없습니다."); }
    public AdminPage<PointMember> members(long actor,PointQuery query) {
        authorize(actor);query.normalizePoints();long total=mapper.countMembers(query);
        int pages=query.pages(total);query.setPage(Math.min(query.getPage(),pages));
        return new AdminPage<>(mapper.members(query),total,query.getPage(),pages);
    }
    public AdminPage<PointTransaction> transactions(long actor,PointQuery query) {
        authorize(actor);query.normalizePoints();
        if(query.getMemberId()!=null) found(mapper.member(query.getMemberId()),"회원을 찾을 수 없습니다.");
        long total=mapper.countTransactions(query);int pages=query.pages(total);query.setPage(Math.min(query.getPage(),pages));
        return new AdminPage<>(mapper.transactions(query),total,query.getPage(),pages);
    }
    @Transactional public void updatePolicy(long actor,long id,PointPolicyForm form) {
        authorize(actor);
        if(!form.validate().isEmpty()) throw new IllegalArgumentException("지급량·지급 한도·사용 상태를 확인해 주세요.");
        PointPolicy policy=found(mapper.lockPolicy(id),"정책을 찾을 수 없습니다. 새 정책 생성은 담당자 연동이 필요합니다.");
        Revision.require(policy.getRevision(),form.getRevision());
        // Keep the stored reward kind and period verbatim: their business code mapping is not ours to invent.
        if(policy.getLimitPeriod()==null || policy.getLimitPeriod().isBlank()) throw new NoticeProblem(503,"정책의 한도 기간 연동이 필요합니다.");
        changed(mapper.updatePolicy(id,form,actor));
    }
    @Transactional public long cancel(long actor,long transactionId,String reason,String revision) {
        authorize(actor);
        reason=reason == null ? "" : reason.strip();
        if(reason.isBlank() || !OracleVarchar.fitsUtf8Bytes(reason,500)) throw new IllegalArgumentException("취소 사유를 1~500바이트로 입력해 주세요.");
        if(!isCancellationConfigured()) throw new NoticeProblem(503,"지급 취소 정책 연동이 준비되지 않아 현재 처리할 수 없습니다.");
        PointTransaction original=found(mapper.lockTransaction(transactionId),"포인트 거래를 찾을 수 없습니다.");
        Revision.require(original.getRevision(),revision);
        if(original.getOriginalTransactionId()!=null || !contract.getRewardType().equals(original.getTransactionType())
            || original.getPointAmount().signum()<=0 || !"Y".equals(original.getUsableFlag()))
            throw new NoticeProblem(409,"현재 취소할 수 있는 원지급 거래가 아닙니다.");
        PointTransaction existing=mapper.cancellation(transactionId);
        if(existing!=null) {
            if(!reason.equals(existing.getCancelReason())) throw new NoticeProblem(409,"이미 취소된 지급입니다. 거래 내역을 확인해 주세요.");
            return existing.getTransactionId();
        }
        PointMember member=found(mapper.lockMember(original.getMemberId()),"회원을 찾을 수 없습니다.");
        BigDecimal balance=member.getPointBalance(), amount=original.getPointAmount();
        if(balance.compareTo(mapper.transactionSum(member.getMemberId()))!=0) throw new NoticeProblem(409,"잔액과 거래 합계가 다릅니다. 기존 자료를 먼저 확인해 주세요.");
        // Reverse the full original grant even after spending, as confirmed by the team.
        BigDecimal balanceAfter=balance.subtract(amount);
        if(balanceAfter.abs().compareTo(MAX_STORED_BALANCE)>0) throw new NoticeProblem(409,"취소 후 잔액이 데이터베이스 저장 범위를 벗어납니다.");
        PointTransaction row=new PointTransaction();
        row.setMemberId(member.getMemberId());row.setOriginalTransactionId(transactionId);row.setPolicyId(original.getPolicyId());
        row.setTransactionType(contract.getCancelType());row.setPointAmount(amount.negate());row.setBalanceAfter(balanceAfter);
        row.setSourceType(contract.getSourceType());row.setSourceId(transactionId);row.setRewardType(original.getRewardType());
        row.setRequestKey("admin:point:cancel:"+transactionId);row.setCancelReason(reason);row.setCreatedBy(actor);
        for(int attempt=0;attempt<3;attempt++) {
            row.setTransactionId(ids.nextId());
            if(row.getTransactionId()<=0) throw new NoticeProblem(503,"포인트 거래 번호 발급 연동을 확인해 주세요.");
            try { changed(mapper.insertCancellation(row));break; }
            catch(DuplicateKeyException collision) { if(attempt==2)throw collision; }
        }
        changed(mapper.reverseGrantBalance(member.getMemberId(),amount,balance,actor));
        return row.getTransactionId();
    }
    public void rejectManualAdjustment(long actor) {
        authorize(actor);throw new NoticeProblem(503,"수동 지급·임의 차감 정책이 정의되지 않아 처리할 수 없습니다.");
    }
    private static void changed(int count) { if(count!=1)throw new NoticeProblem(409,"포인트 변경을 확인할 수 없습니다. 다시 조회해 주세요."); }
    private static <T> T found(T row,String message) { if(row==null)throw new NoticeProblem(404,message);return row; }
}
