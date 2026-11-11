import java.sql.*;

/** Read-only connectivity/schema check. Never prints credentials or member records. */
class CheckAdminDatabase {
    public static void main(String[] args) throws Exception {
        String url = System.getenv("HANKKI_DB_URL");
        String user = System.getenv("HANKKI_DB_USERNAME");
        String password = System.getenv("HANKKI_DB_PASSWORD");
        if (user == null || user.isBlank() || password == null || password.isBlank()) {
            System.out.println("BLOCKED: HANKKI_DB_* credentials are not configured.");
            System.exit(2);
        }
        DriverManager.setLoginTimeout(8);
        try (Connection c = DriverManager.getConnection(
                url == null ? "jdbc:oracle:thin:@localhost:1521/XEPDB1" : url, user, password)) {
            c.setAutoCommit(false);
            try (Statement s = c.createStatement()) {
                s.execute("SET TRANSACTION READ ONLY");
                System.out.println("CONNECTED: " + c.getMetaData().getDatabaseProductName()
                        + " " + c.getMetaData().getDatabaseMajorVersion());
                try (ResultSet rs = s.executeQuery("SELECT table_name, column_name, data_type, data_length, "
                        + "char_length, nullable FROM user_tab_columns WHERE table_name IN "
                        + "('TBLSERVICENOTICE','TBLMEMBER','TBLAUTH','ROLE_CATALOG') "
                        + "ORDER BY table_name, column_id")) {
                    int columns = 0;
                    while (rs.next()) {
                        columns++;
                        System.out.printf("%s.%s %s bytes=%s chars=%s nullable=%s%n",
                                rs.getString(1), rs.getString(2), rs.getString(3),
                                rs.getString(4), rs.getString(5), rs.getString(6));
                    }
                    System.out.println("ADMIN_SCHEMA_COLUMN_COUNT=" + columns);
                }
                try (ResultSet rs = s.executeQuery("SELECT table_name FROM user_tables ORDER BY table_name")) {
                    while (rs.next()) System.out.println("TABLE " + rs.getString(1));
                }
            } finally { c.rollback(); }
        } catch (SQLException e) {
            System.out.println("BLOCKED: Oracle connection/schema check failed. code="
                    + e.getErrorCode() + " state=" + e.getSQLState());
            System.exit(3);
        }
    }
}
