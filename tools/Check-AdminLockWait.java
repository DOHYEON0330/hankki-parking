import com.hankki.app.admin.mapper.AdminBusinessMapper;
import java.sql.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.BiFunction;
import org.apache.ibatis.datasource.unpooled.UnpooledDataSource;
import org.apache.ibatis.session.*;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

/** Two real Oracle connections run the production lock statements and always roll back.
 * Writes nothing, consumes no sequence numbers, and holds existing rows for a few seconds only. */
class CheckAdminLockWait {
    private static final int RESOURCE_BUSY_TIMEOUT = 30006;

    public static void main(String[] args) throws Exception {
        if (args.length != 1 || !"--read-only-locks".equals(args[0])) {
            System.out.println("BLOCKED: specify --read-only-locks.");
            System.exit(2);
        }
        ExecutorService worker = Executors.newSingleThreadExecutor();
        try {
            run(worker);
            System.out.println("ALL PASS");
        } catch (Exception | AssertionError failure) {
            SQLException sql = null;
            for (Throwable c = failure; c != null; c = c.getCause()) if (c instanceof SQLException) { sql = (SQLException) c; break; }
            System.out.println("FAIL " + (sql == null ? failure.getMessage() : "oracleCode=" + sql.getErrorCode()));
            System.exit(1);
        } finally {
            worker.shutdownNow();
        }
    }

    private static void run(ExecutorService worker) throws Exception {
        DriverManager.setLoginTimeout(8);
        SqlSessionFactoryBean builder = new SqlSessionFactoryBean();
        builder.setDataSource(new UnpooledDataSource("oracle.jdbc.OracleDriver", env("HANKKI_DB_URL"), env("HANKKI_DB_USERNAME"), env("HANKKI_DB_PASSWORD")));
        // Without this, each statement auto-commits and the lock ends with the statement.
        builder.setTransactionFactory(new JdbcTransactionFactory());
        builder.setConfigLocation(new ClassPathResource("config/mybatis-config.xml"));
        builder.setMapperLocations(new PathMatchingResourcePatternResolver().getResources("classpath*:mappers/**/*.xml"));
        SqlSessionFactory factory = builder.getObject();

        long[] target = new long[3];
        try (SqlSession session = factory.openSession(false); Statement s = session.getConnection().createStatement();
             ResultSet r = s.executeQuery("SELECT facility_id, member_id, application_id FROM tblBusinessApplication WHERE member_id IS NOT NULL ORDER BY application_id FETCH FIRST 1 ROW ONLY")) {
            if (!r.next()) throw new AssertionError("no business application to lock");
            for (int i = 0; i < 3; i++) target[i] = r.getLong(i + 1);
            session.rollback(true);
        }
        check("facility", target[0], (m, id) -> m.lockFacility(id), factory, worker);
        check("applicant", target[1], (m, id) -> m.lockApplicant(id), factory, worker);
        check("application", target[2], (m, id) -> m.lockApplication(id), factory, worker);
    }

    private static void check(String name, long id, BiFunction<AdminBusinessMapper, Long, Long> lock, SqlSessionFactory factory, ExecutorService worker) throws Exception {
        try (SqlSession holder = factory.openSession(false); SqlSession waiter = factory.openSession(false)) {
            AdminBusinessMapper first = holder.getMapper(AdminBusinessMapper.class);
            AdminBusinessMapper second = waiter.getMapper(AdminBusinessMapper.class);
            if (!Objects.equals(lock.apply(first, id), id)) throw new AssertionError(name + " lock returned another row");
            long started = System.nanoTime();
            try {
                lock.apply(second, id);
                throw new AssertionError(name + " second connection was not blocked");
            } catch (RuntimeException expected) {
                SQLException sql = null;
                for (Throwable c = expected; c != null; c = c.getCause()) if (c instanceof SQLException) { sql = (SQLException) c; break; }
                if (sql == null || sql.getErrorCode() != RESOURCE_BUSY_TIMEOUT) throw expected;
            }
            double waited = (System.nanoTime() - started) / 1e9;
            if (waited < 4) throw new AssertionError(name + " timed out too early");
            System.out.printf("PASS %s_second_connection_waits_then_times_out seconds=%.1f%n", name, waited);
            waiter.rollback(true);

            Future<Long> queued = worker.submit(() -> lock.apply(second, id));
            Thread.sleep(1000);
            if (queued.isDone()) throw new AssertionError(name + " queued request did not wait");
            holder.rollback(true);
            if (!Objects.equals(queued.get(4, TimeUnit.SECONDS), id)) throw new AssertionError(name + " queued request got another row");
            System.out.println("PASS " + name + "_queued_request_proceeds_after_release");
            waiter.rollback(true);
        }
    }

    private static String env(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) throw new IllegalArgumentException("missing environment value " + name);
        return value;
    }
}
