package Services;

import Database.DatabaseConnection;
import Models.KhachThue;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KhachThueService {

    // 1. Lấy danh sách (SELECT)
    public List<KhachThue> getAllTenants() throws SQLException {
        List<KhachThue> list = new ArrayList<>();
        // SQL khớp với bảng QLphongtro2
        String sql = "SELECT [Mã khách thuê], [Mã phòng], [Họ tên], [Ngày sinh], " +
                     "[Giới tính], [Điện thoại], [Email], [Địa chỉ], [CCCD], [Nghề nghiệp] " +
                     "FROM khach_thue";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                // Xử lý Date an toàn
                java.sql.Date sqlDate = rs.getDate("Ngày sinh");
                java.util.Date utilDate = (sqlDate != null) ? new java.util.Date(sqlDate.getTime()) : null;

                KhachThue k = new KhachThue();
                k.setMaKhachThue(rs.getString("Mã khách thuê"));
                k.setMaPhong(rs.getString("Mã phòng"));
                k.setHoTen(rs.getString("Họ tên"));
                k.setNgaySinh(utilDate);
                k.setGioiTinh(rs.getString("Giới tính"));
                k.setDienThoai(rs.getString("Điện thoại"));
                k.setEmail(rs.getString("Email"));
                k.setDiaChi(rs.getString("Địa chỉ")); // Cột Địa chỉ
                k.setCccd(rs.getString("CCCD"));
                k.setNgheNghiep(rs.getString("Nghề nghiệp"));
                list.add(k);
            }
        }
        return list;
    }

    // 2. Thêm mới (INSERT)
    public boolean addTenant(KhachThue k) throws SQLException {
        String sql = "INSERT INTO khach_thue ([Mã khách thuê], [Mã phòng], [Họ tên], [Ngày sinh], " +
                     "[Giới tính], [Điện thoại], [Email], [Địa chỉ], [CCCD], [Nghề nghiệp]) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, k.getMaKhachThue());
            ps.setString(2, k.getMaPhong());
            ps.setString(3, k.getHoTen());
            
            // Chuyển java.util.Date -> java.sql.Date
            if (k.getNgaySinh() != null) {
                ps.setDate(4, new java.sql.Date(k.getNgaySinh().getTime()));
            } else {
                ps.setNull(4, java.sql.Types.DATE);
            }
            
            ps.setString(5, k.getGioiTinh());
            ps.setString(6, k.getDienThoai());
            ps.setString(7, k.getEmail());
            ps.setString(8, k.getDiaChi());
            ps.setString(9, k.getCccd());
            ps.setString(10, k.getNgheNghiep());
            
            return ps.executeUpdate() > 0;
        }
    }

    // 3. Cập nhật (UPDATE)
    public boolean updateTenant(KhachThue k) throws SQLException {
        String sql = "UPDATE khach_thue SET [Mã phòng]=?, [Họ tên]=?, [Ngày sinh]=?, " +
                     "[Giới tính]=?, [Điện thoại]=?, [Email]=?, [Địa chỉ]=?, [CCCD]=?, [Nghề nghiệp]=? " +
                     "WHERE [Mã khách thuê]=?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, k.getMaPhong());
            ps.setString(2, k.getHoTen());
            
            if (k.getNgaySinh() != null) {
                ps.setDate(3, new java.sql.Date(k.getNgaySinh().getTime()));
            } else {
                ps.setNull(3, java.sql.Types.DATE);
            }
            
            ps.setString(4, k.getGioiTinh());
            ps.setString(5, k.getDienThoai());
            ps.setString(6, k.getEmail());
            ps.setString(7, k.getDiaChi());
            ps.setString(8, k.getCccd());
            ps.setString(9, k.getNgheNghiep());
            ps.setString(10, k.getMaKhachThue());
            
            return ps.executeUpdate() > 0;
        }
    }

    // 4. Xóa (DELETE)
    public boolean deleteTenant(String maKhach) throws SQLException {
        String sql = "DELETE FROM khach_thue WHERE [Mã khách thuê]=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maKhach);
            return ps.executeUpdate() > 0;
        }
    }
    public int getTotalChutroCount() throws SQLException {
        int count = 0;
        String sql = "SELECT COUNT(*) FROM dbo.khach_thue";
        
        try (Connection conn = DatabaseConnection.getConnection();
             java.sql.Statement stmt = conn.createStatement();
             java.sql.ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                count = rs.getInt(1);
            }
        }
        return count;
    }
}