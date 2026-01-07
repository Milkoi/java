/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package GUI;

import DAO.TaiKhoanDAO;
import Models.TaiKhoan;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import javax.swing.JFrame;

/**
 *
 * @author ADMIN
 */
public class QuanlytaikhoanPanel extends javax.swing.JPanel {
    
    private TaiKhoanDAO taiKhoanDAO;

    /**
     * Creates new form QuanlytaikhoanPanel
     */
    public QuanlytaikhoanPanel() {
        initComponents();
        this.taiKhoanDAO = new TaiKhoanDAO(); 
        setupTable();
        loadAccountData();
    }
    private void setupTable() {
        DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
        // Đặt lại tên cột cho khớp với dữ liệu hiển thị
        model.setColumnIdentifiers(new Object[] {
            "STT", "Tên đăng nhập", "Mật khẩu", "Vai trò", "Họ tên", "SĐT", "Email"
        });
    }
    

    private void loadAccountData() {
        // Lấy giá trị từ ComboBox
        String selectedGuiRole = jComboBox1.getSelectedItem().toString(); 
        
        // Lấy từ khóa tìm kiếm từ TextField
        String searchKeyword = jTextField_search.getText().trim().toLowerCase();
        
        System.out.println("Đang lọc theo: " + selectedGuiRole);
        System.out.println("Tìm kiếm: " + searchKeyword);

        // Chuyển đổi từ Tiếng Việt sang mã Database
        String dbRoleTarget = "";
        if (selectedGuiRole.equals("Admin")) {
            dbRoleTarget = "ADMIN";
        } else if (selectedGuiRole.equals("Chủ trọ")) {
            dbRoleTarget = "CHUTRO";
        }
        
        try {
            DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
            model.setRowCount(0); // Xóa sạch bảng cũ
            
            // Lấy toàn bộ danh sách từ SQL
            List<TaiKhoan> list = taiKhoanDAO.getAll();
            
            int stt = 1;
            for (TaiKhoan tk : list) {
                String currentDbRole = tk.getVaiTro();

                // LOGIC LỌC THEO VAI TRÒ
                if (!selectedGuiRole.equals("Tất cả") && !currentDbRole.equalsIgnoreCase(dbRoleTarget)) {
                    continue;
                }

                // LOGIC TÌM KIẾM - Tìm trong tất cả các trường
                if (!searchKeyword.isEmpty()) {
                    String tenDangNhap = tk.getTenDangNhap() != null ? tk.getTenDangNhap().toLowerCase() : "";
                    String hoTen = tk.getHoTen() != null ? tk.getHoTen().toLowerCase() : "";
                    String sdt = tk.getSDT() != null ? tk.getSDT().toLowerCase() : "";
                    String email = tk.getEmail() != null ? tk.getEmail().toLowerCase() : "";
                    String vaiTro = tk.getVaiTro() != null ? tk.getVaiTro().toLowerCase() : "";
                    
                    // Nếu KHÔNG khớp với bất kỳ trường nào thì bỏ qua
                    if (!tenDangNhap.contains(searchKeyword) && 
                        !hoTen.contains(searchKeyword) && 
                        !sdt.contains(searchKeyword) && 
                        !email.contains(searchKeyword) &&
                        !vaiTro.contains(searchKeyword)) {
                        continue;
                    }
                }

                // Hiển thị mật khẩu THẬT thay vì ******
                String matKhau = tk.getMatKhau() != null ? tk.getMatKhau() : "";
                
                // Thêm vào bảng
                model.addRow(new Object[]{
                    stt++,
                    tk.getTenDangNhap(),
                    matKhau, // Hiển thị mật khẩu đã hash
                    tk.getVaiTro(),
                    tk.getHoTen(),
                    tk.getSDT(),
                    tk.getEmail()
                });
            }
            
            // Hiển thị thông báo nếu không tìm thấy
            if (model.getRowCount() == 0 && !searchKeyword.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "Không tìm thấy tài khoản phù hợp với từ khóa: \"" + searchKeyword + "\"", 
                    "Thông báo", 
                    JOptionPane.INFORMATION_MESSAGE);
            }
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, 
                "Lỗi tải dữ liệu: " + ex.getMessage(), 
                "Lỗi", 
                JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
    
    /**
     * Handle add account action
     */
    private void handleAddAccount() {
        JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
        AccountDialog dialog = new AccountDialog(parentFrame, true);
        dialog.setVisible(true);
        
        if (dialog.isSaved) {
            TaiKhoan newTK = dialog.getTaiKhoan();
            try {
                if (taiKhoanDAO.usernameExists(newTK.getTenDangNhap())) {
                    JOptionPane.showMessageDialog(this, "Tên đăng nhập đã tồn tại!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                
                if (taiKhoanDAO.insert(newTK)) {
                    JOptionPane.showMessageDialog(this, "Thêm tài khoản thành công!");
                    loadAccountData(); // Load lại bảng
                } else {
                    JOptionPane.showMessageDialog(this, "Thêm thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Lỗi SQL: " + ex.getMessage());
            }
        }
    }
    
    private void handleEditAccount() {
        int selectedRow = jTable1.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn tài khoản cần sửa!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Lấy username từ cột thứ 2 (index 1)
        String username = jTable1.getValueAt(selectedRow, 1).toString();
        
        try {
            TaiKhoan tkExisting = taiKhoanDAO.getById(username);
            if (tkExisting != null) {
                JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
                AccountDialog dialog = new AccountDialog(parentFrame, true, tkExisting);
                dialog.setVisible(true);
                
                if (dialog.isSaved) {
                    TaiKhoan tkUpdated = dialog.getTaiKhoan();
                    if (taiKhoanDAO.update(tkUpdated)) {
                        JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
                        loadAccountData();
                    } else {
                        JOptionPane.showMessageDialog(this, "Cập nhật thất bại!");
                    }
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi khi lấy thông tin: " + ex.getMessage());
        }
    }
    
    private void handleDeleteAccount() {
        int selectedRow = jTable1.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn tài khoản cần xóa!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String username = jTable1.getValueAt(selectedRow, 1).toString();
        
        int confirm = JOptionPane.showConfirmDialog(this, 
                "Bạn có chắc chắn muốn xóa tài khoản: " + username + "?", 
                "Xác nhận xóa", 
                JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (taiKhoanDAO.delete(username)) {
                    JOptionPane.showMessageDialog(this, "Đã xóa thành công!");
                    loadAccountData();
                } else {
                    JOptionPane.showMessageDialog(this, "Xóa thất bại!");
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Lỗi khi xóa: " + ex.getMessage());
            }
        }
    }
    
    /**
     * Handle search action
     */
    private void handleSearch() {
        loadAccountData();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel2 = new javax.swing.JPanel();
        jPanel12 = new javax.swing.JPanel();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jButton5 = new javax.swing.JButton();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jComboBox1 = new javax.swing.JComboBox<>();
        jButton6 = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jTextField_search = new javax.swing.JTextField();

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));

        jPanel12.setBackground(new java.awt.Color(255, 204, 204));
        jPanel12.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel12.setToolTipText("Trọ nhà Nắng là ứng dụng quản lý nhà trọ hiện đại, giúp chủ trọ dễ dàng theo dõi phòng ốc, khách thuê, hợp đồng và hóa đơn một cách hiệu quả. Với giao diện thân thiện và các tính nắng tối ưu. Trọ Nhà Nắng mang đến trải nghiệm quản lý tiện lợi , minh bạch giúp bạn tiết kiệm thời gian và tối đa hóa lợi nhuận. Hãy cùng Trọ Nhà Nắng xây dựng một môi trường sống tốt đẹp    ");

        jButton2.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        jButton2.setText("Thêm");
        jButton2.addActionListener(this::jButton2ActionPerformed);

        jButton3.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        jButton3.setText("Sửa");
        jButton3.addActionListener(this::jButton3ActionPerformed);

        jButton4.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        jButton4.setText("Xóa");
        jButton4.addActionListener(this::jButton4ActionPerformed);

        jButton5.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        jButton5.setText("Làm mới");
        jButton5.addActionListener(this::jButton5ActionPerformed);

        javax.swing.GroupLayout jPanel12Layout = new javax.swing.GroupLayout(jPanel12);
        jPanel12.setLayout(jPanel12Layout);
        jPanel12Layout.setHorizontalGroup(
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel12Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(jButton4, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jButton5)
                .addGap(23, 23, 23))
        );
        jPanel12Layout.setVerticalGroup(
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel12Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton2)
                    .addComponent(jButton3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jButton4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jButton5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        jLabel11.setFont(new java.awt.Font("Segoe UI Black", 0, 18)); // NOI18N
        jLabel11.setText("Quản lý tài khoản");

        jLabel12.setFont(new java.awt.Font("Segoe UI Black", 0, 16)); // NOI18N
        jLabel12.setText("Tìm kiếm");

        jLabel7.setText("Lọc theo vai trò");

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả", "Admin", "Chủ trọ", " " }));
        jComboBox1.addActionListener(this::jComboBox1ActionPerformed);

        jButton6.setText("Tìm kiếm");
        jButton6.addActionListener(this::jButton6ActionPerformed);

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "STT", "Tên đăng nhập", "Mật khẩu", "Vai trò"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel7)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(94, 94, 94)
                        .addComponent(jTextField_search, javax.swing.GroupLayout.PREFERRED_SIZE, 91, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton6))
                    .addComponent(jPanel12, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 77, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 456, Short.MAX_VALUE)
                    .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 164, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 14, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addComponent(jLabel11)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel12, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel12)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton6)
                    .addComponent(jTextField_search, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 197, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(47, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 496, Short.MAX_VALUE)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 433, Short.MAX_VALUE)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addContainerGap()))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        handleAddAccount();
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jComboBox1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox1ActionPerformed
        loadAccountData();
    }//GEN-LAST:event_jComboBox1ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        handleEditAccount();
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        handleDeleteAccount();
    }//GEN-LAST:event_jButton4ActionPerformed

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5ActionPerformed
        jComboBox1.setSelectedIndex(0); // Reset bộ lọc
        loadAccountData(); // Nút Làm mới
    }//GEN-LAST:event_jButton5ActionPerformed

    private void jButton6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton6ActionPerformed
        loadAccountData(); // Nút Tìm kiếm
    }//GEN-LAST:event_jButton6ActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton6;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField jTextField_search;
    // End of variables declaration//GEN-END:variables
}
