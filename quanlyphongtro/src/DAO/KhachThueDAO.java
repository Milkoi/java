package DAO;

import Database.DatabaseConnection;
import Models.KhachThue;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for KhachThue (Tenant) entity
 */
public class KhachThueDAO {
    
    /**
     * Lấy tất cả khách thuê
     */
    public List<KhachThue> getAll() throws SQLException {
        List<KhachThue> list = new ArrayList<>();
        // SỬA LẠI: Dùng [Địa chỉ] thay vì [Quê quán] để khớp với CSDL cũ
        String sql = "SELECT [Mã khách thuê], [Mã phòng], [Họ tên], [Ngày sinh], [Giới tính], " +
                     "[Điện thoại], [Email], [Địa chỉ], [CCCD], [Nghề nghiệp] FROM khach_thue";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                // Xử lý Date: Lấy java.sql.Date từ DB
                java.sql.Date sqlDate = rs.getDate("Ngày sinh");
                // Chuyển sang java.util.Date cho Model (hoặc để nguyên vì sql.Date là con của util.Date)
                java.util.Date utilDate = (sqlDate != null) ? new java.util.Date(sqlDate.getTime()) : null;

                KhachThue khach = new KhachThue(
                    rs.getString("Mã khách thuê"),
                    rs.getString("Mã phòng"),
                    rs.getString("Họ tên"),
                    utilDate, // Đã fix lỗi Date
                    rs.getString("Giới tính"),
                    rs.getString("Điện thoại"),
                    rs.getString("Email"),
                    rs.getString("Địa chỉ"), // Đã fix lỗi tên cột
                    rs.getString("CCCD"),
                    rs.getString("Nghề nghiệp")
                );
                list.add(khach);
            }
        }
        return list;
    }
    
    /**
     * Lấy khách thuê theo ID
     */
    public KhachThue getById(String maKhachThue) throws SQLException {
        String sql = "SELECT [Mã khách thuê], [Mã phòng], [Họ tên], [Ngày sinh], [Giới tính], " +
                     "[Điện thoại], [Email], [Địa chỉ], [CCCD], [Nghề nghiệp] FROM khach_thue WHERE [Mã khách thuê] = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, maKhachThue);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    java.sql.Date sqlDate = rs.getDate("Ngày sinh");
                    java.util.Date utilDate = (sqlDate != null) ? new java.util.Date(sqlDate.getTime()) : null;

                    return new KhachThue(
                        rs.getString("Mã khách thuê"),
                        rs.getString("Mã phòng"),
                        rs.getString("Họ tên"),
                        utilDate,
                        rs.getString("Giới tính"),
                        rs.getString("Điện thoại"),
                        rs.getString("Email"),
                        rs.getString("Địa chỉ"),
                        rs.getString("CCCD"),
                        rs.getString("Nghề nghiệp")
                    );
                }
            }
        }
        return null;
    }
    
    /**
     * Thêm mới khách thuê
     */
    public boolean insert(KhachThue khach) throws SQLException {
        String sql = "INSERT INTO khach_thue ([Mã khách thuê], [Mã phòng], [Họ tên], [Ngày sinh], " +
                     "[Giới tính], [Điện thoại], [Email], [Địa chỉ], [CCCD], [Nghề nghiệp]) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, khach.getMaKhachThue());
            pstmt.setString(2, khach.getMaPhong());
            pstmt.setString(3, khach.getHoTen());
            
            // XỬ LÝ DATE: Chuyển java.util.Date (từ giao diện) -> java.sql.Date (vào CSDL)
            if (khach.getNgaySinh() != null) {
                pstmt.setDate(4, new java.sql.Date(khach.getNgaySinh().getTime()));
            } else {
                pstmt.setNull(4, java.sql.Types.DATE);
            }
            
            pstmt.setString(5, khach.getGioiTinh());
            pstmt.setString(6, khach.getDienThoai());
            pstmt.setString(7, khach.getEmail());
            pstmt.setString(8, khach.getDiaChi()); // Lưu vào cột Địa chỉ
            pstmt.setString(9, khach.getCccd());
            pstmt.setString(10, khach.getNgheNghiep());
            
            return pstmt.executeUpdate() > 0;
        }
    }
    
    /**
     * Cập nhật thông tin khách
     */
    public boolean update(KhachThue khach) throws SQLException {
        String sql = "UPDATE khach_thue SET [Mã phòng] = ?, [Họ tên] = ?, [Ngày sinh] = ?, " +
                     "[Giới tính] = ?, [Điện thoại] = ?, [Email] = ?, [Địa chỉ] = ?, [CCCD] = ?, [Nghề nghiệp] = ? " +
                     "WHERE [Mã khách thuê] = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, khach.getMaPhong());
            pstmt.setString(2, khach.getHoTen());
            
            // XỬ LÝ DATE
            if (khach.getNgaySinh() != null) {
                pstmt.setDate(3, new java.sql.Date(khach.getNgaySinh().getTime()));
            } else {
                pstmt.setNull(3, java.sql.Types.DATE);
            }
            
            pstmt.setString(4, khach.getGioiTinh());
            pstmt.setString(5, khach.getDienThoai());
            pstmt.setString(6, khach.getEmail());
            pstmt.setString(7, khach.getDiaChi());
            pstmt.setString(8, khach.getCccd());
            pstmt.setString(9, khach.getNgheNghiep());
            pstmt.setString(10, khach.getMaKhachThue());
            
            return pstmt.executeUpdate() > 0;
        }
    }
    
    /**
     * Xóa khách thuê
     */
    public boolean delete(String maKhachThue) throws SQLException {
        String sql = "DELETE FROM khach_thue WHERE [Mã khách thuê] = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, maKhachThue);
            return pstmt.executeUpdate() > 0;
        }
    }
    

    public List<KhachThue> getTenantsByRoom(String maPhong) throws SQLException {
        List<KhachThue> list = new ArrayList<>();
        String sql = "SELECT [Mã khách thuê], [Mã phòng], [Họ tên], [Ngày sinh], [Giới tính], " +
                     "[Điện thoại], [Email], [Địa chỉ], [CCCD], [Nghề nghiệp] FROM khach_thue WHERE [Mã phòng] = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, maPhong);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    java.sql.Date sqlDate = rs.getDate("Ngày sinh");
                    java.util.Date utilDate = (sqlDate != null) ? new java.util.Date(sqlDate.getTime()) : null;

                    KhachThue khach = new KhachThue(
                        rs.getString("Mã khách thuê"),
                        rs.getString("Mã phòng"),
                        rs.getString("Họ tên"),
                        utilDate,
                        rs.getString("Giới tính"),
                        rs.getString("Điện thoại"),
                        rs.getString("Email"),
                        rs.getString("Địa chỉ"),
                        rs.getString("CCCD"),
                        rs.getString("Nghề nghiệp")
                    );
                    list.add(khach);
                }
            }
        }
        return list;
    }
}