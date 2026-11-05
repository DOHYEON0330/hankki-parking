import com.hankki.app.common.Revision;
import com.hankki.app.common.model.AdminPageQuery;
import com.hankki.app.review.mapper.ReviewMapper;
import com.hankki.app.review.model.*;
import com.hankki.app.servicenotice.service.NoticeProblem;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import org.apache.ibatis.datasource.unpooled.UnpooledDataSource;
import org.apache.ibatis.session.*;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.springframework.core.io.ClassPathResource;

/** Actual Oracle ReviewMapper verification on disposable, uncommitted test_admin_ rows.
 * This is not authentication, production request-code approval, or Spring service E2E.
 * Never creates auth rows, changes schema/sequences, consumes NEXTVAL, or commits. */
class CheckAdminReviewWrites {
    private static int passed;
    private static String phase="configuration";
    private static final String APPROVED="SQL_CHECK_APPROVED",REJECTED="SQL_CHECK_REJECTED";

    public static void main(String[] args) {
        if(args.length!=1 || !"--rollback-only".equals(args[0])) {
            System.out.println("BLOCKED: specify --rollback-only for approved Oracle review verification.");
            System.exit(2);
        }
        try {run();}
        catch(Exception | AssertionError failure) {
            SQLException sql=sqlCause(failure);
            System.out.println("FAIL phase="+phase+(sql==null?"":" oracleCode="+sql.getErrorCode()+" sqlState="+sql.getSQLState()));
            System.exit(1);
        }
    }

    private static void run() throws Exception {
        DriverManager.setLoginTimeout(8);
        UnpooledDataSource ds=new UnpooledDataSource("oracle.jdbc.OracleDriver",required("HANKKI_DB_URL"),required("HANKKI_DB_USERNAME"),required("HANKKI_DB_PASSWORD"));
        SqlSessionFactoryBean builder=new SqlSessionFactoryBean();builder.setDataSource(ds);
        JdbcTransactionFactory transactions=new JdbcTransactionFactory();
        Properties options=new Properties();options.setProperty("skipSetAutoCommitOnClose","true");transactions.setProperties(options);
        builder.setTransactionFactory(transactions);
        builder.setConfigLocation(new ClassPathResource("config/mybatis-config.xml"));
        builder.setMapperLocations(new ClassPathResource("mappers/review/ReviewMapper.xml"));
        SqlSessionFactory factory=builder.getObject();
        long base=ThreadLocalRandom.current().nextLong(1000000000000L,900000000000000L);
        long actor=base,facility=base+10,otherFacility=base+11,owner=base+12;
        long review=base+20,second=base+21,inactive=base+22,other=base+23;
        long approval=base+30,rejection=base+31,boundary=base+32,dated=base+33,disabled=base+34;
        String marker="test_admin_"+UUID.randomUUID().toString().replace("-","").substring(0,8);
        String body=marker+" "+"한글🙂 <tag>&\n".repeat(350);
        // Even assertion/SQL failures must reach explicit rollback and a fresh cleanup observer.
        try {
            try(SqlSession session=factory.openSession(false)) {
                Connection c=session.getConnection();c.setAutoCommit(false);
                try {
                    phase="preflight";
                    check("oracle_no_enabled_fixture_triggers_and_no_existing_ids",!c.getAutoCommit() && c.getMetaData().getDatabaseProductName().contains("Oracle") &&
                        number(c,"SELECT COUNT(*) FROM user_triggers WHERE status='ENABLED' AND table_name IN ('TBLMEMBER','TBLFACILITY','TBLBUSINESSMANAGER','TBLREVIEW','TBLREVIEWACTIONREQUEST')").signum()==0 &&
                        residue(c,base,marker)==0 &&
                        number(c,"SELECT COUNT(*) FROM tblReview WHERE review_id=?",base+99).signum()==0 &&
                        number(c,"SELECT COUNT(*) FROM tblReviewActionRequest WHERE review_request_id=?",base+99).signum()==0 &&
                        number(c,"SELECT COUNT(*) FROM tblBusinessManager WHERE business_manager_id=?",base+99).signum()==0);
                    // Separate disabled/blocked members satisfy the actual Oracle member_id UNIQUE.
                    for(int i=0;i<4;i++) exec(c,"INSERT INTO tblMember(member_id,login_id,password_hash,nickname,member_name,email,blocked_flag,withdrawn_flag,point_balance,created_at,usable_flag) VALUES(?,?,'!disabled-oracle-check!',?,?,?,'Y','N',1000,SYSDATE,'N')",
                        base+i,marker+i,marker+i,"Oracle rollback check",marker+i+"@example.invalid");
                    exec(c,"INSERT INTO tblFacility(facility_id,facility_type,facility_name,created_by) VALUES(?,'SQL_CHECK',?,?)",facility,marker+" main",actor);
                    exec(c,"INSERT INTO tblFacility(facility_id,facility_type,facility_name,created_by) VALUES(?,'SQL_CHECK',?,?)",otherFacility,marker+" other",actor);
                    exec(c,"INSERT INTO tblBusinessManager(business_manager_id,facility_id,member_id,created_by) VALUES(?,?,?,?)",owner,facility,actor,actor);
                    insertReview(c,review,facility,base,5,body,"Y",marker+"_r0");
                    insertReview(c,second,facility,base+1,3,body,"Y",marker+"_r1");
                    insertReview(c,inactive,facility,base+2,1,body,"N",marker+"_r2");
                    insertReview(c,other,otherFacility,base+3,4,body,"Y",marker+"_r3");
                    for(long id=approval;id<=disabled;id++) insertRequest(c,id,review,owner,marker,actor,id==disabled?"N":"Y");
                    exec(c,"UPDATE tblReviewActionRequest SET processed_at=SYSDATE WHERE review_request_id=?",dated);
                    ReviewMapper mapper=session.getMapper(ReviewMapper.class);
                    ReviewDto original=mapper.find(review),secondOriginal=mapper.find(second);

                    phase="baseline";
                    check("review_clob_unicode_original_fields_and_author_join",body.equals(original.getContent()) && original.getScore()==5 &&
                        original.getCreatedBy()==actor && original.getCreatedAt()!=null && (marker+"0").equals(original.getAuthor()) && original.getUpdatedAt()==null);
                    check("public_rating_excludes_inactive_and_other_facility",rating(mapper,facility,2,"4") && rating(mapper,otherFacility,1,"4") && mapper.findVisible(inactive)==null);
                    AdminPageQuery query=query(marker,"VISIBLE");
                    check("review_search_count_and_inactive_filter",mapper.count(query)==3 && mapper.search(query).size()==3 && mapper.count(query(marker,"INACTIVE"))==1);

                    phase="hide";
                    String hideReason="가".repeat(166)+"ab"; // 500 UTF-8 bytes, exact Oracle boundary.
                    ReviewDto locked=mapper.lockReview(review);
                    int hidden=mapper.visibility(locked,actor,"Y",hideReason);
                    ReviewDto hiddenRow=mapper.find(review);
                    check("hide_500_byte_reason_and_server_audit_preserve_original",hidden==1 && preserved(original,hiddenRow) && "Y".equals(hiddenRow.getHiddenFlag()) &&
                        hideReason.equals(hiddenRow.getHiddenReason()) && hiddenRow.getHiddenAt()!=null && hiddenRow.getUpdatedAt()!=null && hiddenRow.getUpdatedBy()==actor);
                    check("hidden_review_disappears_from_public_detail_and_rating",mapper.findVisible(review)==null && rating(mapper,facility,1,"3") &&
                        mapper.count(query(marker,"HIDDEN"))==1 && mapper.count(query(marker,"VISIBLE"))==2);
                    check("stale_expected_visibility_updates_zero_rows",mapper.visibility(locked,actor,"Y","stale")==0 && hideReason.equals(mapper.find(review).getHiddenReason()));
                    expectSql("hidden_reason_501_bytes_rejected",12899,()->mapper.visibility(hiddenRow,actor,"Y","가".repeat(167)));
                    session.clearCache();
                    if(!hiddenRow.getRevision().equals(mapper.find(review).getRevision()))throw new AssertionError("failed statement changed review");
                    boolean stale=false;
                    try {Revision.require(mapper.find(review).getRevision(),original.getRevision());}
                    catch(NoticeProblem expected) {if(expected.getStatus()!=409)throw expected;stale=true;}
                    check("revision_rejects_stale_actual_oracle_review",stale);

                    phase="restore";
                    int restored=mapper.visibility(mapper.lockReview(review),actor,"N","");
                    ReviewDto restoredRow=mapper.find(review);
                    check("restore_clears_hidden_metadata_and_restores_public_rating",restored==1 && preserved(original,restoredRow) && "N".equals(restoredRow.getHiddenFlag()) &&
                        restoredRow.getHiddenReason()==null && restoredRow.getHiddenAt()==null && restoredRow.getUpdatedBy()==actor && mapper.findVisible(review)!=null && rating(mapper,facility,2,"4"));
                    Savepoint beforeEmpty=c.setSavepoint();
                    if(mapper.visibility(mapper.lockReview(review),actor,"Y","empty check")!=1 || mapper.visibility(mapper.lockReview(second),actor,"Y","empty check")!=1)throw new AssertionError("empty setup failed");
                    check("no_visible_reviews_returns_zero_count_and_null_average",rating(mapper,facility,0,null));
                    c.rollback(beforeEmpty);session.clearCache();
                    check("savepoint_restores_both_reviews_and_rating",restoredRow.getRevision().equals(mapper.find(review).getRevision()) && secondOriginal.getRevision().equals(mapper.find(second).getRevision()) && rating(mapper,facility,2,"4"));
                    ReviewDto missing=new ReviewDto();missing.setReviewId(base+99);missing.setHiddenFlag("N");
                    check("inactive_and_missing_reviews_cannot_be_changed",mapper.visibility(mapper.lockReview(inactive),actor,"Y","blocked")==0 && mapper.visibility(missing,actor,"Y","missing")==0 && "N".equals(mapper.find(inactive).getHiddenFlag()));

                    phase="request_baseline";
                    ReviewActionRequestDto initialRequest=mapper.lockRequest(approval);
                    ReviewRequestOwner relationship=mapper.lockRequestOwner(owner);
                    check("request_owner_locks_and_pending_search_match_fixture",relationship!=null && relationship.getFacilityId()==facility && "Y".equals(relationship.getUsableFlag()) &&
                        initialRequest.getReviewId()==review && initialRequest.getBusinessManagerId()==owner && marker.equals(initialRequest.getRequestType()) &&
                        mapper.countRequests(query(marker,"PENDING"))==4 && mapper.searchRequests(query(marker,"PENDING")).size()==4 && mapper.findRequest(disabled)==null);
                    Savepoint beforeProcessing=c.setSavepoint();

                    phase="approval_sql_only";
                    ReviewDto approvalTarget=mapper.lockReview(review);
                    int approvedHide=mapper.visibility(approvalTarget,actor,"Y",marker+" approved");
                    int approvedRequest=mapper.processRequest(approval,APPROVED,marker+" approved",actor);
                    ReviewActionRequestDto processed=mapper.findRequest(approval);
                    check("approval_sql_hides_review_and_records_result_atomically",approvedHide==1 && approvedRequest==1 && preserved(original,mapper.find(review)) &&
                        preserved(initialRequest,processed) && APPROVED.equals(processed.getProcessStatus()) && (marker+" approved").equals(processed.getResultNote()) &&
                        processed.getProcessedAt()!=null && processed.getUpdatedAt()!=null && processed.getUpdatedBy()==actor && mapper.findVisible(review)==null && rating(mapper,facility,1,"3"));
                    check("duplicate_processed_request_updates_zero_rows",mapper.processRequest(approval,REJECTED,"duplicate",actor)==0 && APPROVED.equals(mapper.findRequest(approval).getProcessStatus()));

                    phase="rejection_sql_only";
                    ReviewActionRequestDto rejectBefore=mapper.lockRequest(rejection);
                    String reviewRevision=mapper.find(review).getRevision();
                    check("rejection_sql_preserves_review_and_public_rating",mapper.processRequest(rejection,REJECTED,marker+" rejected",actor)==1 &&
                        preserved(rejectBefore,mapper.findRequest(rejection)) && REJECTED.equals(mapper.findRequest(rejection).getProcessStatus()) &&
                        (marker+" rejected").equals(mapper.findRequest(rejection).getResultNote()) && mapper.findRequest(rejection).getUpdatedBy()==actor &&
                        mapper.findRequest(rejection).getProcessedAt()!=null && reviewRevision.equals(mapper.find(review).getRevision()) && rating(mapper,facility,1,"3"));
                    check("request_guard_rejects_disabled_dated_and_missing_rows",mapper.processRequest(disabled,REJECTED,"disabled",actor)==0 &&
                        mapper.processRequest(dated,REJECTED,"already dated",actor)==0 && mapper.processRequest(base+99,REJECTED,"missing",actor)==0);
                    expectSql("request_result_1002_utf8_bytes_rejected",12899,()->mapper.processRequest(boundary,REJECTED,"가".repeat(334),actor));
                    session.clearCache();
                    if(!"PENDING".equals(mapper.findRequest(boundary).getProcessStatus()) || mapper.findRequest(boundary).getResultNote()!=null)throw new AssertionError("failed result statement changed request");
                    String resultBoundary="가".repeat(333)+"a";
                    check("request_result_1000_utf8_bytes_and_processed_filter",mapper.processRequest(boundary,REJECTED,resultBoundary,actor)==1 &&
                        resultBoundary.equals(mapper.findRequest(boundary).getResultNote()) && mapper.countRequests(query(marker,"PROCESSED"))==3 && mapper.countRequests(query(marker,"PENDING"))==1);
                    expectSql("request_primary_key_duplicate_rejected",1,()->insertRequest(c,approval,review,owner,marker,actor,"Y"));
                    expectSql("request_missing_owner_foreign_key_rejected",2291,()->insertRequest(c,base+35,review,base+99,marker,actor,"Y"));
                    c.rollback(beforeProcessing);session.clearCache();
                    check("multi_mapper_failure_rollback_restores_reviews_requests_and_rating",restoredRow.getRevision().equals(mapper.find(review).getRevision()) &&
                        initialRequest.getRevision().equals(mapper.findRequest(approval).getRevision()) && rejectBefore.getRevision().equals(mapper.findRequest(rejection).getRevision()) &&
                        "PENDING".equals(mapper.findRequest(boundary).getProcessStatus()) && mapper.findRequest(boundary).getResultNote()==null && mapper.countRequests(query(marker,"PROCESSED"))==0 && rating(mapper,facility,2,"4"));
                    check("moderation_never_changes_fixture_points_or_auth",number(c,"SELECT COUNT(*) FROM tblMember WHERE member_id BETWEEN ? AND ? AND point_balance=1000",base,base+3).intValueExact()==4 &&
                        number(c,"SELECT COUNT(*) FROM tblPointTransaction WHERE member_id BETWEEN ? AND ?",base,base+3).signum()==0 &&
                        number(c,"SELECT COUNT(*) FROM tblAuth WHERE member_id BETWEEN ? AND ?",base,base+3).signum()==0);
                    try(Connection observer=ds.getConnection()) {
                        observer.setReadOnly(true);
                        check("uncommitted_fixtures_invisible_to_other_connection",residue(observer,base,marker)==0);
                    }
                }finally{
                    try{c.rollback();}
                    catch(SQLException failure){try{c.abort(Runnable::run);}catch(SQLException abortFailure){failure.addSuppressed(abortFailure);}throw failure;}
                    finally{session.clearCache();}
                }
            }
        }finally{
            // Cleanup evidence is emitted on the failure path too; a failing run still exits nonzero.
            try(Connection observer=ds.getConnection()) {
                observer.setReadOnly(true);
                check("full_rollback_leaves_no_fixture_rows",residue(observer,base,marker)==0);
            }
        }
        System.out.println("ORACLE_REVIEW_WRITE_CHECKS="+passed);
        System.out.println("FIXTURE_ROWS_REMAINING=0 COMMIT_EXECUTED=false DDL_EXECUTED=false SEQUENCE_CONSUMED=false AUTH_ROWS_WRITTEN=false");
    }

    private static AdminPageQuery query(String marker,String status) {
        AdminPageQuery query=new AdminPageQuery();query.setQ(marker);query.setStatus(status);
        query.normalize(Set.of("ALL","VISIBLE","HIDDEN","INACTIVE","PENDING","PROCESSED"));return query;
    }
    private static boolean rating(ReviewMapper mapper,long facility,long count,String average) {
        ReviewRating rating=mapper.visibleRating(facility);
        return rating.getReviewCount()==count && (average==null?rating.getAverageScore()==null:rating.getAverageScore()!=null && new BigDecimal(average).compareTo(rating.getAverageScore())==0);
    }
    private static boolean preserved(ReviewDto a,ReviewDto b) {
        return b!=null && Objects.equals(a.getReviewId(),b.getReviewId()) && Objects.equals(a.getFacilityId(),b.getFacilityId()) && Objects.equals(a.getMemberId(),b.getMemberId()) &&
            a.getScore()==b.getScore() && Objects.equals(a.getContent(),b.getContent()) && Objects.equals(a.getRequestKey(),b.getRequestKey()) &&
            Objects.equals(a.getCreatedAt(),b.getCreatedAt()) && Objects.equals(a.getCreatedBy(),b.getCreatedBy()) && Objects.equals(a.getUsableFlag(),b.getUsableFlag());
    }
    private static boolean preserved(ReviewActionRequestDto a,ReviewActionRequestDto b) {
        return b!=null && Objects.equals(a.getReviewRequestId(),b.getReviewRequestId()) && Objects.equals(a.getReviewId(),b.getReviewId()) &&
            Objects.equals(a.getBusinessManagerId(),b.getBusinessManagerId()) && Objects.equals(a.getRequestType(),b.getRequestType()) && Objects.equals(a.getReason(),b.getReason()) &&
            Objects.equals(a.getCreatedAt(),b.getCreatedAt()) && Objects.equals(a.getCreatedBy(),b.getCreatedBy()) && Objects.equals(a.getUsableFlag(),b.getUsableFlag());
    }
    private static void insertReview(Connection c,long id,long facility,long member,int score,String content,String flag,String key) throws SQLException {
        exec(c,"INSERT INTO tblReview(review_id,facility_id,member_id,score,content,request_key,usable_flag,created_by) VALUES(?,?,?,?,?,?,?,?)",id,facility,member,score,content,key,flag,member);
    }
    private static void insertRequest(Connection c,long id,long review,long owner,String marker,long actor,String flag) throws SQLException {
        exec(c,"INSERT INTO tblReviewActionRequest(review_request_id,review_id,business_manager_id,request_type,reason,usable_flag,created_by) VALUES(?,?,?,?,?,?,?)",id,review,owner,marker,marker+" request",flag,actor);
    }
    private static int residue(Connection c,long base,String marker) throws SQLException {
        return number(c,"SELECT COUNT(*) FROM tblMember WHERE member_id BETWEEN ? AND ? OR INSTR(login_id,?)>0",base,base+3,marker).intValueExact()+
            number(c,"SELECT COUNT(*) FROM tblFacility WHERE facility_id IN (?,?) OR INSTR(facility_name,?)>0",base+10,base+11,marker).intValueExact()+
            number(c,"SELECT COUNT(*) FROM tblBusinessManager WHERE business_manager_id=? OR facility_id IN (?,?)",base+12,base+10,base+11).intValueExact()+
            number(c,"SELECT COUNT(*) FROM tblReview WHERE review_id BETWEEN ? AND ? OR INSTR(request_key,?)>0",base+20,base+23,marker).intValueExact()+
            number(c,"SELECT COUNT(*) FROM tblReviewActionRequest WHERE review_request_id BETWEEN ? AND ? OR request_type=?",base+30,base+35,marker).intValueExact()+
            number(c,"SELECT COUNT(*) FROM tblAuth WHERE member_id BETWEEN ? AND ?",base,base+3).intValueExact()+
            number(c,"SELECT COUNT(*) FROM tblPointTransaction WHERE member_id BETWEEN ? AND ?",base,base+3).intValueExact();
    }
    private static PreparedStatement statement(Connection c,String sql,Object... args) throws SQLException {
        PreparedStatement s=c.prepareStatement(sql);s.setQueryTimeout(8);
        try{for(int i=0;i<args.length;i++)s.setObject(i+1,args[i]);return s;}catch(SQLException e){s.close();throw e;}
    }
    private static void exec(Connection c,String sql,Object... args) throws SQLException {
        try(PreparedStatement s=statement(c,sql,args)){if(s.executeUpdate()!=1)throw new AssertionError("unexpected fixture update count");}
    }
    private static BigDecimal number(Connection c,String sql,Object... args) throws SQLException {
        try(PreparedStatement s=statement(c,sql,args);ResultSet r=s.executeQuery()){if(!r.next())throw new AssertionError("missing result");return r.getBigDecimal(1);}
    }
    private static void check(String name,boolean condition) {if(!condition)throw new AssertionError(name);passed++;System.out.println("PASS "+name);}
    private static String required(String name) {String value=System.getenv(name);if(value==null || value.isBlank())throw new IllegalArgumentException("missing environment variable");return value;}
    private interface Action {void run() throws Exception;}
    private static void expectSql(String name,int code,Action action) throws Exception {
        try{action.run();}catch(Exception failure){SQLException sql=sqlCause(failure);if(sql!=null && sql.getErrorCode()==code){check(name,true);return;}throw failure;}
        throw new AssertionError(name+" was not rejected");
    }
    private static SQLException sqlCause(Throwable failure) {for(Throwable cause=failure;cause!=null;cause=cause.getCause())if(cause instanceof SQLException)return (SQLException)cause;return null;}
}
