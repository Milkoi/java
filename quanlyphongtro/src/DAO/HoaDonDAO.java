package DAO;

import Database.DatabaseConnection;
import Models.HoaDon;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for HoaDon (Invoice) entity
 */
public class HoaDonDAO {
    
    /**
     * Get all invoices
     */
    public List<HoaDon> getAll() throws SQLException {
        List<HoaDon> list = new ArrayList<>();
        String sql = "SELECT [ID], [Mã phòng], [Số người], [Ngày bắt đầu], [Ngày kết thúc], " +
                     "[Số ngày hạn], [Hạn thanh toán], [Ngày thanh toán], [Giá phòng], [Tiền điện], " +
                     "[Tiền nước], [Tiền dịch vụ], [Tổng tiền], [Trạng thái], [Tháng] FROM hoa_don";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                HoaDon hd = new HoaDon(
                    rs.getInt("ID"),
                    "EX" + String.format("%03d", rs.getInt("ID")),
                    rs.getString("Mã phòng"),
                    rs.getInt("Số người"),
                    rs.getDate("Ngày bắt đầu") != null ? rs.getDate("Ngày bắt đầu").toLocalDate() : null,
                    rs.getDate("Ngày kết thúc") != null ? rs.getDate("Ngày kết thúc").toLocalDate() : null,
                    rs.getInt("Số ngày hạn"),
                    rs.getDate("Hạn thanh toán") != null ? rs.getDate("Hạn thanh toán").toLocalDate() : null,
                    rs.getDate("Ngày thanh toán") != null ? rs.getDate("Ngày thanh toán").toLocalDate() : null,
                    rs.getFloat("Giá phòng"),
                    rs.getFloat("Tiền điện"),
                    rs.getFloat("Tiền nước"),
                    rs.getFloat("Tiền dịch vụ"),
                    rs.getFloat("Tổng tiền"),
                    rs.getString("Trạng thái"),
                    rs.getString("Tháng")
                );
                list.add(hd);
            }
        }
        return list;
    }
    
    /**
     * Get invoice by ID
     */
    public HoaDon getById(int id) throws SQLException {
        String sql = "SELECT [ID], [Mã phòng], [Số người], [Ngày bắt đầu], [Ngày kết thúc], " +
                     "[Số ngày hạn], [Hạn thanh toán], [Ngày thanh toán], [Giá phòng], [Tiền điện], " +
                     "[Tiền nước], [Tiền dịch vụ], [Tổng tiền], [Trạng thái], [Tháng] FROM hoa_don WHERE [ID] = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new HoaDon(
                        rs.getInt("ID"),
                        "EX" + String.format("%03d", rs.getInt("ID")),
                        rs.getString("Mã phòng"),
                        rs.getInt("Số người"),
                        rs.getDate("Ngày bắt đầu").toLocalDate(),
                        rs.getDate("Ngày kết thúc").toLocalDate(),
                        rs.getInt("Số ngày hạn"),
                        rs.getDate("Hạn thanh toán").toLocalDate(),
                        rs.getDate("Ngày thanh toán") != null ? rs.getDate("Ngày thanh toán").toLocalDate() : null,
                        rs.getFloat("Giá phòng"),
                        rs.getFloat("Tiền điện"),
                        rs.getFloat("Tiền nước"),
                        rs.getFloat("Tiền dịch vụ"),
                        rs.getFloat("Tổng tiền"),
                        rs.getString("Trạng thái"),
                        rs.getString("Tháng")
                    );
                }
            }
        }
        return null;
    }
    
    /**
     * Insert new invoice
     */
    public boolean insert(HoaDon hd) throws SQLException {
        String sql = "INSERT INTO hoa_don ([Mã phòng], [Số người], [Ngày bắt đầu], [Ngày kết thúc], " +
                     "[Số ngày hạn], [Ngày thanh toán], [Giá phòng], [Tiền điện], [Tiền nước], " +
                     "[Tiền dịch vụ], [Trạng thái], [Tháng]) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, hd.getMaPhong());
            pstmt.setInt(2, hd.getSoNguoi());
            pstmt.setDate(3, Date.valueOf(hd.getNgayBatDau()));
            pstmt.setDate(4, Date.valueOf(hd.getNgayKetThuc()));
            pstmt.setInt(5, hd.getSoNgayHan());
            pstmt.setDate(6, hd.getNgayThanhToan() != null ? Date.valueOf(hd.getNgayThanhToan()) : null);
            pstmt.setFloat(7, hd.getGiaPhong());
            pstmt.setFloat(8, hd.getTienDien());
            pstmt.setFloat(9, hd.getTienNuoc());
            pstmt.setFloat(10, hd.getTienDichVu());
            pstmt.setString(11, hd.getTrangThai());
            pstmt.setString(12, hd.getThang());
            
            return pstmt.executeUpdate() > 0;
        }
    }
    
    /**
     * Update invoice
     */
    public boolean update(HoaDon hd) throws SQLException {
        String sql = "UPDATE hoa_don SET [Mã phòng] = ?, [Số người] = ?, [Ngày bắt đầu] = ?, " +
                     "[Ngày kết thúc] = ?, [Số ngày hạn] = ?, [Ngày thanh toán] = ?, [Giá phòng] = ?, " +
                     "[Tiền điện] = ?, [Tiền nước] = ?, [Tiền dịch vụ] = ?, [Trạng thái] = ?, [Tháng] = ? " +
                     "WHERE [ID] = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, hd.getMaPhong());
            pstmt.setInt(2, hd.getSoNguoi());
            pstmt.setDate(3, Date.valueOf(hd.getNgayBatDau()));
            pstmt.setDate(4, Date.valueOf(hd.getNgayKetThuc()));
            pstmt.setInt(5, hd.getSoNgayHan());
            pstmt.setDate(6, hd.getNgayThanhToan() != null ? Date.valueOf(hd.getNgayThanhToan()) : null);
            pstmt.setFloat(7, hd.getGiaPhong());
            pstmt.setFloat(8, hd.getTienDien());
            pstmt.setFloat(9, hd.getTienNuoc());
            pstmt.setFloat(10, hd.getTienDichVu());
            pstmt.setString(11, hd.getTrangThai());
            pstmt.setString(12, hd.getThang());
            pstmt.setInt(13, hd.getId());
            
            return pstmt.executeUpdate() > 0;
        }
    }
    
    /**
     * Delete invoice
     */
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM hoa_don WHERE [ID] = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        }
    }
    public double calculateTotalRevenueCurrentYear() throws SQLException {
        // Sử dụng hàm YEAR() và GETDATE() của SQL Server
        String sql = "SELECT ISNULL(SUM([Tổng tiền]), 0) FROM hoa_don "
                   + "WHERE [Trạng thái] = N'Đã thanh toán' AND YEAR([Ngày thanh toán]) = YEAR(GETDATE())";
        double totalRevenue = 0.0;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            if (rs.next()) {
                totalRevenue = rs.getDouble(1); 
            }
        }
        return totalRevenue;
    }
    /**
     * Get invoices by room
     */
    public List<HoaDon> getInvoicesByRoom(String maPhong) throws SQLException {
        List<HoaDon> list = new ArrayList<>();
        String sql = "SELECT [ID], [Mã phòng], [Số người], [Ngày bắt đầu], [Ngày kết thúc], " +
                     "[Số ngày hạn], [Hạn thanh toán], [Ngày thanh toán], [Giá phòng], [Tiền điện], " +
                     "[Tiền nước], [Tiền dịch vụ], [Tổng tiền], [Trạng thái], [Tháng] FROM hoa_don WHERE [Mã phòng] = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, maPhong);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    HoaDon hd = new HoaDon(
                        rs.getInt("ID"),
                        "EX" + String.format("%03d", rs.getInt("ID")),
                        rs.getString("Mã phòng"),
                        rs.getInt("Số người"),
                        rs.getDate("Ngày bắt đầu") != null ? rs.getDate("Ngày bắt đầu").toLocalDate() : null,
                        rs.getDate("Ngày kết thúc") != null ? rs.getDate("Ngày kết thúc").toLocalDate() : null,
                        rs.getInt("Số ngày hạn"),
                        rs.getDate("Hạn thanh toán") != null ? rs.getDate("Hạn thanh toán").toLocalDate() : null,
                        rs.getDate("Ngày thanh toán") != null ? rs.getDate("Ngày thanh toán").toLocalDate() : null,
                        rs.getFloat("Giá phòng"),
                        rs.getFloat("Tiền điện"),
                        rs.getFloat("Tiền nước"),
                        rs.getFloat("Tiền dịch vụ"),
                        rs.getFloat("Tổng tiền"),
                        rs.getString("Trạng thái"),
                        rs.getString("Tháng")
                    );
                    list.add(hd);
                }
            }
        }
        return list;
    }
}
