import com.hankki.app.admin.mapper.AdminBusinessMapper;
import com.hankki.app.admin.mapper.AdminFacilityMapper;
import com.hankki.app.admin.mapper.AdminMemberMapper;
import com.hankki.app.admin.model.AdminBusinessApplicationDto;
import com.hankki.app.admin.model.AdminFacilityUsableRequest;
import com.hankki.app.admin.model.AdminMemberBlockRequest;
import com.hankki.app.chat.mapper.ChatMessageMapper;
import com.hankki.app.chat.model.ChatMessageDto;
import com.hankki.app.chat.model.ChatReportSummaryDto;
import com.hankki.app.member.mapper.MyPageMapper;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import org.apache.ibatis.datasource.unpooled.UnpooledDataSource;
import org.apache.ibatis.session.*;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

/** Real mapper writes across the merged member, business, facility and chat flows.
 * Everything uses disposable test_admin_ rows in one transaction that always rolls back.
 * Rollback cannot return sequence numbers, so each run skips a few of them. Never commits or changes schema. */
class CheckAdminIntegrationWrites {
    private static String phase = "configuration";

    public static void main(String[] args) {
        if (args.length != 1 || !"--rollback-only".equals(args[0])) {
            System.out.println("BLOCKED: specify --rollback-only.");
            System.exit(2);
        }
        try { run(); }
        catch (Exception | AssertionError failure) {
            SQLException sql = sqlCause(failure);
            System.out.println("FAIL phase=" + phase + (sql == null ? " " + failure.getMessage() : " oracleCode=" + sql.getErrorCode() + " sqlState=" + sql.getSQLState()));
            System.exit(1);
        }
    }

    private static void run() throws Exception {
        DriverManager.setLoginTimeout(8);
        String url = required("HANKKI_DB_URL");
        UnpooledDataSource ds = new UnpooledDataSource(url.startsWith("jdbc:h2:") ? "org.h2.Driver" : "oracle.jdbc.OracleDriver", url, required("HANKKI_DB_USERNAME"), System.getenv("HANKKI_DB_PASSWORD"));
        SqlSessionFactoryBean builder = new SqlSessionFactoryBean();
        builder.setDataSource(ds);
        JdbcTransactionFactory transactions = new JdbcTransactionFactory();
        Properties options = new Properties();
        options.setProperty("skipSetAutoCommitOnClose", "true");
        transactions.setProperties(options);
        builder.setTransactionFactory(transactions);
        builder.setConfigLocation(new ClassPathResource("config/mybatis-config.xml"));
        builder.setMapperLocations(new PathMatchingResourcePatternResolver().getResources("classpath*:mappers/**/*.xml"));
        SqlSessionFactory factory = builder.getObject();

        long base = ThreadLocalRandom.current().nextLong(1000000000000L, 900000000000000L);
        long applicant = base, other = base + 1, facility = base + 10, room = base + 20;
        String marker = "test_admin_" + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        Throwable first = null;
        try {
            try (SqlSession session = factory.openSession(false)) {
                Connection c = session.getConnection();
                c.setAutoCommit(false);
                try {
                    phase = "fixture";
                    check("autocommit_off", !c.getAutoCommit());
                    check("no_rows_before_run", residue(c, base, marker) == 0);
                    for (int i = 0; i < 2; i++) exec(c, "INSERT INTO tblMember(member_id,login_id,password_hash,nickname,member_name,email,blocked_flag,withdrawn_flag,point_balance,created_at,usable_flag) VALUES(?,?,'!disabled-oracle-check!',?,?,?,'N','N',0,SYSDATE,'Y')",
                        base + i, marker + i, marker + i, "Oracle rollback check", marker + i + "@example.invalid");
                    exec(c, "INSERT INTO tblFacility(facility_id,facility_type,facility_name,latitude,longitude,created_at,usable_flag) VALUES(?,'RESTAURANT',?,37.5,127.0,SYSDATE,'Y')", facility, marker);

                    phase = "business_apply";
                    MyPageMapper mypage = session.getMapper(MyPageMapper.class);
                    AdminBusinessMapper business = session.getMapper(AdminBusinessMapper.class);
                    Long application = mypage.nextApplicationId();
                    check("apply_saved", mypage.insertBusinessApplication(application, applicant, facility, marker) == 1);
                    check("apply_stores_facility_type", "RESTAURANT".equals(text(c, "SELECT place_type FROM tblBusinessApplication WHERE application_id=?", application)));
                    check("second_pending_apply_blocked", mypage.insertBusinessApplication(mypage.nextApplicationId(), applicant, facility, marker) == 0);
                    AdminBusinessApplicationDto dto = business.findById(application);
                    check("admin_sees_application", dto != null && "PENDING".equals(dto.getApprovalStatus()));

                    phase = "business_approve";
                    check("approve_updates_status", business.approve(application, marker, other) == 1);
                    check("approve_inserts_role", business.insertAuth(applicant, 2) == 1);
                    check("approve_links_facility", business.insertManager(facility, applicant, other) == 1);
                    check("role_is_restaurant", number(c, "SELECT role_id FROM tblAuth WHERE member_id=?", applicant).intValueExact() == 2);
                    check("approved_facility_blocks_other_apply", mypage.insertBusinessApplication(mypage.nextApplicationId(), other, facility, marker) == 0);
                    Long managerId = number(c, "SELECT business_manager_id FROM tblBusinessManager WHERE member_id=?", applicant).longValueExact();
                    check("manager_detail_reads", business.findManagerById(managerId) != null);
                    check("business_stats_read", business.findStats() != null);

                    phase = "business_revoke";
                    check("revoke_unlinks_facility", business.revokeManager(facility, applicant, other) == 1);
                    check("revoke_deletes_role", business.deleteBusinessAuth(applicant) == 1);
                    check("revoke_updates_status", business.revoke(application, marker, other) == 1);
                    check("role_removed", number(c, "SELECT COUNT(*) FROM tblAuth WHERE member_id=?", applicant).signum() == 0);

                    phase = "member_block";
                    AdminMemberMapper members = session.getMapper(AdminMemberMapper.class);
                    AdminMemberBlockRequest block = new AdminMemberBlockRequest();
                    block.setMemberId(applicant);
                    block.setBlockReason(marker);
                    block.setAdminMemberId(other);
                    check("block_saved", members.block(block) == 1);
                    check("block_is_set", "Y".equals(text(c, "SELECT blocked_flag FROM tblMember WHERE member_id=?", applicant)));
                    check("unblock_saved", members.unblock(block) == 1);

                    phase = "facility_usable";
                    AdminFacilityMapper facilities = session.getMapper(AdminFacilityMapper.class);
                    AdminFacilityUsableRequest usable = new AdminFacilityUsableRequest();
                    usable.setFacilityId(facility);
                    usable.setUsableFlag("N");
                    usable.setAdminMemberId(other);
                    check("facility_hidden", facilities.updateUsable(usable) == 1);
                    usable.setUsableFlag("Y");
                    check("facility_shown", facilities.updateUsable(usable) == 1);

                    phase = "chat_report";
                    ChatMessageMapper chat = session.getMapper(ChatMessageMapper.class);
                    exec(c, "INSERT INTO tblChatRoom(room_id,facility_id,room_name,place_type,created_at,usable_flag) VALUES(?,?,?,'RESTAURANT',SYSDATE,'Y')", room, facility, marker);
                    ChatMessageDto message = new ChatMessageDto();
                    message.setRoomId(room);
                    message.setMemberId(applicant);
                    message.setMessageType("REPORT");
                    message.setContent(marker);
                    message.setRequestKey(marker);
                    message.setGpsStatus("VERIFIED");
                    check("report_message_saved", chat.insertMessage(message) == 1);
                    Long item = chat.findReportItemId("CROWD_LEVEL");
                    check("crowd_report_item_exists", item != null);
                    check("report_saved", chat.insertMemberReport(chat.nextMemberReportId(), facility, message.getMessageId(), item, "HIGH", "문자", "APPROVED", "시험", "VERIFIED", applicant) == 1);
                    ChatReportSummaryDto summary = chat.findRecentReportSummary(room);
                    check("summary_counts_report", summary.getMemberCount() == 1 && "HIGH".equals(summary.getCrowdLevel()));
                    ChatMessageDto far = new ChatMessageDto();
                    far.setRoomId(room);
                    far.setMemberId(other);
                    far.setMessageType("REPORT");
                    far.setContent(marker);
                    far.setRequestKey(marker + "f");
                    far.setGpsStatus("NOT_VERIFIED");
                    check("far_report_message_saved", chat.insertMessage(far) == 1);
                    check("far_report_saved_without_gps", chat.insertMemberReport(chat.nextMemberReportId(), facility, far.getMessageId(), item, "LOW", "문자", "PENDING", "시험", "NOT_VERIFIED", other) == 1);
                    check("far_report_gps_stays_unverified", "NOT_VERIFIED".equals(text(c, "SELECT gps_status FROM tblMemberReport WHERE message_id=?", far.getMessageId())));
                    check("far_report_excluded_from_summary", chat.findRecentReportSummary(room).getMemberCount() == 1);
                } finally {
                    phase = "rollback";
                    session.rollback(true);
                }
            }
        } catch (Exception | AssertionError failure) {
            first = failure;
            throw failure;
        } finally {
            String failedPhase = phase;
            phase = "residue";
            try (Connection fresh = DriverManager.getConnection(url, required("HANKKI_DB_USERNAME"), System.getenv("HANKKI_DB_PASSWORD"))) {
                int left = residue(fresh, base, marker);
                if (left != 0) throw new AssertionError("rows left after rollback: " + left);
                System.out.println("PASS no_rows_after_rollback");
            } catch (Exception | AssertionError cleanup) {
                if (first == null) throw cleanup;
                System.out.println("WARN residue check failed after an earlier failure");
            }
            phase = failedPhase;
        }
        System.out.println("ALL PASS");
    }

    private static int residue(Connection c, long base, String marker) throws SQLException {
        return number(c, "SELECT COUNT(*) FROM tblMember WHERE member_id IN (?,?) OR INSTR(login_id,?)>0", base, base + 1, marker).intValueExact()
            + number(c, "SELECT COUNT(*) FROM tblFacility WHERE facility_id=? OR INSTR(facility_name,?)>0", base + 10, marker).intValueExact()
            + number(c, "SELECT COUNT(*) FROM tblAuth WHERE member_id IN (?,?)", base, base + 1).intValueExact()
            + number(c, "SELECT COUNT(*) FROM tblBusinessApplication WHERE member_id IN (?,?)", base, base + 1).intValueExact()
            + number(c, "SELECT COUNT(*) FROM tblBusinessManager WHERE member_id IN (?,?)", base, base + 1).intValueExact()
            + number(c, "SELECT COUNT(*) FROM tblChatRoom WHERE room_id=?", base + 20).intValueExact()
            + number(c, "SELECT COUNT(*) FROM tblChatMessage WHERE INSTR(request_key,?)>0", marker).intValueExact();
    }
    private static PreparedStatement statement(Connection c, String sql, Object... args) throws SQLException {
        PreparedStatement s = c.prepareStatement(sql);
        s.setQueryTimeout(8);
        try { for (int i = 0; i < args.length; i++) s.setObject(i + 1, args[i]); return s; }
        catch (SQLException e) { s.close(); throw e; }
    }
    private static void exec(Connection c, String sql, Object... args) throws SQLException {
        try (PreparedStatement s = statement(c, sql, args)) { if (s.executeUpdate() != 1) throw new AssertionError("unexpected fixture update count"); }
    }
    private static BigDecimal number(Connection c, String sql, Object... args) throws SQLException {
        try (PreparedStatement s = statement(c, sql, args); ResultSet r = s.executeQuery()) { if (!r.next()) throw new AssertionError("missing result"); return r.getBigDecimal(1); }
    }
    private static String text(Connection c, String sql, Object... args) throws SQLException {
        try (PreparedStatement s = statement(c, sql, args); ResultSet r = s.executeQuery()) { if (!r.next()) throw new AssertionError("missing result"); return r.getString(1); }
    }
    private static void check(String name, boolean condition) {
        if (!condition) throw new AssertionError(name);
        System.out.println("PASS " + name);
    }
    private static String required(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) throw new IllegalArgumentException("missing environment value " + name);
        return value;
    }
    private static SQLException sqlCause(Throwable failure) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) if (cause instanceof SQLException) return (SQLException) cause;
        return null;
    }
}
