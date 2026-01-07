package DAO;

import Database.DatabaseConnection;
import Models.PhongTro;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for PhongTro (Rental Room) entity
 */
public class PhongTroDAO {
    
    /**
     * Get all rental rooms
     */
    public List<PhongTro> getAll() throws SQLException {
        List<PhongTro> list = new ArrayList<>();
        String sql = "SELECT [Mã phòng], [Số tầng], [Loại phòng], [Diện tích], [Giá phòng], " +
                     "[Tiện nghi], [Trạng thái], [Ảnh], [Khu vực] FROM phong_tro";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                PhongTro phong = new PhongTro(
                    rs.getString("Mã phòng"),
                    rs.getInt("Số tầng"),
                    rs.getString("Loại phòng"),
                    rs.getFloat("Diện tích"),
                    rs.getFloat("Giá phòng"),
                    rs.getString("Tiện nghi"),
                    rs.getString("Trạng thái"),
                    rs.getString("Ảnh"),
                    rs.getString("Khu vực")
                );
                list.add(phong);
            }
        }
        return list;
    }
    
    /**
     * Get room by ID
     */
    public PhongTro getById(String maPhong) throws SQLException {
        String sql = "SELECT [Mã phòng], [Số tầng], [Loại phòng], [Diện tích], [Giá phòng], " +
                     "[Tiện nghi], [Trạng thái], [Ảnh], [Khu vực] FROM phong_tro WHERE [Mã phòng] = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, maPhong);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new PhongTro(
                        rs.getString("Mã phòng"),
                        rs.getInt("Số tầng"),
                        rs.getString("Loại phòng"),
                        rs.getFloat("Diện tích"),
                        rs.getFloat("Giá phòng"),
                        rs.getString("Tiện nghi"),
                        rs.getString("Trạng thái"),
                        rs.getString("Ảnh"),
                        rs.getString("Khu vực")
                    );
                }
            }
        }
        return null;
    }
    
    /**
     * Insert new room
     */
    public boolean insert(PhongTro phong) throws SQLException {
        String sql = "INSERT INTO phong_tro ([Mã phòng], [Số tầng], [Loại phòng], [Diện tích], " +
                     "[Giá phòng], [Tiện nghi], [Trạng thái], [Ảnh], [Khu vực]) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, phong.getMaPhong());
            pstmt.setInt(2, phong.getSoTang());
            pstmt.setString(3, phong.getLoaiPhong());
            pstmt.setFloat(4, phong.getDienTich());
            pstmt.setFloat(5, phong.getGiaPhong());
            pstmt.setString(6, phong.getTienNghi());
            pstmt.setString(7, phong.getTrangThai());
            pstmt.setString(8, phong.getAnh());
            pstmt.setString(9, phong.getKhuVuc());
            
            return pstmt.executeUpdate() > 0;
        }
    }
    
    /**
     * Update room
     */
    public boolean update(PhongTro phong) throws SQLException {
        String sql = "UPDATE phong_tro SET [Số tầng] = ?, [Loại phòng] = ?, [Diện tích] = ?, " +
                     "[Giá phòng] = ?, [Tiện nghi] = ?, [Trạng thái] = ?, [Ảnh] = ?, [Khu vực] = ? " +
                     "WHERE [Mã phòng] = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, phong.getSoTang());
            pstmt.setString(2, phong.getLoaiPhong());
            pstmt.setFloat(3, phong.getDienTich());
            pstmt.setFloat(4, phong.getGiaPhong());
            pstmt.setString(5, phong.getTienNghi());
            pstmt.setString(6, phong.getTrangThai());
            pstmt.setString(7, phong.getAnh());
            pstmt.setString(8, phong.getKhuVuc());
            pstmt.setString(9, phong.getMaPhong());
            
            return pstmt.executeUpdate() > 0;
        }
    }
    
    /**
     * Delete room
     */
    public boolean delete(String maPhong) throws SQLException {
        String sql = "DELETE FROM phong_tro WHERE [Mã phòng] = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, maPhong);
            return pstmt.executeUpdate() > 0;
        }
    }
    private int executeCountQuery(String sql) throws SQLException {
        int count = 0;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            if (rs.next()) {
                count = rs.getInt(1);
            }
        }
        return count;
    }
    
    /**
     * Lấy tổng số tất cả phòng trọ
     * @return Tổng số phòng
     */
    public int countTotalRooms() throws SQLException {
        String sql = "SELECT COUNT(*) FROM phong_tro";
        return executeCountQuery(sql);
    }

    /**
     * Lấy tổng số phòng trọ còn trống (Trạng thái = N'Trống')
     * @return Tổng số phòng trống
     */
    public int countVacantRooms() throws SQLException {
        // Lưu ý: Dùng N'Trống' trong SQL để khớp với NVARCHAR
        String sql = "SELECT COUNT(*) FROM phong_tro WHERE [Trạng thái] = N'Trống'";
        return executeCountQuery(sql);
    }
    /**
     * Get available rooms
     */
    public List<PhongTro> getAvailableRooms() throws SQLException {
        List<PhongTro> list = new ArrayList<>();
        String sql = "SELECT [Mã phòng], [Số tầng], [Loại phòng], [Diện tích], [Giá phòng], " +
                     "[Tiện nghi], [Trạng thái], [Ảnh], [Khu vực] FROM phong_tro WHERE [Trạng thái] = N'Trống'";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                PhongTro phong = new PhongTro(
                    rs.getString("Mã phòng"),
                    rs.getInt("Số tầng"),
                    rs.getString("Loại phòng"),
                    rs.getFloat("Diện tích"),
                    rs.getFloat("Giá phòng"),
                    rs.getString("Tiện nghi"),
                    rs.getString("Trạng thái"),
                    rs.getString("Ảnh"),
                    rs.getString("Khu vực")
                );
                list.add(phong);
            }
        }
        return list;
    }
}
