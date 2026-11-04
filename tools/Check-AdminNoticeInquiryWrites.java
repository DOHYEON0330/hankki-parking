import com.hankki.app.common.model.AdminPageQuery;
import com.hankki.app.inquiry.mapper.InquiryMapper;
import com.hankki.app.inquiry.model.*;
import com.hankki.app.servicenotice.mapper.ServiceNoticeMapper;
import com.hankki.app.servicenotice.model.*;
import com.hankki.app.servicenotice.service.*;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import org.apache.ibatis.datasource.unpooled.UnpooledDataSource;
import org.apache.ibatis.session.*;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.springframework.core.io.ClassPathResource;

/** Actual Oracle Mapper writes on disposable, uncommitted test_admin_ data only.
 * No sequence/DDL/authentication changes, commit, production configuration, or real-login claims. */
class CheckAdminNoticeInquiryWrites {
    private static int passed;
    private static String phase="configuration";

    public static void main(String[] args) {
        if(args.length!=1 || !"--rollback-only".equals(args[0])) {
            System.out.println("BLOCKED: specify --rollback-only for approved Oracle notice/inquiry verification.");
            System.exit(2);
        }
        try { run(); }
        catch(Exception | AssertionError failure) {
            SQLException sql=sqlCause(failure);
            System.out.println("FAIL phase="+phase+(sql==null ? "" : " oracleCode="+sql.getErrorCode()+" sqlState="+sql.getSQLState()));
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
        builder.setMapperLocations(new ClassPathResource("mappers/servicenotice/ServiceNoticeMapper.xml"),new ClassPathResource("mappers/inquiry/InquiryMapper.xml"));
        SqlSessionFactory factory=builder.getObject();
        long member=ThreadLocalRandom.current().nextLong(1000000000000L,900000000000000L);
        long inquiry=member+1,notice=member+2,reply=member+3;
        String marker="test_admin_"+UUID.randomUUID().toString().replace("-","").substring(0,8);
        String title=marker+" 공지",body=marker+" "+"한글🙂 <tag>&\n".repeat(350);
        try(SqlSession session=factory.openSession(false)) {
            Connection c=session.getConnection();c.setAutoCommit(false);
            try {
                phase="preflight";
                check("oracle_no_enabled_fixture_triggers_and_no_existing_ids",!c.getAutoCommit() && c.getMetaData().getDatabaseProductName().contains("Oracle") &&
                    number(c,"SELECT COUNT(*) FROM user_triggers WHERE status='ENABLED' AND table_name IN ('TBLMEMBER','TBLSERVICENOTICE','TBLINQUIRY','TBLSUGGESTIONREPLY')").signum()==0 &&
                    residue(c,member,inquiry,notice,reply,marker)==0);
                // Disabled/blocked fixture member, never assigned an auth row or used for real login.
                exec(c,"INSERT INTO tblMember(member_id,login_id,password_hash,nickname,member_name,email,blocked_flag,withdrawn_flag,point_balance,created_at,usable_flag) VALUES(?,?,'!disabled-oracle-check!',?,?,?,'Y','N',0,SYSDATE,'N')",
                    member,marker,marker,"Oracle rollback check",marker+"@example.invalid");
                exec(c,"INSERT INTO tblInquiry(inquiry_id,member_id,inquiry_type,title,content,public_flag,created_at,usable_flag,created_by) VALUES(?,?,?,?,?,'N',SYSDATE,'Y',?)",
                    inquiry,member,marker,marker+" 건의",body,member);
                ServiceNoticeMapper notices=session.getMapper(ServiceNoticeMapper.class);
                InquiryMapper inquiries=session.getMapper(InquiryMapper.class);

                phase="notice_insert";
                check("notice_insert_unicode_clob_and_creator",notices.insert(notice(notice,member,title,body,"Y"))==1 &&
                    noticeMatches(notices.find(notice),notice,member,title,body,"Y") && notices.find(notice).getCreatedAt()!=null && notices.find(notice).getUpdatedBy()==null);
                ServiceNoticeQuery noticeQuery=new ServiceNoticeQuery();noticeQuery.setQ(marker);noticeQuery.normalize();
                List<ServiceNoticeDto> listed=notices.search(noticeQuery,0,10);
                check("notice_search_and_count_scoped_to_fixture",notices.count(noticeQuery)==1 && listed.size()==1 && listed.get(0).getNoticeId()==notice);
                Savepoint beforeEdits=c.setSavepoint();
                String initialRevision=NoticeRevision.of(notices.lock(notice));

                phase="notice_update";
                String updatedTitle=marker+" 수정",updatedBody=body+"updated";
                ServiceNoticeDto changed=notice(notice,member,updatedTitle,updatedBody,"Y");
                check("notice_update_preserves_creator_and_records_modifier",notices.update(changed)==1 &&
                    noticeMatches(notices.find(notice),notice,member,updatedTitle,updatedBody,"Y") && notices.find(notice).getUpdatedBy()==member && notices.find(notice).getUpdatedAt()!=null);
                boolean stale=false;
                try {NoticeRevision.requireUnchanged(notices.find(notice),initialRevision);}
                catch(NoticeProblem expected) {if(expected.getStatus()!=409)throw expected;stale=true;}
                check("notice_revision_rejects_stale_oracle_row",stale);
                ServiceNoticeDto tooLong=notice(notice,member,"가".repeat(67),updatedBody,"Y");
                expectSql("notice_title_byte_limit_rejects_201_utf8_bytes",12899,()->notices.update(tooLong));
                session.clearCache();
                if(!updatedTitle.equals(notices.find(notice).getTitle()))throw new AssertionError("failed statement changed title");

                phase="notice_visibility";
                changed.setUsableFlag("N");int hidden=notices.updateVisibility(changed);
                noticeQuery.setStatus("Y");long publicCount=notices.count(noticeQuery);
                noticeQuery.setStatus("N");long hiddenCount=notices.count(noticeQuery);
                check("notice_hide_changes_public_filter_without_editing_content",hidden==1 && publicCount==0 && hiddenCount==1 && updatedBody.equals(notices.find(notice).getContent()));
                changed.setUsableFlag("Y");int restored=notices.updateVisibility(changed);
                noticeQuery.setStatus("Y");
                check("notice_restore_reenters_public_filter",restored==1 && notices.count(noticeQuery)==1 && updatedBody.equals(notices.find(notice).getContent()));
                ServiceNoticeDto missing=notice(member+99,member,title,body,"Y");
                check("missing_notice_update_changes_zero_rows",notices.update(missing)==0 && notices.updateVisibility(missing)==0 && notices.count(noticeQuery)==1);
                c.rollback(beforeEdits);session.clearCache();
                check("notice_savepoint_rollback_restores_content_and_audit",noticeMatches(notices.find(notice),notice,member,title,body,"Y") && notices.find(notice).getUpdatedAt()==null && notices.find(notice).getUpdatedBy()==null);

                phase="private_inquiry";
                InquiryDto parent=inquiries.lock(inquiry,marker);
                AdminPageQuery query=new AdminPageQuery();query.setQ(marker);query.setPublicFlag("N");query.setStatus("WAITING");
                query.normalize(Set.of("ALL","WAITING","ANSWERED"));
                boolean privateMatch=parent!=null && body.equals(parent.getContent()) && "N".equals(parent.getPublicFlag()) && parent.getAnswered()==0;
                boolean waiting=inquiries.count(query,marker)==1 && inquiries.search(query,marker).size()==1 && inquiries.summary(marker).getWaiting()==1;
                query.setPublicFlag("Y");
                check("private_inquiry_storage_filters_and_type_scope",privateMatch && waiting && inquiries.count(query,marker)==0 && inquiries.find(inquiry,marker+"x")==null);
                String parentRevision=parent.getRevision();
                Savepoint beforeReply=c.setSavepoint();

                phase="official_reply";
                SuggestionReplyDto answer=reply(reply,inquiry,member,body);
                int inserted=inquiries.insertReply(answer,member);
                List<SuggestionReplyDto> replies=inquiries.replies(inquiry);
                query.setPublicFlag("N");query.setStatus("WAITING");long unanswered=inquiries.count(query,marker);
                query.setStatus("ANSWERED");long answered=inquiries.count(query,marker);
                check("reply_insert_unicode_clob_audit_and_answered_filter",inserted==1 && replies.size()==1 && replies.get(0).getReplyId()==reply &&
                    replies.get(0).getAdminMemberId()==member && replies.get(0).getCreatedAt()!=null && body.equals(replies.get(0).getContent()) &&
                    number(c,"SELECT created_by FROM tblSuggestionReply WHERE reply_id=?",reply).longValueExact()==member &&
                    unanswered==0 && answered==1 && inquiries.summary(marker).getWaiting()==0 && parentRevision.equals(inquiries.find(inquiry,marker).getRevision()));
                expectSql("reply_primary_key_duplicate_rejected",1,()->inquiries.insertReply(answer,member));
                // A second successful Mapper change followed by an actual FK failure, then shared-transaction rollback.
                if(notices.update(notice(notice,member,marker+" atomic",body+" atomic","N"))!=1)throw new AssertionError("missing update before failure");
                SuggestionReplyDto invalidParent=reply(member+4,member+99,member,body);
                expectSql("reply_missing_inquiry_foreign_key_rejected",2291,()->inquiries.insertReply(invalidParent,member));
                c.rollback(beforeReply);session.clearCache();
                query.setStatus("WAITING");
                check("multi_mapper_rollback_removes_reply_and_restores_notice",inquiries.replies(inquiry).isEmpty() &&
                    inquiries.count(query,marker)==1 && inquiries.find(inquiry,marker).getAnswered()==0 &&
                    noticeMatches(notices.find(notice),notice,member,title,body,"Y") && notices.find(notice).getUpdatedBy()==null);
                try(Connection observer=ds.getConnection()) {
                    observer.setReadOnly(true);
                    check("uncommitted_fixtures_invisible_to_other_connection",residue(observer,member,inquiry,notice,reply,marker)==0);
                }
            }finally{
                try {c.rollback();}
                catch(SQLException failure) {try{c.abort(Runnable::run);}catch(SQLException abortFailure){failure.addSuppressed(abortFailure);}throw failure;}
                finally{session.clearCache();}
            }
        }
        phase="final_cleanup";
        try(Connection observer=ds.getConnection()) {
            observer.setReadOnly(true);
            check("full_rollback_leaves_no_fixture_rows",residue(observer,member,inquiry,notice,reply,marker)==0);
        }
        System.out.println("ORACLE_NOTICE_INQUIRY_WRITE_CHECKS="+passed);
        System.out.println("FIXTURE_ROWS_REMAINING=0 COMMIT_EXECUTED=false DDL_EXECUTED=false SEQUENCE_CONSUMED=false AUTH_ROWS_WRITTEN=false");
    }

    private static ServiceNoticeDto notice(long id,long actor,String title,String body,String flag) {
        ServiceNoticeDto row=new ServiceNoticeDto();row.setNoticeId(id);row.setAdminMemberId(actor);row.setCreatedBy(actor);row.setUpdatedBy(actor);
        row.setTitle(title);row.setContent(body);row.setUsableFlag(flag);return row;
    }
    private static SuggestionReplyDto reply(long id,long inquiry,long actor,String body) {
        SuggestionReplyDto row=new SuggestionReplyDto();row.setReplyId(id);row.setInquiryId(inquiry);row.setAdminMemberId(actor);row.setContent(body);return row;
    }
    private static boolean noticeMatches(ServiceNoticeDto row,long id,long actor,String title,String body,String flag) {
        return row!=null && row.getNoticeId()==id && row.getAdminMemberId()==actor && row.getCreatedBy()==actor &&
            title.equals(row.getTitle()) && body.equals(row.getContent()) && flag.equals(row.getUsableFlag());
    }
    private static int residue(Connection c,long member,long inquiry,long notice,long reply,String marker) throws SQLException {
        return number(c,"SELECT COUNT(*) FROM tblMember WHERE member_id=? OR login_id=?",member,marker).intValueExact()+
            number(c,"SELECT COUNT(*) FROM tblInquiry WHERE inquiry_id=? OR inquiry_type=?",inquiry,marker).intValueExact()+
            number(c,"SELECT COUNT(*) FROM tblServiceNotice WHERE notice_id=? OR INSTR(title,?)>0",notice,marker).intValueExact()+
            number(c,"SELECT COUNT(*) FROM tblSuggestionReply WHERE reply_id=? OR inquiry_id=?",reply,inquiry).intValueExact();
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
    private static void check(String name,boolean condition) {
        if(!condition)throw new AssertionError(name);passed++;System.out.println("PASS "+name);
    }
    private static String required(String name) {
        String value=System.getenv(name);if(value==null || value.isBlank())throw new IllegalArgumentException("missing environment variable");return value;
    }
    private interface Action {void run() throws Exception;}
    private static void expectSql(String name,int code,Action action) throws Exception {
        try{action.run();}catch(Exception failure){SQLException sql=sqlCause(failure);if(sql!=null && sql.getErrorCode()==code){check(name,true);return;}throw failure;}
        throw new AssertionError(name+" was not rejected");
    }
    private static SQLException sqlCause(Throwable failure) {
        for(Throwable cause=failure;cause!=null;cause=cause.getCause())if(cause instanceof SQLException)return (SQLException)cause;
        return null;
    }
}
