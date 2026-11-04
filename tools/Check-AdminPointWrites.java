import com.hankki.app.point.mapper.PointMapper;
import com.hankki.app.point.model.*;
import java.math.BigDecimal;
import java.sql.*;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.apache.ibatis.datasource.unpooled.UnpooledDataSource;
import org.apache.ibatis.session.*;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.springframework.core.io.ClassPathResource;

/** Opt-in Oracle Mapper/DML checks. Rollback-only fixtures are never committed.
 * --sequence-probe consumes one point ID; --notice-reply-sequence-probe consumes one ID each.
 * No DDL, authentication/role writes, or production contract defaults.
 * This does not test the real login, Spring service transactions, commit, or concurrent sessions. */
class CheckAdminPointWrites {
    private static int passed;
    private static String phase="configuration";

    public static void main(String[] args) {
        if(args.length!=1 || !("--rollback-only".equals(args[0]) || "--sequence-probe".equals(args[0]) || "--notice-reply-sequence-probe".equals(args[0]))) {
            System.out.println("BLOCKED: specify --rollback-only, --sequence-probe, or --notice-reply-sequence-probe for approved Oracle verification.");
            System.exit(2);
        }
        try {
            if("--sequence-probe".equals(args[0])) sequenceProbe(false);
            else if("--notice-reply-sequence-probe".equals(args[0])) sequenceProbe(true);
            else run();
        }
        catch(Exception | AssertionError failure) {
            SQLException sql=sqlCause(failure);
            System.out.println("FAIL phase="+phase+(sql==null ? "" : " oracleCode="+sql.getErrorCode()+" sqlState="+sql.getSQLState()));
            System.exit(1);
        }
    }

    private static void sequenceProbe(boolean noticeReply) throws Exception {
        phase=noticeReply ? "notice_reply_sequence_probe" : "point_sequence_probe";
        DriverManager.setLoginTimeout(8);
        UnpooledDataSource ds=new UnpooledDataSource("oracle.jdbc.OracleDriver",required("HANKKI_DB_URL"),required("HANKKI_DB_USERNAME"),required("HANKKI_DB_PASSWORD"));
        SqlSessionFactoryBean builder=new SqlSessionFactoryBean();builder.setDataSource(ds);
        builder.setTransactionFactory(new org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory());
        builder.setConfigLocation(new ClassPathResource("config/mybatis-config.xml"));
        builder.setMapperLocations(new ClassPathResource("mappers/point/PointMapper.xml"),
            new ClassPathResource("mappers/servicenotice/ServiceNoticeMapper.xml"),new ClassPathResource("mappers/inquiry/InquiryMapper.xml"));
        try(SqlSession session=builder.getObject().openSession(false)) {
            Connection c=session.getConnection();
            try {
                if(!c.getMetaData().getDatabaseProductName().contains("Oracle"))throw new AssertionError("Oracle is required");
                if(noticeReply) {
                    long notice=session.getMapper(com.hankki.app.servicenotice.mapper.ServiceNoticeMapper.class).nextNoticeId();
                    check("existing_notice_sequence_generates_positive_unused_id",notice>0 && number(c,"SELECT COUNT(*) FROM tblServiceNotice WHERE notice_id=?",notice).signum()==0);
                    long reply=session.getMapper(com.hankki.app.inquiry.mapper.InquiryMapper.class).nextReplyId();
                    check("existing_reply_sequence_generates_positive_unused_id",reply>0 && number(c,"SELECT COUNT(*) FROM tblSuggestionReply WHERE reply_id=?",reply).signum()==0);
                    System.out.println("NOTICE_SEQUENCE_IDS_CONSUMED=1 REPLY_SEQUENCE_IDS_CONSUMED=1 ROWS_WRITTEN=0 DDL_EXECUTED=false");
                } else {
                    long id=session.getMapper(PointMapper.class).nextTransactionId();
                    check("existing_point_sequence_generates_positive_unused_id",id>0 && number(c,"SELECT COUNT(*) FROM tblPointTransaction WHERE transaction_id=?",id).signum()==0);
                    System.out.println("POINT_SEQUENCE_IDS_CONSUMED=1 LEDGER_ROWS_WRITTEN=0 DDL_EXECUTED=false");
                }
            }finally{c.rollback();session.clearCache();}
        }
    }

    private static void run() throws Exception {
        String url=required("HANKKI_DB_URL"),user=required("HANKKI_DB_USERNAME"),password=required("HANKKI_DB_PASSWORD");
        DriverManager.setLoginTimeout(8);
        UnpooledDataSource ds=new UnpooledDataSource("oracle.jdbc.OracleDriver",url,user,password);
        SqlSessionFactoryBean builder=new SqlSessionFactoryBean();builder.setDataSource(ds);
        builder.setTransactionFactory(new org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory());
        builder.setConfigLocation(new ClassPathResource("config/mybatis-config.xml"));
        builder.setMapperLocations(new ClassPathResource("mappers/point/PointMapper.xml"));
        SqlSessionFactory factory=builder.getObject();
        // Disposable identifiers only; never a replacement for the team's sequence contract.
        long member=ThreadLocalRandom.current().nextLong(1000000000000L,900000000000000L);
        long policy=member+1,original=member+2,debit=member+3;
        String marker="test_admin_"+UUID.randomUUID().toString().replace("-","").substring(0,8);
        try(SqlSession session=factory.openSession(false)) {
            Connection c=session.getConnection();c.setAutoCommit(false);
            try {
                phase="preflight";
                check("oracle_and_no_enabled_fixture_triggers",!c.getAutoCommit() && c.getMetaData().getDatabaseProductName().contains("Oracle") &&
                    number(c,"SELECT COUNT(*) FROM user_triggers WHERE status='ENABLED' AND table_name IN ('TBLMEMBER','TBLPOINTREWARDTYPE','TBLPOINTPOLICY','TBLPOINTTRANSACTION')").signum()==0);
                if(residue(c,member,policy,marker)!=0)throw new AssertionError("fixture identifier collision");
                exec(c,"INSERT INTO tblMember(member_id,login_id,password_hash,nickname,member_name,email,blocked_flag,withdrawn_flag,point_balance,created_at,usable_flag) VALUES(?,?,'!disabled-oracle-check!',?,?,?,'Y','N',300,SYSDATE,'N')",
                    member,marker,marker,"Oracle rollback check",marker+"@example.invalid");
                exec(c,"INSERT INTO tblPointRewardType(reward_type_id,reward_type) VALUES(?,?)",policy,marker);
                exec(c,"INSERT INTO tblPointPolicy(policy_id,reward_type_id,point_amount,limit_amount,limit_period,start_at,created_at,usable_flag,created_by) VALUES(?,?,50,300,'SQL_CHECK_ONLY',DATE '2000-01-01',SYSDATE,'Y',?)",policy,policy,member);
                seedLedger(c,original,member,policy,"SQL_CHECK_CREDIT",new BigDecimal("1000"),new BigDecimal("1000"),marker+":credit");
                seedLedger(c,debit,member,policy,"SQL_CHECK_DEBIT",new BigDecimal("-700"),new BigDecimal("300"),marker+":debit");
                PointMapper mapper=session.getMapper(PointMapper.class);

                phase="policy_update";
                PointPolicy before=mapper.lockPolicy(policy);
                PointPolicyForm form=PointPolicyForm.from(before);form.setPointAmount("75");form.setLimitAmount("500");form.setUsableFlag("N");
                int updated=mapper.updatePolicy(policy,form,member);
                PointPolicy saved=mapper.lockPolicy(policy);
                check("mapper_policy_update_and_audit",updated==1 && same(saved.getPointAmount(),"75") && same(saved.getLimitAmount(),"500") &&
                    "N".equals(saved.getUsableFlag()) && saved.getUpdatedBy()==member && saved.getCreatedBy()==member &&
                    before.getRewardTypeId().equals(saved.getRewardTypeId()) && before.getLimitPeriod().equals(saved.getLimitPeriod()) && saved.getStartAt().after(before.getStartAt()));
                form.setPointAmount("9999999999999999999");mapper.updatePolicy(policy,form,member);
                check("oracle_number19_exact_policy_value",same(mapper.lockPolicy(policy).getPointAmount(),"9999999999999999999"));
                expectSql("oracle_negative_policy_check",2290,()->exec(c,"UPDATE tblPointPolicy SET point_amount=-1 WHERE policy_id=?",policy));

                phase="baseline_ledger";
                PointMember account=mapper.lockMember(member);
                check("member_balance_matches_ledger_before_reversal",same(account.getPointBalance(),"300") && same(mapper.transactionSum(member),"300"));
                PointTransaction grant=mapper.lockTransaction(original);
                String originalRevision=grant.getRevision();
                Savepoint beforeReversal=c.setSavepoint();

                phase="grant_reversal";
                PointTransaction reversal=reversal(member+4,member,original,policy,marker+":cancel");
                int inserted=mapper.insertCancellation(reversal);
                int changed=mapper.reverseGrantBalance(member,new BigDecimal("1000"),new BigDecimal("300"),member);
                PointTransaction persisted=mapper.cancellation(original);
                check("mapper_reversal_negative_balance_and_audit",inserted==1 && changed==1 && same(mapper.member(member).getPointBalance(),"-700") &&
                    same(mapper.transactionSum(member),"-700") && same(persisted.getPointAmount(),"-1000") && same(persisted.getBalanceAfter(),"-700") &&
                    persisted.getCreatedBy()==member && persisted.getSourceId()==original && "Oracle rollback verification".equals(persisted.getCancelReason()) &&
                    originalRevision.equals(mapper.lockTransaction(original).getRevision()));

                phase="duplicate_constraints";
                PointTransaction duplicateOriginal=reversal(member+5,member,original,policy,marker+":other-request");
                expectSql("oracle_original_transaction_unique",1,()->mapper.insertCancellation(duplicateOriginal));
                PointTransaction duplicateRequest=reversal(member+6,member,debit,policy,marker+":cancel");
                expectSql("oracle_request_key_unique",1,()->mapper.insertCancellation(duplicateRequest));
                check("stale_expected_balance_updates_zero_rows",mapper.reverseGrantBalance(member,BigDecimal.ONE,new BigDecimal("300"),member)==0 && same(mapper.member(member).getPointBalance(),"-700"));

                phase="rollback_after_real_dml";
                c.rollback(beforeReversal);session.clearCache();
                check("rollback_restores_balance_and_removes_reversal",same(mapper.member(member).getPointBalance(),"300") && same(mapper.transactionSum(member),"300") &&
                    mapper.cancellation(original)==null && number(c,"SELECT COUNT(*) FROM tblPointTransaction WHERE member_id=?",member).intValueExact()==2);
                try(Connection observer=ds.getConnection()) {
                    observer.setReadOnly(true);
                    check("uncommitted_fixtures_invisible_to_other_connection",residue(observer,member,policy,marker)==0);
                }
            } finally {
                // Includes JDBC-created fixtures, even if no Mapper statement completed.
                try { c.rollback(); } finally { session.clearCache(); }
            }
        }
        phase="final_cleanup_verification";
        try(Connection observer=ds.getConnection()) {
            observer.setReadOnly(true);
            check("full_rollback_leaves_no_fixture_rows",residue(observer,member,policy,marker)==0);
        }
        System.out.println("ORACLE_POINT_WRITE_CHECKS="+passed);
        System.out.println("COMMIT_EXECUTED=false DDL_EXECUTED=false SEQUENCE_CONSUMED=false AUTH_ROWS_WRITTEN=false");
    }

    private static PointTransaction reversal(long id,long member,long original,long policy,String key) {
        PointTransaction row=new PointTransaction();
        row.setTransactionId(id);row.setMemberId(member);row.setOriginalTransactionId(original);row.setPolicyId(policy);
        row.setTransactionType("SQL_CHECK_CANCEL");row.setPointAmount(new BigDecimal("-1000"));row.setBalanceAfter(new BigDecimal("-700"));
        row.setSourceType("SQL_CHECK_ONLY");row.setSourceId(original);row.setRewardType("SQL_CHECK_ONLY");row.setRequestKey(key);
        row.setCancelReason("Oracle rollback verification");row.setCreatedBy(member);return row;
    }
    private static void seedLedger(Connection c,long id,long member,long policy,String type,BigDecimal amount,BigDecimal balance,String key) throws SQLException {
        exec(c,"INSERT INTO tblPointTransaction(transaction_id,member_id,policy_id,transaction_type,point_amount,balance_after,source_type,source_id,request_key,processed_at,created_at,usable_flag,created_by) VALUES(?,?,?,?,?,?,'SQL_CHECK_ONLY',?,?,SYSDATE,SYSDATE,'Y',?)",
            id,member,policy,type,amount,balance,id,key,member);
    }
    private static int residue(Connection c,long member,long policy,String marker) throws SQLException {
        return number(c,"SELECT COUNT(*) FROM tblMember WHERE member_id=? OR login_id=?",member,marker).intValueExact()+
            number(c,"SELECT COUNT(*) FROM tblPointRewardType WHERE reward_type_id=? OR reward_type=?",policy,marker).intValueExact()+
            number(c,"SELECT COUNT(*) FROM tblPointPolicy WHERE policy_id=?",policy).intValueExact()+
            number(c,"SELECT COUNT(*) FROM tblPointTransaction WHERE member_id=?",member).intValueExact();
    }
    private static PreparedStatement statement(Connection c,String sql,Object... args) throws SQLException {
        PreparedStatement s=c.prepareStatement(sql);s.setQueryTimeout(8);
        try {for(int i=0;i<args.length;i++)s.setObject(i+1,args[i]);return s;}
        catch(SQLException failure) {s.close();throw failure;}
    }
    private static void exec(Connection c,String sql,Object... args) throws SQLException {
        try(PreparedStatement s=statement(c,sql,args)) {if(s.executeUpdate()!=1)throw new AssertionError("unexpected fixture update count");}
    }
    private static BigDecimal number(Connection c,String sql,Object... args) throws SQLException {
        try(PreparedStatement s=statement(c,sql,args);ResultSet r=s.executeQuery()) {if(!r.next())throw new AssertionError("missing result");return r.getBigDecimal(1);}
    }
    private static String required(String name) {
        String value=System.getenv(name);if(value==null || value.isBlank())throw new IllegalArgumentException("missing environment variable");return value;
    }
    private static boolean same(BigDecimal value,String expected) {return value!=null && value.compareTo(new BigDecimal(expected))==0;}
    private static void check(String name,boolean condition) {
        if(!condition)throw new AssertionError(name);passed++;System.out.println("PASS "+name);
    }
    private interface Action {void run() throws Exception;}
    private static void expectSql(String name,int code,Action action) throws Exception {
        try {action.run();}
        catch(Exception failure) {SQLException sql=sqlCause(failure);if(sql!=null && sql.getErrorCode()==code){check(name,true);return;}throw failure;}
        throw new AssertionError(name+" was not rejected");
    }
    private static SQLException sqlCause(Throwable failure) {
        for(Throwable cause=failure;cause!=null;cause=cause.getCause())if(cause instanceof SQLException)return (SQLException)cause;
        return null;
    }
}
