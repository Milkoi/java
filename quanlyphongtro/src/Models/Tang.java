package Models;

/**
 * Model class for Tang (Floor/Level)
 */
public class Tang {
    private int soTang;
    private int soPhong;
    private String ghiChu;

    public Tang() {
    }

    public Tang(int soTang, int soPhong, String ghiChu) {
        this.soTang = soTang;
        this.soPhong = soPhong;
        this.ghiChu = ghiChu;
    }

    public int getSoTang() {
        return soTang;
    }

    public void setSoTang(int soTang) {
        this.soTang = soTang;
    }

    public int getSoPhong() {
        return soPhong;
    }

    public void setSoPhong(int soPhong) {
        this.soPhong = soPhong;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    @Override
    public String toString() {
        return "Tang{" +
                "soTang=" + soTang +
                ", soPhong=" + soPhong +
                ", ghiChu='" + ghiChu + '\'' +
                '}';
    }
}
