package Models;

import java.util.Date;

public class KhachThue {
    private String maKhachThue;
    private String maPhong;
    private String hoTen;
    private Date ngaySinh; // Dùng java.util.Date
    private String gioiTinh;
    private String dienThoai;
    private String email;
    private String diaChi; // Khớp với cột [Địa chỉ]
    private String cccd;
    private String ngheNghiep;

    public KhachThue() {}

    public KhachThue(String maKhachThue, String maPhong, String hoTen, Date ngaySinh, String gioiTinh, String dienThoai, String email, String diaChi, String cccd, String ngheNghiep) {
        this.maKhachThue = maKhachThue;
        this.maPhong = maPhong;
        this.hoTen = hoTen;
        this.ngaySinh = ngaySinh;
        this.gioiTinh = gioiTinh;
        this.dienThoai = dienThoai;
        this.email = email;
        this.diaChi = diaChi;
        this.cccd = cccd;
        this.ngheNghiep = ngheNghiep;
    }

    // Getters / Setters
    public String getMaKhachThue() { return maKhachThue; }
    public void setMaKhachThue(String maKhachThue) { this.maKhachThue = maKhachThue; }
    public String getMaPhong() { return maPhong; }
    public void setMaPhong(String maPhong) { this.maPhong = maPhong; }
    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }
    public Date getNgaySinh() { return ngaySinh; }
    public void setNgaySinh(Date ngaySinh) { this.ngaySinh = ngaySinh; }
    public String getGioiTinh() { return gioiTinh; }
    public void setGioiTinh(String gioiTinh) { this.gioiTinh = gioiTinh; }
    public String getDienThoai() { return dienThoai; }
    public void setDienThoai(String dienThoai) { this.dienThoai = dienThoai; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getDiaChi() { return diaChi; }
    public void setDiaChi(String diaChi) { this.diaChi = diaChi; }
    public String getCccd() { return cccd; }
    public void setCccd(String cccd) { this.cccd = cccd; }
    public String getNgheNghiep() { return ngheNghiep; }
    public void setNgheNghiep(String ngheNghiep) { this.ngheNghiep = ngheNghiep; }
}