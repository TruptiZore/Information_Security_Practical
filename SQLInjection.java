
import java.sql.*;

public class SQLInjection {
    private static final String JDBC_URL = "jdbc:mysql://localhost:3306/test_db";
    private static final String DB_USER  = "root";
    private static final String DB_PASS  = "root";

    public static void main(String[] args) {
        System.out.println("\n--- Trupti Rajgonda Zore , 24UAM316 ---\n");

        String[] test_inputs = { "Trupti","' OR '1'='1"};

        try (Connection conn = DriverManager.getConnection(JDBC_URL, DB_USER, DB_PASS)) {
            System.out.println("Connected to DB"); 
            for (String p : test_inputs) {
                runVulnerable(conn, p);
                runParameterized(conn, p);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    private static void runVulnerable(Connection conn, String name) {
        String sql = "SELECT id, name, email FROM users WHERE name = '" + name + "'";
        System.out.println("[VULNERABLE] Executing SQL: " + sql);
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            printResults(rs);
        } catch (SQLException e) {
            System.out.println("[VULNERABLE] Error: " + e.getMessage());
        }
    }
    private static void runParameterized(Connection conn, String name) {
        String sql = "SELECT id, name, email FROM users WHERE name = ?";
        System.out.println("[SAFE] Executing parameterized SQL: " + sql + "  params: [" + name + "]");
        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, name);
            try (ResultSet rs = pst.executeQuery()) {
                printResults(rs);
            }
        } catch (SQLException e) {
            System.out.println("[SAFE] Error: " + e.getMessage());
        }
    }

    private static void printResults(ResultSet rs) throws SQLException {
        boolean any = false;
        while (rs.next()) {
            any = true;
            System.out.printf("id=%d, name=%s, email=%s%n", rs.getInt("id"),rs.getString("name"),rs.getString("email"));
        }
        if (!any) {
            System.out.println("No records present !!");
        }
    }
}

