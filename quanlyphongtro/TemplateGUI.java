/**
 * TEMPLATE: Cấu trúc cơ bản cho GUI file tích hợp 3-tier
 * Copy & điều chỉnh cho từng file
 */

package GUI;

import Services.*;
import Models.*;
import javax.swing.*;

public class TemplateGUI extends javax.swing.JFrame {
    
    // ==================== KHAI BÁO SERVICES ====================
    private AuthenticationService authService;
    private PhongTroService phongTroService;
    private KhachThueService khachThueService;
    private HoaDonService hoaDonService;
    
    // ==================== KHAI BÁO MODELS ====================
    private TaiKhoan currentAccount;
    private KhachThue currentTenant;
    
    // ==================== CONSTRUCTOR ====================
    /**
     * Constructor cho GUI chỉ có form đơn giản (không cần account)
     */
    public TemplateGUI() {
        initComponents();
        initializeServices();
    }
    
    /**
     * Constructor cho GUI cần account (Dashboard)
     */
    public TemplateGUI(TaiKhoan account) {
        initComponents();
        this.currentAccount = account;
        initializeServices();
        loadData();
    }
    
    // ==================== KHỞI TẠO SERVICES ====================
    private void initializeServices() {
        try {
            authService = new AuthenticationService();
            phongTroService = new PhongTroService();
            khachThueService = new KhachThueService();
            hoaDonService = new HoaDonService();
        } catch (Exception e) {
            showError("Lỗi khởi tạo: " + e.getMessage());
        }
    }
    
    // ==================== TẢI DỮ LIỆU ====================
    private void loadData() {
        loadAvailableRooms();
        loadPendingInvoices();
        loadUserInfo();
    }
    
    private void loadAvailableRooms() {
        try {
            java.util.List<PhongTro> rooms = phongTroService.getAvailableRooms();
            
            // Clear bảng
            javax.swing.table.DefaultTableModel model = 
                (javax.swing.table.DefaultTableModel) jTable_rooms.getModel();
            model.setRowCount(0);
            
            // Add rows
            for (PhongTro room : rooms) {
                model.addRow(new Object[]{
                    room.getMaPhong(),
                    room.getLoaiPhong(),
                    room.getDienTich(),
                    room.getGiaPhong(),
                    room.getTienNghi()
                });
            }
            
        } catch (Exception e) {
            showError("Lỗi tải danh sách phòng: " + e.getMessage());
        }
    }
    
    private void loadPendingInvoices() {
        try {
            if (currentAccount == null) return;
            
            java.util.List<HoaDon> invoices = hoaDonService
                .getInvoicesByRoom(currentAccount.getMaKhachThue());
            
            javax.swing.table.DefaultTableModel model = 
                (javax.swing.table.DefaultTableModel) jTable_invoices.getModel();
            model.setRowCount(0);
            
            for (HoaDon invoice : invoices) {
                if (!"Đã thanh toán".equals(invoice.getTrangThai())) {
                    model.addRow(new Object[]{
                        invoice.getMaHoaDon(),
                        invoice.getThang(),
                        invoice.getGiaPhong(),
                        invoice.getTienDien(),
                        invoice.getTienNuoc(),
                        invoice.getTongTien(),
                        invoice.getTrangThai()
                    });
                }
            }
            
        } catch (Exception e) {
            showError("Lỗi tải hóa đơn: " + e.getMessage());
        }
    }
    
    private void loadUserInfo() {
        try {
            if (currentAccount == null) return;
            
            currentTenant = khachThueService.getTenantById(
                currentAccount.getMaKhachThue());
            
            if (currentTenant != null) {
                jLabel_name.setText(currentTenant.getHoTen());
                jTextField_email.setText(currentTenant.getEmail());
                jTextField_phone.setText(currentTenant.getDienThoai());
            }
            
        } catch (Exception e) {
            showError("Lỗi tải thông tin: " + e.getMessage());
        }
    }
    
    // ==================== ACTION LISTENERS ====================
    
    /**
     * Ví dụ: Nút Đăng nhập
     */
    private void btnLoginActionPerformed(java.awt.event.ActionEvent evt) {
        // 1. Lấy dữ liệu
        String username = jTextField_username.getText().trim();
        String password = new String(jPasswordField_password.getPassword());
        
        // 2. Validate
        if (username.isEmpty() || password.isEmpty()) {
            showError("Vui lòng nhập đầy đủ thông tin");
            return;
        }
        
        // 3. Gọi Service
        try {
            TaiKhoan account = authService.login(username, password);
            
            // 4. Kiểm tra kết quả
            if (account != null) {
                if (authService.isAdmin()) {
                    // Mở Admin Dashboard
                    new AdminDashboard(account).setVisible(true);
                } else if (authService.isCustomer()) {
                    // Mở Customer Dashboard
                    new CustomerDashboard(account).setVisible(true);
                } else {
                    showError("Tài khoản không hợp lệ");
                    return;
                }
                // 5. Đóng form hiện tại
                this.dispose();
                
            } else {
                showError("Sai tên đăng nhập hoặc mật khẩu");
            }
            
        } catch (Exception e) {
            showError("Lỗi: " + e.getMessage());
        }
    }
    
    /**
     * Ví dụ: Nút Thêm Phòng
     */
    private void btnAddRoomActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            // 1. Lấy dữ liệu từ form
            PhongTro newRoom = new PhongTro();
            newRoom.setMaPhong(jTextField_roomId.getText().trim());
            newRoom.setLoaiPhong(jComboBox_type.getSelectedItem().toString());
            newRoom.setDienTich(Integer.parseInt(jTextField_area.getText()));
            newRoom.setGiaPhong(Double.parseDouble(jTextField_price.getText()));
            newRoom.setTrangThai("Trống");
            
            // 2. Gọi Service
            phongTroService.addRoom(newRoom);
            
            // 3. Thông báo thành công
            showSuccess("Thêm phòng thành công");
            
            // 4. Reload dữ liệu
            loadAvailableRooms();
            
            // 5. Clear form
            clearRoomForm();
            
        } catch (NumberFormatException e) {
            showError("Vui lòng nhập số hợp lệ");
        } catch (Exception e) {
            showError("Lỗi: " + e.getMessage());
        }
    }
    
    /**
     * Ví dụ: Nút Xóa Phòng
     */
    private void btnDeleteRoomActionPerformed(java.awt.event.ActionEvent evt) {
        // 1. Kiểm tra chọn row
        int selectedRow = jTable_rooms.getSelectedRow();
        if (selectedRow == -1) {
            showError("Vui lòng chọn một phòng");
            return;
        }
        
        // 2. Xác nhận xóa
        int result = JOptionPane.showConfirmDialog(this, 
            "Bạn chắc chắn muốn xóa phòng này?", 
            "Xác nhận", 
            JOptionPane.YES_NO_OPTION);
        
        if (result != JOptionPane.YES_OPTION) {
            return;
        }
        
        try {
            // 3. Lấy ID từ bảng
            String maPhong = (String) jTable_rooms.getValueAt(selectedRow, 0);
            
            // 4. Gọi Service
            phongTroService.deleteRoom(maPhong);
            
            // 5. Thông báo & reload
            showSuccess("Xóa phòng thành công");
            loadAvailableRooms();
            
        } catch (Exception e) {
            showError("Lỗi: " + e.getMessage());
        }
    }
    
    /**
     * Ví dụ: Nút Cập nhật Thông tin
     */
    private void btnUpdateActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            // 1. Lấy dữ liệu
            String hoTen = jTextField_name.getText().trim();
            String email = jTextField_email.getText().trim();
            String dienThoai = jTextField_phone.getText().trim();
            
            // 2. Validate
            if (hoTen.isEmpty() || email.isEmpty()) {
                showError("Vui lòng nhập đầy đủ thông tin");
                return;
            }
            
            // 3. Cập nhật object
            currentTenant.setHoTen(hoTen);
            currentTenant.setEmail(email);
            currentTenant.setDienThoai(dienThoai);
            
            // 4. Gọi Service
            khachThueService.updateTenant(currentTenant);
            
            // 5. Thông báo
            showSuccess("Cập nhật thông tin thành công");
            
        } catch (Exception e) {
            showError("Lỗi: " + e.getMessage());
        }
    }
    
    /**
     * Ví dụ: Nút Đăng xuất
     */
    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {
        int result = JOptionPane.showConfirmDialog(this, 
            "Bạn chắc chắn muốn đăng xuất?", 
            "Xác nhận", 
            JOptionPane.YES_NO_OPTION);
        
        if (result == JOptionPane.YES_OPTION) {
            // 1. Mở Overview
            new Overview().setVisible(true);
            
            // 2. Đóng form hiện tại
            this.dispose();
        }
    }
    
    /**
     * Ví dụ: Double-click vào cell trong bảng
     */
    private void jTable_roomsMouseClicked(java.awt.event.MouseEvent evt) {
        if (evt.getClickCount() == 2) {
            int selectedRow = jTable_rooms.getSelectedRow();
            String maPhong = (String) jTable_rooms.getValueAt(selectedRow, 0);
            
            // Mở dialog chi tiết phòng
            try {
                PhongTro room = phongTroService.getRoomById(maPhong);
                // Hiển thị thông tin
            } catch (Exception e) {
                showError("Lỗi: " + e.getMessage());
            }
        }
    }
    
    // ==================== HELPER METHODS ====================
    
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Lỗi", 
            JOptionPane.ERROR_MESSAGE);
    }
    
    private void showSuccess(String message) {
        JOptionPane.showMessageDialog(this, message, "Thành công", 
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void clearRoomForm() {
        jTextField_roomId.setText("");
        jTextField_area.setText("");
        jTextField_price.setText("");
        jComboBox_type.setSelectedIndex(0);
    }
    
    private void clearLoginForm() {
        jTextField_username.setText("");
        jPasswordField_password.setText("");
    }
    
    // ==================== GENERATED CODE ====================
    // Phần này được tạo bởi Netbeans Form Editor
    // @SuppressWarnings("unchecked")
    // private void initComponents() { ... }
    
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new TemplateGUI().setVisible(true));
    }
}
