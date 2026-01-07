package Models;

/**
 * Model for TaiKhoan (Account)
 */
public class TaiKhoan {
    private String tenDangNhap;
    private String matKhau;
    private String vaiTro;
    private String maKhachThue;
    private String email;
    private String hoTen;
    private String cmt;
    private String sdt;
    
    // Constructor 1: Empty
    public TaiKhoan() {
    }
    
    // Constructor 2: For KHACH registration
    public TaiKhoan(String tenDangNhap, String matKhau, String vaiTro, String maKhachThue) {
        this.tenDangNhap = tenDangNhap;
        this.matKhau = matKhau;
        this.vaiTro = vaiTro;
        this.maKhachThue = maKhachThue;
    }
    
    // Constructor 3: Full details
    public TaiKhoan(String tenDangNhap, String matKhau, String vaiTro, String email, String hoTen, String cmt, String sdt) {
        this.tenDangNhap = tenDangNhap;
        this.matKhau = matKhau;
        this.vaiTro = vaiTro;
        this.email = email;
        this.hoTen = hoTen;
        this.cmt = cmt;
        this.sdt = sdt;
    }
    
    // Getters and Setters
    public String getTenDangNhap() {
        return tenDangNhap;
    }
    
    public void setTenDangNhap(String tenDangNhap) {
        this.tenDangNhap = tenDangNhap;
    }
    
    public String getMatKhau() {
        return matKhau;
    }
    
    public void setMatKhau(String matKhau) {
        this.matKhau = matKhau;
    }
    
    public String getVaiTro() {
        return vaiTro;
    }
    
    public void setVaiTro(String vaiTro) {
        this.vaiTro = vaiTro;
    }
    
    public String getMaKhachThue() {
        return maKhachThue;
    }
    
    public void setMaKhachThue(String maKhachThue) {
        this.maKhachThue = maKhachThue;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getHoTen() {
        return hoTen;
    }
    
    public void setHoTen(String hoTen) {
        this.hoTen = hoTen;
    }
    
    public String getCMT() {
        return cmt;
    }
    
    public void setCMT(String cmt) {
        this.cmt = cmt;
    }
    
    public String getSDT() {
        return sdt;
    }
    
    public void setSDT(String sdt) {
        this.sdt = sdt;
    }
    
    @Override
    public String toString() {
        return "TaiKhoan{" +
                "tenDangNhap='" + tenDangNhap + '\'' +
                ", vaiTro='" + vaiTro + '\'' +
                ", email='" + email + '\'' +
                ", hoTen='" + hoTen + '\'' +
                '}';
    }
}