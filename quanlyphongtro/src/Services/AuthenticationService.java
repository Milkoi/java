package Services;

import DAO.TaiKhoanDAO;
import Models.TaiKhoan;
import java.sql.SQLException;

/**
 * Authentication Service - Xử lý đăng nhập, đăng ký
 */
public class AuthenticationService {
    
    private TaiKhoanDAO taiKhoanDAO;
    
    public AuthenticationService() {
        this.taiKhoanDAO = new TaiKhoanDAO();
    }
    
    /**
     * Đăng nhập
     */
    public TaiKhoan login(String username, String password) throws SQLException {
        // Validation
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Tên đăng nhập không được để trống!");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Mật khẩu không được để trống!");
        }
        
        // DAO sẽ tự động hash password và so sánh
        TaiKhoan user = taiKhoanDAO.login(username, password);
        
        if (user == null) {
            throw new IllegalArgumentException("Tên đăng nhập hoặc mật khẩu không đúng!");
        }
        
        return user;
    }
    
    /**
     * Đăng ký tài khoản chủ trọ
     */
    public boolean registerChutro(String username, String password, String email, String vaiTro) throws SQLException {
        // Validation
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Tên đăng nhập không được để trống!");
        }
        
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Mật khẩu không được để trống!");
        }
        
        if (password.length() < 6) {
            throw new IllegalArgumentException("Mật khẩu phải có ít nhất 6 ký tự!");
        }
        
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email không được để trống!");
        }
        
        // Kiểm tra username đã tồn tại
        if (taiKhoanDAO.usernameExists(username)) {
            throw new IllegalArgumentException("Tên đăng nhập đã tồn tại!");
        }
        
        // Kiểm tra email đã tồn tại
        if (taiKhoanDAO.emailExists(email)) {
            throw new IllegalArgumentException("Email đã được sử dụng!");
        }
        
        // Tạo object TaiKhoan
        TaiKhoan newAccount = new TaiKhoan();
        newAccount.setTenDangNhap(username);
        newAccount.setMatKhau(password); // Password gốc - DAO sẽ tự động hash
        newAccount.setVaiTro(vaiTro);
        newAccount.setEmail(email);
        newAccount.setHoTen(""); // Có thể để trống, cập nhật sau
        newAccount.setCMT("");
        newAccount.setSDT("");
        
        // DAO sẽ tự động hash password trước khi lưu
        return taiKhoanDAO.insert(newAccount);
    }
    
    /**
     * Đăng ký tài khoản đầy đủ thông tin
     */
    public boolean register(TaiKhoan taiKhoan) throws SQLException {
        // Validation
        if (taiKhoan.getTenDangNhap() == null || taiKhoan.getTenDangNhap().trim().isEmpty()) {
            throw new IllegalArgumentException("Tên đăng nhập không được để trống!");
        }
        
        if (taiKhoan.getMatKhau() == null || taiKhoan.getMatKhau().trim().isEmpty()) {
            throw new IllegalArgumentException("Mật khẩu không được để trống!");
        }
        
        if (taiKhoan.getMatKhau().length() < 6) {
            throw new IllegalArgumentException("Mật khẩu phải có ít nhất 6 ký tự!");
        }
        
        // Kiểm tra username đã tồn tại
        if (taiKhoanDAO.usernameExists(taiKhoan.getTenDangNhap())) {
            throw new IllegalArgumentException("Tên đăng nhập đã tồn tại!");
        }
        
        // Kiểm tra email đã tồn tại (nếu có)
        if (taiKhoan.getEmail() != null && !taiKhoan.getEmail().isEmpty()) {
            if (taiKhoanDAO.emailExists(taiKhoan.getEmail())) {
                throw new IllegalArgumentException("Email đã được sử dụng!");
            }
        }
        
        // DAO sẽ tự động hash password trước khi lưu
        return taiKhoanDAO.insert(taiKhoan);
    }
    
    /**
     * Kiểm tra user có phải admin không
     */
    public boolean isAdmin(TaiKhoan taiKhoan) {
        return taiKhoan != null && "ADMIN".equalsIgnoreCase(taiKhoan.getVaiTro());
    }
    
    /**
     * Kiểm tra user có phải chủ trọ không
     */
    public boolean isChuTro(TaiKhoan taiKhoan) {
        return taiKhoan != null && "CHUTRO".equalsIgnoreCase(taiKhoan.getVaiTro());
    }
    
    /**
     * Đổi mật khẩu
     */
    public boolean changePassword(String username, String oldPassword, String newPassword) throws SQLException {
        // Validation
        if (newPassword == null || newPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("Mật khẩu mới không được để trống!");
        }
        
        if (newPassword.length() < 6) {
            throw new IllegalArgumentException("Mật khẩu mới phải có ít nhất 6 ký tự!");
        }
        
        // Kiểm tra mật khẩu cũ có đúng không
        TaiKhoan user = taiKhoanDAO.login(username, oldPassword);
        if (user == null) {
            throw new IllegalArgumentException("Mật khẩu cũ không đúng!");
        }
        
        // Cập nhật mật khẩu mới
        user.setMatKhau(newPassword); // Password gốc - DAO sẽ tự động hash
        return taiKhoanDAO.update(user);
    }
}