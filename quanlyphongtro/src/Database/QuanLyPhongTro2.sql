package Utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Connectdatabase {
    // SQL Server Configuration
    private static final String SERVER = "localhost";
    private static final String PORT = "1433";
    private static final String DATABASE = "QLphongtro2";  // Chính xác tên database
    private static final String USERNAME = "sa";            // Username SQL Server
    private static final String PASSWORD = "123456";        // Password SQL Server (thay đổi nếu cần)
    
    // Connection URL
    private static final String URL = "jdbc:sqlserver://" + SERVER + ":" + PORT + 
                                      ";databaseName=" + DATABASE + 
                                      ";encrypt=false;trustServerCertificate=true";
    
    private static Connection connection;
    
    /**
     * Get database connection
     */
    public static Connection getConnection() throws SQLException {
        try {
            // Load SQL Server Driver
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
                System.out.println("✓ Kết nối database thành công!");
            }
            return connection;
        } catch (ClassNotFoundException e) {
            System.err.println("✗ Lỗi: Driver SQL Server không tìm thấy!");
            System.err.println("Vui lòng thêm file mssql-jdbc-12.x.x.jre11.jar vào Libraries");
            throw new SQLException("Driver not found", e);
        } catch (SQLException e) {
            System.err.println("✗ Lỗi kết nối database:");
            System.err.println("  - Server: " + SERVER);
            System.err.println("  - Port: " + PORT);
            System.err.println("  - Database: " + DATABASE);
            System.err.println("  - Thông báo lỗi: " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * Close database connection
     */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("✓ Đóng kết nối database thành công!");
            }
        } catch (SQLException e) {
            System.err.println("✗ Lỗi khi đóng kết nối: " + e.getMessage());
        }
    }
    
    /**
     * Test connection
     */
    public static void testConnection() {
        try {
            Connection conn = getConnection();
            if (conn != null && !conn.isClosed()) {
                System.out.println("✓ Database connection test PASSED!");
            }
        } catch (SQLException e) {
            System.err.println("✗ Database connection test FAILED!");
            e.printStackTrace();
        }
    }
}