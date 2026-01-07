package Models;

/**
 * Model class for TienDien (Electricity)
 */
public class TienDien {
    private int id;
    private String maTienDien;
    private int maHoaDon;
    private String maPhong;
    private int chiSoDau;
    private int chiSoCuoi;
    private int soDien;
    private float giaDien;
    private float thanhTien;

    public TienDien() {
    }

    public TienDien(int id, String maTienDien, int maHoaDon, String maPhong, int chiSoDau,
                   int chiSoCuoi, int soDien, float giaDien, float thanhTien) {
        this.id = id;
        this.maTienDien = maTienDien;
        this.maHoaDon = maHoaDon;
        this.maPhong = maPhong;
        this.chiSoDau = chiSoDau;
        this.chiSoCuoi = chiSoCuoi;
        this.soDien = soDien;
        this.giaDien = giaDien;
        this.thanhTien = thanhTien;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMaTienDien() {
        return maTienDien;
    }

    public void setMaTienDien(String maTienDien) {
        this.maTienDien = maTienDien;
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

    public int getChiSoDau() {
        return chiSoDau;
    }

    public void setChiSoDau(int chiSoDau) {
        this.chiSoDau = chiSoDau;
    }

    public int getChiSoCuoi() {
        return chiSoCuoi;
    }

    public void setChiSoCuoi(int chiSoCuoi) {
        this.chiSoCuoi = chiSoCuoi;
    }

    public int getSoDien() {
        return soDien;
    }

    public void setSoDien(int soDien) {
        this.soDien = soDien;
    }

    public float getGiaDien() {
        return giaDien;
    }

    public void setGiaDien(float giaDien) {
        this.giaDien = giaDien;
    }

    public float getThanhTien() {
        return thanhTien;
    }

    public void setThanhTien(float thanhTien) {
        this.thanhTien = thanhTien;
    }

    @Override
    public String toString() {
        return "TienDien{" +
                "id=" + id +
                ", maTienDien='" + maTienDien + '\'' +
                ", maHoaDon=" + maHoaDon +
                ", maPhong='" + maPhong + '\'' +
                ", chiSoDau=" + chiSoDau +
                ", chiSoCuoi=" + chiSoCuoi +
                ", soDien=" + soDien +
                ", giaDien=" + giaDien +
                ", thanhTien=" + thanhTien +
                '}';
    }
}
