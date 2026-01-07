package Models;

/**
 * Model class for TienNuoc (Water)
 */
public class TienNuoc {
    private int id;
    private String maTienNuoc;
    private int maHoaDon;
    private String maPhong;
    private float giaTien;

    public TienNuoc() {
    }

    public TienNuoc(int id, String maTienNuoc, int maHoaDon, String maPhong, float giaTien) {
        this.id = id;
        this.maTienNuoc = maTienNuoc;
        this.maHoaDon = maHoaDon;
        this.maPhong = maPhong;
        this.giaTien = giaTien;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMaTienNuoc() {
        return maTienNuoc;
    }

    public void setMaTienNuoc(String maTienNuoc) {
        this.maTienNuoc = maTienNuoc;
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

    public float getGiaTien() {
        return giaTien;
    }

    public void setGiaTien(float giaTien) {
        this.giaTien = giaTien;
    }

    @Override
    public String toString() {
        return "TienNuoc{" +
                "id=" + id +
                ", maTienNuoc='" + maTienNuoc + '\'' +
                ", maHoaDon=" + maHoaDon +
                ", maPhong='" + maPhong + '\'' +
                ", giaTien=" + giaTien +
                '}';
    }
}
