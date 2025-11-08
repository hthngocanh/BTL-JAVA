package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static Connection conn;
    private static final String URL = "jdbc:sqlserver://localhost:1434;databaseName=TaskManageDB;encrypt=true;trustServerCertificate=true";
    private static final String USER = "sa";
    private static final String PASSWORD = "Htna2206!";

    static {
        // Đăng ký driver khi class được load
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            System.out.println("✅ Đã đăng ký SQL Server Driver thành công!");
        } catch (ClassNotFoundException e) {
            System.out.println("❌ Không tìm thấy SQL Server Driver!");
            e.printStackTrace();
        }
    }

    private DBConnection() {}

    public static Connection getConnection() {
        try {
            if (conn == null || conn.isClosed()) {
                conn = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("✅ Kết nối SQL Server thành công!");
                System.out.println("📊 Database đang kết nối: " + conn.getCatalog());
            }
        } catch (SQLException e) {
            System.out.println("❌ Lỗi kết nối SQL Server!");
            System.out.println("🔧 URL: " + URL);
            System.out.println("👤 User: " + USER);
            e.printStackTrace();
        }
        return conn;
    }

    public static void closeConnection() {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
                System.out.println("✅ Đóng kết nối SQL Server thành công!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Phương thức test kết nối
    public static boolean testConnection() {
        try (Connection testConn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            System.out.println("✅ Test kết nối thành công!");
            return true;
        } catch (SQLException e) {
            System.out.println("❌ Test kết nối thất bại!");
            e.printStackTrace();
            return false;
        }
    }
}