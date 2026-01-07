package DAO;

import Database.DatabaseConnection;
import Helpers.SecurityHelper; // Import class mã hóa của bạn
import Models.TaiKhoan;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for TaiKhoan (Account) management
 */
public class TaiKhoanDAO {

    /**
     * Lấy tất cả danh sách tài khoản (Dùng cho JTable)
     */
    public List<TaiKhoan> getAll() throws SQLException {
        List<TaiKhoan> list = new ArrayList<>();
        String sql = "SELECT * FROM tai_khoan";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapResultSetToTaiKhoan(rs));
            }
        }
        return list;
    }

    /**
     * Insert new account
     */
    public boolean insert(TaiKhoan tk) throws SQLException {
        String sql = "INSERT INTO tai_khoan ([Tên đăng nhập], [Mật khẩu], [vai_tro], [Email], [HoTen], [CMT], [SDT]) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, tk.getTenDangNhap());
            // Sử dụng SecurityHelper để mã hóa
            pstmt.setString(2, SecurityHelper.hashPassword(tk.getMatKhau())); 
            pstmt.setString(3, tk.getVaiTro());
            pstmt.setString(4, tk.getEmail());
            pstmt.setString(5, tk.getHoTen());
            pstmt.setString(6, tk.getCMT());
            pstmt.setString(7, tk.getSDT());
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Lỗi khi insert tài khoản: " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * Login with username and password
     */
    public TaiKhoan login(String username, String password) throws SQLException {
        String sql = "SELECT * FROM tai_khoan WHERE [Tên đăng nhập] = ? AND [Mật khẩu] = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            // Mã hóa mật khẩu nhập vào để so sánh với DB
            pstmt.setString(2, SecurityHelper.hashPassword(password)); 
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToTaiKhoan(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi khi login: " + e.getMessage());
            throw e;
        }
        return null;
    }
    
    /**
     * Get account by username
     */
    public TaiKhoan getById(String username) throws SQLException {
        String sql = "SELECT * FROM tai_khoan WHERE [Tên đăng nhập] = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToTaiKhoan(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi khi getById: " + e.getMessage());
            throw e;
        }
        return null;
    }
    
    /**
     * Update account info (KHÔNG UPDATE MẬT KHẨU TẠI ĐÂY)
     * Lý do: Để tránh việc admin sửa tên mà vô tình băm lại mật khẩu rỗng/sai.
     */
    public boolean update(TaiKhoan tk) throws SQLException {
        String sql = "UPDATE tai_khoan SET [vai_tro] = ?, [Email] = ?, [HoTen] = ?, [CMT] = ?, [SDT] = ? " +
                     "WHERE [Tên đăng nhập] = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, tk.getVaiTro());
            pstmt.setString(2, tk.getEmail());
            pstmt.setString(3, tk.getHoTen());
            pstmt.setString(4, tk.getCMT());
            pstmt.setString(5, tk.getSDT());
            pstmt.setString(6, tk.getTenDangNhap());
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Lỗi khi update tài khoản: " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * Reset mật khẩu (Dùng riêng cho nút Reset Pass)
     */
    public boolean resetPassword(String username, String newPasswordPlain) throws SQLException {
        String sql = "UPDATE tai_khoan SET [Mật khẩu] = ? WHERE [Tên đăng nhập] = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, SecurityHelper.hashPassword(newPasswordPlain));
            pstmt.setString(2, username);
            
            return pstmt.executeUpdate() > 0;
        }
    }

    /**
     * Delete account
     */
    public boolean delete(String username) throws SQLException {
        String sql = "DELETE FROM tai_khoan WHERE [Tên đăng nhập] = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Lỗi khi delete tài khoản: " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * Check if username exists
     */
    public boolean usernameExists(String username) throws SQLException {
        String sql = "SELECT COUNT(*) FROM tai_khoan WHERE [Tên đăng nhập] = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }
    
    /**
     * Check if email exists
     */
    public boolean emailExists(String email) throws SQLException {
        String sql = "SELECT COUNT(*) FROM tai_khoan WHERE [Email] = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, email);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }
    
    public int countTotalChutro() throws SQLException {
        String sql = "SELECT COUNT(*) FROM tai_khoan WHERE vai_tro = 'CHUTRO'";
        int totalChutro = 0;

        try (Connection conn = DatabaseConnection.getConnection(); 
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            if (rs.next()) {
                totalChutro = rs.getInt(1); 
            }
        }
        return totalChutro;
    }

    /**
     * Map ResultSet to TaiKhoan object
     */
    private TaiKhoan mapResultSetToTaiKhoan(ResultSet rs) throws SQLException {
        TaiKhoan tk = new TaiKhoan();
        tk.setTenDangNhap(rs.getString("Tên đăng nhập"));
        tk.setMatKhau(rs.getString("Mật khẩu"));
        tk.setVaiTro(rs.getString("vai_tro"));
        tk.setEmail(rs.getString("Email"));
        tk.setHoTen(rs.getString("HoTen"));
        tk.setCMT(rs.getString("CMT"));
        tk.setSDT(rs.getString("SDT"));
        return tk;
    }
    public List<TaiKhoan> getDanhSachChuTro() throws SQLException {
        List<TaiKhoan> list = new ArrayList<>();
        // Câu lệnh SQL chỉ lấy vai_tro = 'CHUTRO'
        String sql = "SELECT * FROM tai_khoan WHERE vai_tro = 'CHUTRO'";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapResultSetToTaiKhoan(rs));
            }
        }
        return list;
    }
    
    public boolean resetPasswordByEmail(String email, String newPasswordPlain) throws SQLException {
        // Tìm theo Email thay vì Tên đăng nhập
        String sql = "UPDATE tai_khoan SET [Mật khẩu] = ? WHERE [Email] = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            // Mã hóa mật khẩu mới trước khi lưu
            pstmt.setString(1, SecurityHelper.hashPassword(newPasswordPlain));
            pstmt.setString(2, email);
            
            return pstmt.executeUpdate() > 0;
        }
    }
}