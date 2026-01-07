package Models;

/**
 * Model class for TienDichVu (Services)
 */
public class TienDichVu {
    private int id;
    private String maDichVu;
    private int maHoaDon;
    private String maPhong;
    private String tenDichVu;
    private float giaTien;

    public TienDichVu() {
    }

    public TienDichVu(int id, String maDichVu, int maHoaDon, String maPhong, String tenDichVu, float giaTien) {
        this.id = id;
        this.maDichVu = maDichVu;
        this.maHoaDon = maHoaDon;
        this.maPhong = maPhong;
        this.tenDichVu = tenDichVu;
        this.giaTien = giaTien;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMaDichVu() {
        return maDichVu;
    }

    public void setMaDichVu(String maDichVu) {
        this.maDichVu = maDichVu;
    }

    public int getMaHoaDon() {
        return maHoaDon;
    }

    public void setMaHoaDon(int maHoaDon) {
        this.maHoaDon = maHoaDon;
    }

    public String getMaPhong() {
        return maPhong;
    }

    public void setMaPhong(String maPhong) {
        this.maPhong = maPhong;
    }

    public String getTenDichVu() {
        return tenDichVu;
    }

    public void setTenDichVu(String tenDichVu) {
        this.tenDichVu = tenDichVu;
    }

    public float getGiaTien() {
        return giaTien;
    }

    public void setGiaTien(float giaTien) {
        this.giaTien = giaTien;
    }

    @Override
    public String toString() {
        return "TienDichVu{" +
                "id=" + id +
                ", maDichVu='" + maDichVu + '\'' +
                ", maHoaDon=" + maHoaDon +
                ", maPhong='" + maPhong + '\'' +
                ", tenDichVu='" + tenDichVu + '\'' +
                ", giaTien=" + giaTien +
                '}';
    }
}
