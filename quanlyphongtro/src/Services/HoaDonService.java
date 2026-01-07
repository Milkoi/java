package Services;

import DAO.HoaDonDAO;
import Models.HoaDon;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Service layer for invoice management
 */
public class HoaDonService {
    private HoaDonDAO hoaDonDAO;
    
    public HoaDonService() {
        this.hoaDonDAO = new HoaDonDAO();
    }
    
    /**
     * Get all invoices
     */
    public List<HoaDon> getAllInvoices() throws SQLException {
        return hoaDonDAO.getAll();
    }
    
    /**
     * Get invoice by ID
     */
    public HoaDon getInvoiceById(int id) throws SQLException {
        return hoaDonDAO.getById(id);
    }
    
    /**
     * Create new invoice
     */
    public boolean createInvoice(HoaDon hoaDon) throws SQLException {
        if (hoaDon == null) {
            throw new IllegalArgumentException("Invoice cannot be null");
        }
        if (hoaDon.getMaPhong() == null || hoaDon.getMaPhong().isEmpty()) {
            throw new IllegalArgumentException("Room code cannot be null or empty");
        }
        if (hoaDon.getNgayBatDau() == null) {
            throw new IllegalArgumentException("Start date cannot be null");
        }
        
        return hoaDonDAO.insert(hoaDon);
    }
    
    /**
     * Update invoice
     */
    public boolean updateInvoice(HoaDon hoaDon) throws SQLException {
        if (hoaDon == null || hoaDon.getId() <= 0) {
            throw new IllegalArgumentException("Invalid invoice ID");
        }
        return hoaDonDAO.update(hoaDon);
    }
    
    /**
     * Delete invoice
     */
    public boolean deleteInvoice(int id) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid invoice ID");
        }
        return hoaDonDAO.delete(id);
    }
    
    /**
     * Get invoices by room
     */
    public List<HoaDon> getInvoicesByRoom(String maPhong) throws SQLException {
        if (maPhong == null || maPhong.isEmpty()) {
            throw new IllegalArgumentException("Room code cannot be null or empty");
        }
        return hoaDonDAO.getInvoicesByRoom(maPhong);
    }
    
    /**
     * Mark invoice as paid
     */
    public boolean markAsPaid(int id) throws SQLException {
        HoaDon hd = hoaDonDAO.getById(id);
        if (hd == null) {
            throw new IllegalArgumentException("Invoice not found");
        }
        
        hd.setNgayThanhToan(LocalDate.now());
        hd.setTrangThai("Đã thanh toán");
        return hoaDonDAO.update(hd);
    }
    
    /**
     * Calculate total for invoice
     */
    public float calculateTotal(HoaDon hd) {
        if (hd == null) {
            return 0;
        }
        return hd.getGiaPhong() + hd.getTienDien() + hd.getTienNuoc() + hd.getTienDichVu();
    }
    
    /**
     * Get pending invoices count
     */
    public int getPendingInvoicesCount() throws SQLException {
        int count = 0;
        for (HoaDon hd : hoaDonDAO.getAll()) {
            if ("Chưa thanh toán".equals(hd.getTrangThai())) {
                count++;
            }
        }
        return count;
    }
    
    public double getTotalRevenueCurrentYear() throws Exception {
        try {
            return hoaDonDAO.calculateTotalRevenueCurrentYear();
        } catch (SQLException e) {
            throw new Exception("Lỗi Service khi tính Doanh thu: " + e.getMessage());
        }
    }
}
