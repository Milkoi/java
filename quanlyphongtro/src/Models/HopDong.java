package Models;

import java.time.LocalDate;

/**
 * Model class for HopDong (Contract)
 */
public class HopDong {
    private String maHopDong;
    private String maPhong;
    private String maKhachThue;
    private int soNguoi;
    private LocalDate ngayBatDau;
    private LocalDate ngayKetThuc;
    private int thoiHan;
    private float giaPhong;
    private float tienCoc;
    private String trangThai;

    public HopDong() {
    }

    public HopDong(String maHopDong, String maPhong, String maKhachThue, int soNguoi,
                  LocalDate ngayBatDau, LocalDate ngayKetThuc, int thoiHan, float giaPhong, float tienCoc, String trangThai) {
        this.maHopDong = maHopDong;
        this.maPhong = maPhong;
        this.maKhachThue = maKhachThue;
        this.soNguoi = soNguoi;
        this.ngayBatDau = ngayBatDau;
        this.ngayKetThuc = ngayKetThuc;
        this.thoiHan = thoiHan;
        this.giaPhong = giaPhong;
        this.tienCoc = tienCoc;
        this.trangThai = trangThai;
    }

    public String getMaHopDong() {
        return maHopDong;
    }

    public void setMaHopDong(String maHopDong) {
        this.maHopDong = maHopDong;
    }

    public String getMaPhong() {
        return maPhong;
    }

    public void setMaPhong(String maPhong) {
        this.maPhong = maPhong;
    }

    public String getMaKhachThue() {
        return maKhachThue;
    }

    public void setMaKhachThue(String maKhachThue) {
        this.maKhachThue = maKhachThue;
    }

    public int getSoNguoi() {
        return soNguoi;
    }

    public void setSoNguoi(int soNguoi) {
        this.soNguoi = soNguoi;
    }

    public LocalDate getNgayBatDau() {
        return ngayBatDau;
    }

    public void setNgayBatDau(LocalDate ngayBatDau) {
        this.ngayBatDau = ngayBatDau;
    }

    public LocalDate getNgayKetThuc() {
        return ngayKetThuc;
    }

    public void setNgayKetThuc(LocalDate ngayKetThuc) {
        this.ngayKetThuc = ngayKetThuc;
    }

    public int getThoiHan() {
        return thoiHan;
    }

    public void setThoiHan(int thoiHan) {
        this.thoiHan = thoiHan;
    }

    public float getGiaPhong() {
        return giaPhong;
    }

    public void setGiaPhong(float giaPhong) {
        this.giaPhong = giaPhong;
    }

    public float getTienCoc() {
        return tienCoc;
    }

    public void setTienCoc(float tienCoc) {
        this.tienCoc = tienCoc;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    @Override
    public String toString() {
        return "HopDong{" +
                "maHopDong='" + maHopDong + '\'' +
                ", maPhong='" + maPhong + '\'' +
                ", maKhachThue='" + maKhachThue + '\'' +
                ", soNguoi=" + soNguoi +
                ", ngayBatDau=" + ngayBatDau +
                ", ngayKetThuc=" + ngayKetThuc +
                ", thoiHan=" + thoiHan +
                ", giaPhong=" + giaPhong +
                ", tienCoc=" + tienCoc +
                ", trangThai='" + trangThai + '\'' +
                '}';
    }
}
