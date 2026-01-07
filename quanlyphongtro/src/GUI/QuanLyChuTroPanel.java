/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package GUI;
import DAO.TaiKhoanDAO;
import Models.TaiKhoan;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
public class QuanLyChuTroPanel extends javax.swing.JPanel {
    
    private TaiKhoanDAO dao;
    
    public QuanLyChuTroPanel() {
        initComponents();
        dao = new TaiKhoanDAO();
        setupEventHandlers();
        loadData();
    }
    private void setupTable() {
        DefaultTableModel model = (DefaultTableModel) tblChuTro.getModel();
        model.setColumnIdentifiers(new Object[]{
            "Mã chủ trọ", "Họ tên", "SĐT", "Email", "CMT/CCCD"
        });
    }

    // --- Gán sự kiện (Action Listeners) ---
    private void setupEventHandlers() {
        // Sự kiện click vào dòng trong bảng
        tblChuTro.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblChuTroMouseClicked(evt);
            }
        });
        
        // Sự kiện các nút
        btnThem.addActionListener(evt -> btnThemActionPerformed(evt));
        btnSua.addActionListener(evt -> btnSuaActionPerformed(evt));
        btnXoa.addActionListener(evt -> btnXoaActionPerformed(evt));
        btnLamMoi.addActionListener(evt -> btnLamMoiActionPerformed(evt));
        btnXuat.addActionListener(evt -> btnXuatActionPerformed(evt));
    }

    // --- 1. Tải dữ liệu (Chỉ lấy CHUTRO) ---
    private void loadData() {
        try {
            DefaultTableModel model = (DefaultTableModel) tblChuTro.getModel();
            model.setRowCount(0);
            
            // Gọi hàm lấy danh sách Chủ trọ từ DAO
            List<TaiKhoan> list = dao.getDanhSachChuTro();
            
            for (TaiKhoan tk : list) {
                model.addRow(new Object[]{
                    tk.getTenDangNhap(),
                    tk.getHoTen(),
                    tk.getSDT(),
                    tk.getEmail(),
                    tk.getCMT()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi tải dữ liệu: " + ex.getMessage());
        }
    }

    // --- 2. Xử lý sự kiện Click vào bảng (Đổ dữ liệu lên Textbox để sửa) ---
    private void tblChuTroMouseClicked(java.awt.event.MouseEvent evt) {                                       
        int row = tblChuTro.getSelectedRow();
        if (row >= 0) {
            // Lấy dữ liệu từ bảng đổ vào các ô text
            txtMaChuTro.setText(tblChuTro.getValueAt(row, 0).toString());
            txtHoTen.setText(tblChuTro.getValueAt(row, 1).toString());
            txtSDT.setText(tblChuTro.getValueAt(row, 2).toString());
            txtEmail.setText(tblChuTro.getValueAt(row, 3).toString());
            txtCMT.setText(tblChuTro.getValueAt(row, 4).toString());
            
            // Khi chọn dòng thì khóa mã lại không cho sửa (vì là khóa chính)
            txtMaChuTro.setEditable(false);
            
            // Ẩn mật khẩu (không hiển thị mật khẩu thật vì bảo mật)
            txtMatKhau.setText("******");
            txtMatKhau.setEnabled(false); // Muốn đổi pass phải dùng chức năng riêng hoặc reset
        }
    }                                      

    // --- 3. Chức năng THÊM ---
    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {                                        
        // Validate dữ liệu rỗng
        if (txtMaChuTro.getText().trim().isEmpty() || txtHoTen.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập Mã và Họ tên!");
            return;
        }

        TaiKhoan tk = new TaiKhoan();
        tk.setTenDangNhap(txtMaChuTro.getText().trim());
        tk.setMatKhau(new String(txtMatKhau.getPassword()));
        tk.setHoTen(txtHoTen.getText().trim());
        tk.setSDT(txtSDT.getText().trim());
        tk.setEmail(txtEmail.getText().trim());
        tk.setCMT(txtCMT.getText().trim());
        tk.setVaiTro("CHUTRO"); // Cứng vai trò là CHỦ TRỌ

        try {
            if (dao.usernameExists(tk.getTenDangNhap())) {
                JOptionPane.showMessageDialog(this, "Mã chủ trọ đã tồn tại!");
                return;
            }
            if (dao.insert(tk)) {
                JOptionPane.showMessageDialog(this, "Thêm chủ trọ thành công!");
                loadData();
                btnLamMoiActionPerformed(null); // Reset form sau khi thêm
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi thêm: " + ex.getMessage());
        }
    }                                       

    // --- 4. Chức năng SỬA ---
    private void btnSuaActionPerformed(java.awt.event.ActionEvent evt) {                                       
        if (txtMaChuTro.getText().isEmpty() || !txtMaChuTro.isEditable() == false && tblChuTro.getSelectedRow() < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn chủ trọ từ danh sách để sửa!");
            return;
        }

        TaiKhoan tk = new TaiKhoan();
        tk.setTenDangNhap(txtMaChuTro.getText()); // Khóa chính dùng để WHERE trong SQL
        tk.setHoTen(txtHoTen.getText());
        tk.setSDT(txtSDT.getText());
        tk.setEmail(txtEmail.getText());
        tk.setCMT(txtCMT.getText());
        tk.setVaiTro("CHUTRO"); // Giữ nguyên vai trò

        try {
            // Gọi hàm update trong DAO
            if (dao.update(tk)) {
                JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
                loadData();
                btnLamMoiActionPerformed(null);
            } else {
                JOptionPane.showMessageDialog(this, "Cập nhật thất bại!");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi sửa: " + ex.getMessage());
        }
    }                                      

    // --- 5. Chức năng XÓA ---
    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {                                       
        String ma = txtMaChuTro.getText();
        if (ma.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Chưa chọn chủ trọ để xóa!");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, "Bạn chắc chắn muốn xóa chủ trọ: " + ma + "?");
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (dao.delete(ma)) {
                    JOptionPane.showMessageDialog(this, "Đã xóa thành công!");
                    loadData();
                    btnLamMoiActionPerformed(null);
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Lỗi xóa: " + ex.getMessage());
            }
        }
    }                                      

    // --- 6. Chức năng LÀM MỚI (Reset Form) ---
    private void btnLamMoiActionPerformed(java.awt.event.ActionEvent evt) {                                          
        txtMaChuTro.setText("");
        txtMatKhau.setText("");
        txtHoTen.setText("");
        txtSDT.setText("");
        txtEmail.setText("");
        txtCMT.setText("");
        
        txtMaChuTro.setEditable(true); // Mở khóa lại ô mã để nhập mới
        txtMatKhau.setEnabled(true);   // Mở khóa lại ô mật khẩu
        tblChuTro.clearSelection();    // Bỏ chọn dòng trên bảng
    }                                         

    // --- 7. Chức năng XUẤT DANH SÁCH (Export CSV) ---
    private void btnXuatActionPerformed(java.awt.event.ActionEvent evt) {                                        
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Chọn nơi lưu danh sách");
        
        int userSelection = fileChooser.showSaveDialog(this);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            // Thêm đuôi .csv nếu người dùng quên
            String filePath = fileToSave.getAbsolutePath();
            if (!filePath.toLowerCase().endsWith(".csv")) {
                filePath += ".csv";
            }
            
            try (FileWriter fw = new FileWriter(filePath)) {
                // Viết tiêu đề cột
                fw.write("Ma Chu Tro, Ho Ten, SDT, Email, CMT\n");
                
                // Viết dữ liệu từ bảng
                DefaultTableModel model = (DefaultTableModel) tblChuTro.getModel();
                for (int i = 0; i < model.getRowCount(); i++) {
                    for (int j = 0; j < model.getColumnCount(); j++) {
                        Object value = model.getValueAt(i, j);
                        // Xử lý dấu phẩy nếu có trong dữ liệu để tránh lỗi CSV
                        String text = (value == null ? "" : value.toString());
                        fw.write(text + ",");
                    }
                    fw.write("\n"); // Xuống dòng mới
                }
                JOptionPane.showMessageDialog(this, "Xuất file thành công: " + filePath);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Lỗi xuất file: " + ex.getMessage());
            }
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        txtMaChuTro = new javax.swing.JTextField();
        txtHoTen = new javax.swing.JTextField();
        txtSDT = new javax.swing.JTextField();
        txtEmail = new javax.swing.JTextField();
        txtCMT = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnLamMoi = new javax.swing.JButton();
        btnXuat = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblChuTro = new javax.swing.JTable();
        txtMatKhau = new javax.swing.JPasswordField();

        jPanel2.setBackground(new java.awt.Color(255, 204, 204));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        jLabel1.setText("Mã chủ trọ:");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        jLabel2.setText("Mật khẩu:");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        jLabel3.setText("Họ tên:");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        jLabel4.setText("SĐT:");

        jLabel5.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        jLabel5.setText("Email:");

        txtMaChuTro.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N

        txtHoTen.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N

        txtSDT.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N

        txtEmail.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N

        txtCMT.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N

        jLabel6.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        jLabel6.setText("CMT/CCCD:");

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        jLabel7.setText("Quản lý danh sách chủ trọ");

        btnThem.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        btnThem.setText("Thêm");

        btnSua.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        btnSua.setText("Sửa");

        btnXoa.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        btnXoa.setText("Xóa");

        btnLamMoi.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        btnLamMoi.setText("Reset");

        btnXuat.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        btnXuat.setText("Xuất danh sách");

        tblChuTro.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Mã chủ trọ", "Họ tên", "Số điện thoại", "Email", "CCCD"
            }
        ));
        jScrollPane1.setViewportView(tblChuTro);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel3)
                            .addComponent(jLabel2)
                            .addComponent(jLabel1))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(txtHoTen, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 138, Short.MAX_VALUE)
                            .addComponent(txtMaChuTro, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtMatKhau))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel6)
                            .addComponent(jLabel4, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel5, javax.swing.GroupLayout.Alignment.TRAILING))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtCMT, javax.swing.GroupLayout.PREFERRED_SIZE, 172, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addComponent(txtEmail, javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(txtSDT, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 172, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(117, 117, 117)
                        .addComponent(jLabel7))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 503, Short.MAX_VALUE)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(btnThem)
                                .addGap(18, 18, 18)
                                .addComponent(btnSua)
                                .addGap(18, 18, 18)
                                .addComponent(btnXoa)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnLamMoi)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnXuat)))))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel7)
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(txtSDT, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel4))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtEmail, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel5))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel6)
                            .addComponent(txtCMT, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(26, 26, 26))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel1)
                            .addComponent(txtMaChuTro, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtHoTen, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel3))
                        .addGap(13, 13, 13)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtMatKhau, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel2))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnThem)
                    .addComponent(btnSua)
                    .addComponent(btnXoa)
                    .addComponent(btnLamMoi)
                    .addComponent(btnXuat))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 141, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(95, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLamMoi;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnXoa;
    private javax.swing.JButton btnXuat;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tblChuTro;
    private javax.swing.JTextField txtCMT;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtHoTen;
    private javax.swing.JTextField txtMaChuTro;
    private javax.swing.JPasswordField txtMatKhau;
    private javax.swing.JTextField txtSDT;
    // End of variables declaration//GEN-END:variables
}
