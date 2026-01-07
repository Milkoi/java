package DAO;

import Database.DatabaseConnection;
import java.sql.*;
import org.jfree.data.category.DefaultCategoryDataset; // Import JFreeChart

public class ThongKeDAO {

    // 1. Đếm số lượng chung
    public int getCount(String tableName, String condition) {
        int count = 0;
        String sql = "SELECT COUNT(*) FROM " + tableName;
        if (condition != null && !condition.isEmpty()) {
            sql += " WHERE " + condition;
        }
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                count = rs.getInt(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return count;
    }

    // 2. Tính tổng doanh thu
    public double getTongDoanhThu() {
        double total = 0;
        // Cột [Tổng tiền] là cột tính toán (Computed column) trong SQL của bạn, vẫn SUM được bình thường
        String sql = "SELECT SUM([Tổng tiền]) FROM hoa_don"; 
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                total = rs.getDouble(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return total;
    }

    // 3. Lấy dữ liệu vẽ biểu đồ (Doanh thu theo tháng)
    public DefaultCategoryDataset getDoanhThuTheoThang() {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        // Gom nhóm theo tháng và tính tổng tiền
        String sql = "SELECT [Tháng], SUM([Tổng tiền]) FROM hoa_don GROUP BY [Tháng] ORDER BY [Tháng]";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                String thang = rs.getString(1);
                double tien = rs.getDouble(2);
                dataset.addValue(tien, "Doanh thu", thang);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return dataset;
    }
}