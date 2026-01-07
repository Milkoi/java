package Models;

import java.time.LocalDate;

/**
 * Model class for HoaDon (Invoice)
 */
public class HoaDon {
    private int id;
    private String maHoaDon;
    private String maPhong;
    private int soNguoi;
    private LocalDate ngayBatDau;
    private LocalDate ngayKetThuc;
    private int soNgayHan;
    private LocalDate hanThanhToan;
    private LocalDate ngayThanhToan;
    private float giaPhong;
    private float tienDien;
    private float tienNuoc;
    private float tienDichVu;
    private float tongTien;
    private String trangThai;
    private String thang;

    public HoaDon() {
    }

    public HoaDon(int id, String maHoaDon, String maPhong, int soNguoi, LocalDate ngayBatDau,
                 LocalDate ngayKetThuc, int soNgayHan, LocalDate hanThanhToan, LocalDate ngayThanhToan,
                 float giaPhong, float tienDien, float tienNuoc, float tienDichVu, float tongTien, String trangThai, String thang) {
        this.id = id;
        this.maHoaDon = maHoaDon;
        this.maPhong = maPhong;
        this.soNguoi = soNguoi;
        this.ngayBatDau = ngayBatDau;
        this.ngayKetThuc = ngayKetThuc;
        this.soNgayHan = soNgayHan;
        this.hanThanhToan = hanThanhToan;
        this.ngayThanhToan = ngayThanhToan;
        this.giaPhong = giaPhong;
        this.tienDien = tienDien;
        this.tienNuoc = tienNuoc;
        this.tienDichVu = tienDichVu;
        this.tongTien = tongTien;
        this.trangThai = trangThai;
        this.thang = thang;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMaHoaDon() {
        return maHoaDon;
    }

    public void setMaHoaDon(String maHoaDon) {
        this.maHoaDon = maHoaDon;
    }

    public String getMaPhong() {
        return maPhong;
    }

    public void setMaPhong(String maPhong) {
        this.maPhong = maPhong;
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

    public int getSoNgayHan() {
        return soNgayHan;
    }

    public void setSoNgayHan(int soNgayHan) {
        this.soNgayHan = soNgayHan;
    }

    public LocalDate getHanThanhToan() {
        return hanThanhToan;
    }

    public void setHanThanhToan(LocalDate hanThanhToan) {
        this.hanThanhToan = hanThanhToan;
    }

    public LocalDate getNgayThanhToan() {
        return ngayThanhToan;
    }

    public void setNgayThanhToan(LocalDate ngayThanhToan) {
        this.ngayThanhToan = ngayThanhToan;
    }

    public float getGiaPhong() {
        return giaPhong;
    }

    public void setGiaPhong(float giaPhong) {
        this.giaPhong = giaPhong;
    }

    public float getTienDien() {
        return tienDien;
    }

    public void setTienDien(float tienDien) {
        this.tienDien = tienDien;
    }

    public float getTienNuoc() {
        return tienNuoc;
    }

    public void setTienNuoc(float tienNuoc) {
        this.tienNuoc = tienNuoc;
    }

    public float getTienDichVu() {
        return tienDichVu;
    }

    public void setTienDichVu(float tienDichVu) {
        this.tienDichVu = tienDichVu;
    }

    public float getTongTien() {
        return tongTien;
    }

    public void setTongTien(float tongTien) {
        this.tongTien = tongTien;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public String getThang() {
        return thang;
    }

    public void setThang(String thang) {
        this.thang = thang;
    }

    @Override
    public String toString() {
        return "HoaDon{" +
                "id=" + id +
                ", maHoaDon='" + maHoaDon + '\'' +
                ", maPhong='" + maPhong + '\'' +
                ", soNguoi=" + soNguoi +
                ", ngayBatDau=" + ngayBatDau +
                ", ngayKetThuc=" + ngayKetThuc +
                ", soNgayHan=" + soNgayHan +
                ", hanThanhToan=" + hanThanhToan +
                ", ngayThanhToan=" + ngayThanhToan +
                ", giaPhong=" + giaPhong +
                ", tienDien=" + tienDien +
                ", tienNuoc=" + tienNuoc +
                ", tienDichVu=" + tienDichVu +
                ", tongTien=" + tongTien +
                ", trangThai='" + trangThai + '\'' +
                ", thang='" + thang + '\'' +
                '}';
    }
}
