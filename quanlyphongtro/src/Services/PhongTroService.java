package Services;

import Database.DatabaseConnection;
import Models.PhongTro;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PhongTroService {

    // Lấy tất cả phòng trọ
    public List<PhongTro> getAllRooms() throws SQLException {
        List<PhongTro> list = new ArrayList<>();
        String sql = "SELECT * FROM dbo.phong_tro"; // Đảm bảo tên bảng đúng là phong_tro
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                PhongTro p = new PhongTro();
                p.setMaPhong(rs.getString("Mã phòng"));
                p.setSoTang(rs.getInt("Số tầng")); // Cột trong DB có thể là "Số tầng" hoặc "Tầng"
                p.setLoaiPhong(rs.getString("Loại phòng"));
                p.setDienTich(rs.getFloat("Diện tích"));
                p.setGiaPhong(rs.getFloat("Giá phòng"));
                p.setTienNghi(rs.getString("Tiện nghi"));
                p.setTrangThai(rs.getString("Trạng thái"));
                p.setKhuVuc(rs.getString("Khu vực"));
                // p.setAnh(rs.getString("Anh")); // Nếu có cột ảnh
                list.add(p);
            }
        }
        return list;
    }

    // Thêm phòng mới
    public boolean addRoom(PhongTro p) throws SQLException {
        String sql = "INSERT INTO dbo.phong_tro ([Mã phòng], [Số tầng], [Loại phòng], [Diện tích], [Giá phòng], [Tiện nghi], [Trạng thái], [Khu vực]) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, p.getMaPhong());
            ps.setInt(2, p.getSoTang());
            ps.setString(3, p.getLoaiPhong());
            ps.setFloat(4, p.getDienTich());
            ps.setFloat(5, p.getGiaPhong());
            ps.setString(6, p.getTienNghi());
            ps.setString(7, p.getTrangThai());
            ps.setString(8, p.getKhuVuc());
            
            return ps.executeUpdate() > 0;
        }
    }

    // Cập nhật phòng
    public boolean updateRoom(PhongTro p) throws SQLException {
        String sql = "UPDATE dbo.phong_tro SET [Số tầng]=?, [Loại phòng]=?, [Diện tích]=?, [Giá phòng]=?, [Tiện nghi]=?, [Trạng thái]=?, [Khu vực]=? WHERE [Mã phòng]=?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, p.getSoTang());
            ps.setString(2, p.getLoaiPhong());
            ps.setFloat(3, p.getDienTich());
            ps.setFloat(4, p.getGiaPhong());
            ps.setString(5, p.getTienNghi());
            ps.setString(6, p.getTrangThai());
            ps.setString(7, p.getKhuVuc());
            ps.setString(8, p.getMaPhong());
            
            return ps.executeUpdate() > 0;
        }
    }

    // Xóa phòng
    public boolean deleteRoom(String maPhong) throws SQLException {
        String sql = "DELETE FROM dbo.phong_tro WHERE [Mã phòng]=?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, maPhong);
            return ps.executeUpdate() > 0;
        }
    }
    public int getTotalRoomsCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM dbo.phong_tro";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    // Đếm số phòng trống
    public int getAvailableRoomsCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM dbo.phong_tro WHERE [Trạng thái] = N'Trống'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }
}