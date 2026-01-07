package Models;

/**
 * Model class for PhongTro (Rental Room)
 */
public class PhongTro {
    private String maPhong;
    private int soTang;
    private String loaiPhong;
    private float dienTich;
    private float giaPhong;
    private String tienNghi;
    private String trangThai;
    private String anh;
    private String khuVuc;

    public PhongTro() {
    }

    public PhongTro(String maPhong, int soTang, String loaiPhong, float dienTich,
                   float giaPhong, String tienNghi, String trangThai, String anh, String khuVuc) {
        this.maPhong = maPhong;
        this.soTang = soTang;
        this.loaiPhong = loaiPhong;
        this.dienTich = dienTich;
        this.giaPhong = giaPhong;
        this.tienNghi = tienNghi;
        this.trangThai = trangThai;
        this.anh = anh;
        this.khuVuc = khuVuc;
    }

    public String getMaPhong() {
        return maPhong;
    }

    public void setMaPhong(String maPhong) {
        this.maPhong = maPhong;
    }

    public int getSoTang() {
        return soTang;
    }

    public void setSoTang(int soTang) {
        this.soTang = soTang;
    }

    public String getLoaiPhong() {
        return loaiPhong;
    }

    public void setLoaiPhong(String loaiPhong) {
        this.loaiPhong = loaiPhong;
    }

    public float getDienTich() {
        return dienTich;
    }

    public void setDienTich(float dienTich) {
        this.dienTich = dienTich;
    }

    public float getGiaPhong() {
        return giaPhong;
    }

    public void setGiaPhong(float giaPhong) {
        this.giaPhong = giaPhong;
    }

    public String getTienNghi() {
        return tienNghi;
    }

    public void setTienNghi(String tienNghi) {
        this.tienNghi = tienNghi;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public String getAnh() {
        return anh;
    }

    public void setAnh(String anh) {
        this.anh = anh;
    }

    public String getKhuVuc() {
        return khuVuc;
    }

    public void setKhuVuc(String khuVuc) {
        this.khuVuc = khuVuc;
    }

    @Override
    public String toString() {
        return "PhongTro{" +
                "maPhong='" + maPhong + '\'' +
                ", soTang=" + soTang +
                ", loaiPhong='" + loaiPhong + '\'' +
                ", dienTich=" + dienTich +
                ", giaPhong=" + giaPhong +
                ", tienNghi='" + tienNghi + '\'' +
                ", trangThai='" + trangThai + '\'' +
                ", anh='" + anh + '\'' +
                ", khuVuc='" + khuVuc + '\'' +
                '}';
    }
}
