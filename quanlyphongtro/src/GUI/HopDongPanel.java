/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package GUI;

import Database.DatabaseConnection; 
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.awt.HeadlessException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Vector;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class HopDongPanel extends javax.swing.JPanel {
    private Formtrangchu mainForm;
    private final SimpleDateFormat sqlDateFormat = new SimpleDateFormat("yyyy-MM-dd");
    
    // Biến lưu trạng thái chọn
    private String hopDongIDDuocChon = "";
    
    public HopDongPanel(Formtrangchu parentForm) {
            this.mainForm = parentForm;
            initComponents(); // NetBeans generated code
            
            // Cấu hình bảng
            dgvbanghopdong.setRowHeight(25);
            dgvbanghopdong.getTableHeader().setBackground(java.awt.Color.LIGHT_GRAY);
            
            // Load dữ liệu ban đầu
            LoadComboBoxData();
            LoadDataToTable();
            
            // Gán sự kiện thủ công (Nếu chưa gán trong Design)
            addEventHandlers();
    }
    
    // ========================================================================
    // CÁC HÀM XỬ LÝ DATABASE CỤC BỘ (THAY THẾ HELPERCLASS)
    // ========================================================================

    // 1. Hiển thị dữ liệu lên bảng
    private void hienThiBang(String sql) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);
            
            DefaultTableModel model = (DefaultTableModel) dgvbanghopdong.getModel();
            model.setRowCount(0); // Xóa dữ liệu cũ
            
            int colCount = rs.getMetaData().getColumnCount();
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                for (int i = 1; i <= colCount; i++) {
                    row.add(rs.getObject(i));
                }
                model.addRow(row);
            }
            rs.close();
            st.close();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi tải bảng: " + e.getMessage());
        }
    }

    // 2. Thực thi lệnh INSERT/UPDATE/DELETE
    private int executeUpdate(String sql) {
        int ketQua = 0;
        try {
            Connection conn = DatabaseConnection.getConnection();
            Statement st = conn.createStatement();
            ketQua = st.executeUpdate(sql);
            st.close();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi thực thi SQL: " + e.getMessage());
        }
        return ketQua;
    }
    
    // 3. Lấy giá trị đơn lẻ (Ví dụ: Giá phòng)
    private String getValue(String sql) {
        String result = "";
        try {
            Connection conn = DatabaseConnection.getConnection();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);
            if (rs.next()) {
                result = rs.getString(1);
            }
            rs.close();
            st.close();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    // ========================================================================
    // LOGIC NGHIỆP VỤ
    // ========================================================================

    private void LoadDataToTable() {
        String sql = "SELECT [Mã hợp đồng], [Mã phòng], [Mã khách thuê], [Ngày bắt đầu], " +
                     "[Ngày kết thúc], [Giá phòng], [Tiền cọc], [Trạng thái] FROM dbo.hop_dong";
        hienThiBang(sql);
    }
    
    private void LoadComboBoxData() {
        // Load ComboBox Mã Phòng
        cboMaPhong.removeAllItems();
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT [Mã phòng] FROM dbo.phong_tro")) {
            while (rs.next()) {
                cboMaPhong.addItem(rs.getString("Mã phòng"));
            }
        } catch (Exception e) { e.printStackTrace(); }

        // Load ComboBox Khách Thuê
        cboMaKhachThue.removeAllItems();
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT [Mã khách thuê] FROM dbo.khach_thue")) {
            while (rs.next()) {
                cboMaKhachThue.addItem(rs.getString("Mã khách thuê"));
            }
        } catch (Exception e) { e.printStackTrace(); }
        
        // Load ComboBox Trạng Thái
        cboTrangThai.removeAllItems();
        cboTrangThai.addItem("Còn hạn");
        cboTrangThai.addItem("Đã kết thúc");
        cboTrangThai.addItem("Đã hủy");
    }

    // Tự động lấy giá phòng khi chọn Mã Phòng
    private void cboMaPhongActionPerformed(java.awt.event.ActionEvent evt) {
        if (cboMaPhong.getSelectedItem() == null) return;
        
        String maPhong = cboMaPhong.getSelectedItem().toString();
        String sql = "SELECT [Giá phòng] FROM dbo.phong_tro WHERE [Mã phòng] = '" + maPhong + "'";
        String gia = getValue(sql);
        
        if (!gia.isEmpty()) {
            // Format bỏ số 0 thừa (ví dụ 2000000.00 -> 2000000)
            try {
                double giaD = Double.parseDouble(gia);
                java.text.DecimalFormat df = new java.text.DecimalFormat("#");
                txtGiaPhong.setText(df.format(giaD));
            } catch (NumberFormatException e) {
                txtGiaPhong.setText(gia);
            }
        } else {
            txtGiaPhong.setText("");
        }
    }
    
    private void ResetForm() {
        txtMaHD.setText("");
        if (cboMaPhong.getItemCount() > 0) cboMaPhong.setSelectedIndex(0);
        if (cboMaKhachThue.getItemCount() > 0) cboMaKhachThue.setSelectedIndex(0);
        
        dtpNgayBatDau.setDate(new Date());
        dtpNgayKetThuc.setDate(addMonths(new Date(), 6)); 
        
        txtGiaPhong.setText("");
        txtTienCoc.setText("");
        cboTrangThai.setSelectedIndex(0);
        hopDongIDDuocChon = "";
    }
    
    private Date addMonths(Date date, int months) {
        if (date == null) return null;
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.setTime(date);
        cal.add(java.util.Calendar.MONTH, months);
        return cal.getTime();
    }

    private void dgvbanghopdongMouseClicked(java.awt.event.MouseEvent evt) {
        int index = dgvbanghopdong.getSelectedRow();
        if (index >= 0) {
            // Lấy dữ liệu từ dòng chọn đổ lên form
            hopDongIDDuocChon = dgvbanghopdong.getValueAt(index, 0).toString(); // Mã HĐ
            txtMaHD.setText(hopDongIDDuocChon);
            
            cboMaPhong.setSelectedItem(dgvbanghopdong.getValueAt(index, 1).toString());
            cboMaKhachThue.setSelectedItem(dgvbanghopdong.getValueAt(index, 2).toString());
            
            try {
                Object objBD = dgvbanghopdong.getValueAt(index, 3);
                if (objBD != null) dtpNgayBatDau.setDate(sqlDateFormat.parse(objBD.toString()));
                
                Object objKT = dgvbanghopdong.getValueAt(index, 4);
                if (objKT != null) dtpNgayKetThuc.setDate(sqlDateFormat.parse(objKT.toString()));
            } catch (ParseException e) { e.printStackTrace(); }
            
            txtGiaPhong.setText(dgvbanghopdong.getValueAt(index, 5).toString());
            txtTienCoc.setText(dgvbanghopdong.getValueAt(index, 6).toString());
            cboTrangThai.setSelectedItem(dgvbanghopdong.getValueAt(index, 7).toString());
        }
    }

    // --- SỰ KIỆN NÚT THÊM ---
    private void buttonThemActionPerformed(java.awt.event.ActionEvent evt) {
        // Validation
        if (txtMaHD.getText().isEmpty() || txtGiaPhong.getText().isEmpty() || txtTienCoc.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin (Mã HĐ, Giá, Cọc)!", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (dtpNgayBatDau.getDate() == null || dtpNgayKetThuc.getDate() == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn ngày bắt đầu và kết thúc!", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (dtpNgayKetThuc.getDate().before(dtpNgayBatDau.getDate())) {
            JOptionPane.showMessageDialog(this, "Ngày kết thúc phải sau ngày bắt đầu!", "Lỗi ngày", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Kiểm tra trùng mã
        String checkSql = "SELECT COUNT(*) FROM dbo.hop_dong WHERE [Mã hợp đồng] = '" + txtMaHD.getText() + "'";
        if (!getValue(checkSql).equals("0")) {
             JOptionPane.showMessageDialog(this, "Mã hợp đồng này đã tồn tại!", "Trùng mã", JOptionPane.ERROR_MESSAGE);
             return;
        }

        // Thực hiện Insert
        String maHD = txtMaHD.getText();
        String maPhong = cboMaPhong.getSelectedItem().toString();
        String maKhach = cboMaKhachThue.getSelectedItem().toString();
        String ngayBD = sqlDateFormat.format(dtpNgayBatDau.getDate());
        String ngayKT = sqlDateFormat.format(dtpNgayKetThuc.getDate());
        String gia = txtGiaPhong.getText().replace(",", "");
        String coc = txtTienCoc.getText().replace(",", "");
        String trangThai = cboTrangThai.getSelectedItem().toString();
        
        String sql = "INSERT INTO dbo.hop_dong ([Mã hợp đồng], [Mã phòng], [Mã khách thuê], [Ngày bắt đầu], [Ngày kết thúc], [Giá phòng], [Tiền cọc], [Trạng thái]) " +
                     "VALUES (N'" + maHD + "', '" + maPhong + "', '" + maKhach + "', '" + ngayBD + "', '" + ngayKT + "', " + gia + ", " + coc + ", N'" + trangThai + "')";
        
        if (executeUpdate(sql) > 0) {
            // Cập nhật trạng thái phòng thành "Đã thuê" nếu Hợp đồng là "Còn hạn"
            if (trangThai.equals("Còn hạn")) {
                executeUpdate("UPDATE dbo.phong_tro SET [Trạng thái] = N'Đã thuê' WHERE [Mã phòng] = '" + maPhong + "'");
            }
            
            JOptionPane.showMessageDialog(this, "Thêm hợp đồng thành công!");
            LoadDataToTable();
            ResetForm();
        } else {
            JOptionPane.showMessageDialog(this, "Thêm thất bại!");
        }
    }

    // --- SỰ KIỆN NÚT SỬA ---
    private void buttonSuaActionPerformed(java.awt.event.ActionEvent evt) {
        if (hopDongIDDuocChon.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn hợp đồng cần sửa!", "Chưa chọn", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Logic validation giống nút Thêm...
        if (dtpNgayKetThuc.getDate().before(dtpNgayBatDau.getDate())) {
            JOptionPane.showMessageDialog(this, "Ngày kết thúc phải sau ngày bắt đầu!", "Lỗi ngày", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String maHD = txtMaHD.getText();
        String maPhong = cboMaPhong.getSelectedItem().toString();
        String maKhach = cboMaKhachThue.getSelectedItem().toString();
        String ngayBD = sqlDateFormat.format(dtpNgayBatDau.getDate());
        String ngayKT = sqlDateFormat.format(dtpNgayKetThuc.getDate());
        String gia = txtGiaPhong.getText().replace(",", "");
        String coc = txtTienCoc.getText().replace(",", "");
        String trangThai = cboTrangThai.getSelectedItem().toString();
        
        String sql = "UPDATE dbo.hop_dong SET " +
                     "[Mã phòng] = '" + maPhong + "', " +
                     "[Mã khách thuê] = '" + maKhach + "', " +
                     "[Ngày bắt đầu] = '" + ngayBD + "', " +
                     "[Ngày kết thúc] = '" + ngayKT + "', " +
                     "[Giá phòng] = " + gia + ", " +
                     "[Tiền cọc] = " + coc + ", " +
                     "[Trạng thái] = N'" + trangThai + "' " +
                     "WHERE [Mã hợp đồng] = '" + hopDongIDDuocChon + "'";
        
        if (executeUpdate(sql) > 0) {
            // Nếu đổi trạng thái thành "Đã kết thúc" hoặc "Đã hủy", trả phòng về "Trống"
            if (!trangThai.equals("Còn hạn")) {
                executeUpdate("UPDATE dbo.phong_tro SET [Trạng thái] = N'Trống' WHERE [Mã phòng] = '" + maPhong + "'");
            } else {
                 // Nếu sửa lại thành còn hạn thì set phòng thành Đã thuê
                 executeUpdate("UPDATE dbo.phong_tro SET [Trạng thái] = N'Đã thuê' WHERE [Mã phòng] = '" + maPhong + "'");
            }

            JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
            LoadDataToTable();
            ResetForm();
        } else {
             JOptionPane.showMessageDialog(this, "Cập nhật thất bại!");
        }
    }

    // --- SỰ KIỆN NÚT XÓA ---
    private void buttonXoaActionPerformed(java.awt.event.ActionEvent evt) {
        if (hopDongIDDuocChon.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn hợp đồng cần xóa!", "Chưa chọn", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (JOptionPane.showConfirmDialog(this, "Bạn có chắc chắn muốn xóa hợp đồng này?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            // Lấy mã phòng trước khi xóa để update trạng thái
            String maPhong = cboMaPhong.getSelectedItem().toString();
            
            String sql = "DELETE FROM dbo.hop_dong WHERE [Mã hợp đồng] = '" + hopDongIDDuocChon + "'";
            if (executeUpdate(sql) > 0) {
                // Xóa hợp đồng thì phòng trở về trạng thái Trống
                executeUpdate("UPDATE dbo.phong_tro SET [Trạng thái] = N'Trống' WHERE [Mã phòng] = '" + maPhong + "'");
                
                JOptionPane.showMessageDialog(this, "Xóa thành công!");
                LoadDataToTable();
                ResetForm();
            } else {
                JOptionPane.showMessageDialog(this, "Xóa thất bại!");
            }
        }
    }

    // --- SỰ KIỆN NÚT TÌM KIẾM ---
    private void buttonTimKiemActionPerformed(java.awt.event.ActionEvent evt) {
        String keyword = JOptionPane.showInputDialog(this, "Nhập Mã HĐ, Mã Phòng hoặc Mã Khách:");
        if (keyword != null && !keyword.trim().isEmpty()) {
            String sql = "SELECT [Mã hợp đồng], [Mã phòng], [Mã khách thuê], [Ngày bắt đầu], " +
                     "[Ngày kết thúc], [Giá phòng], [Tiền cọc], [Trạng thái] FROM dbo.hop_dong " +
                     "WHERE [Mã hợp đồng] LIKE N'%" + keyword + "%' OR " +
                     "[Mã phòng] LIKE N'%" + keyword + "%' OR " +
                     "[Mã khách thuê] LIKE N'%" + keyword + "%'";
            hienThiBang(sql);
        } else {
            LoadDataToTable(); // Load lại tất cả nếu không nhập gì
        }
    }

    private void buttonClearActionPerformed(java.awt.event.ActionEvent evt) {                                          
        ResetForm();
        LoadDataToTable();
    } 

    private void addEventHandlers() {
        buttonThem.addActionListener(this::buttonThemActionPerformed);
        buttonSua.addActionListener(this::buttonSuaActionPerformed);
        buttonXoa.addActionListener(this::buttonXoaActionPerformed);
        buttonTimKiem.addActionListener(this::buttonTimKiemActionPerformed);
        buttonClear.addActionListener(this::buttonClearActionPerformed);
        cboMaPhong.addActionListener(this::cboMaPhongActionPerformed);
        
        dgvbanghopdong.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                dgvbanghopdongMouseClicked(evt);
            }
        });
    }
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel9 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        txtMaHD = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        txtTienCoc = new javax.swing.JTextField();
        txtSoNguoi = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        txtGiaPhong = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        cboMaPhong = new javax.swing.JComboBox<>();
        jLabel8 = new javax.swing.JLabel();
        cboMaKhachThue = new javax.swing.JComboBox<>();
        dtpNgayBatDau = new com.toedter.calendar.JDateChooser();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        dtpNgayKetThuc = new com.toedter.calendar.JDateChooser();
        cboTrangThai = new javax.swing.JComboBox<>();
        buttonSua = new javax.swing.JButton();
        buttonXoa = new javax.swing.JButton();
        buttonClear = new javax.swing.JButton();
        button1 = new javax.swing.JButton();
        buttonThem = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jLabel12 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        dgvbanghopdong = new javax.swing.JTable();
        txtTimKiem = new javax.swing.JTextField();
        buttonTimKiem = new javax.swing.JButton();

        jLabel9.setText("Mã hợp đồng");

        setBackground(new java.awt.Color(200, 230, 255));

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        jLabel1.setFont(new java.awt.Font("Times New Roman", 1, 20)); // NOI18N
        jLabel1.setText("Nhập dữ liệu");

        jLabel2.setText("Mã hợp đồng");

        txtMaHD.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(178, 173, 173)));
        txtMaHD.setName("txtMaHD"); // NOI18N

        jLabel3.setText("Giá phòng");

        jLabel4.setText("Số người");

        txtTienCoc.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(178, 173, 173)));
        txtTienCoc.setName("txtTienCoc"); // NOI18N

        txtSoNguoi.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(178, 173, 173)));
        txtSoNguoi.setName("txtSoNguoi"); // NOI18N

        jLabel5.setText("Mã hợp đồng");

        jLabel6.setText("Phòng");

        txtGiaPhong.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(178, 173, 173)));
        txtGiaPhong.setName("txtGiaPhong"); // NOI18N

        jLabel7.setText("Tiền cọc");

        cboMaPhong.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cboMaPhong.setName("cboMaPhong"); // NOI18N

        jLabel8.setText("Mã khách hàng");

        cboMaKhachThue.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cboMaKhachThue.setName("cboMaKhachThue"); // NOI18N

        dtpNgayBatDau.setBackground(new java.awt.Color(255, 255, 255));
        dtpNgayBatDau.setName("dtpNgayBatDau"); // NOI18N

        jLabel10.setText("Ngày bắt đầu");

        jLabel11.setText("Ngày kết thúc");

        dtpNgayKetThuc.setBackground(new java.awt.Color(255, 255, 255));
        dtpNgayKetThuc.setName("dtpNgayKetThuc"); // NOI18N

        cboTrangThai.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Còn hạn", "Hết hạn" }));
        cboTrangThai.setName("cboTrangThai"); // NOI18N

        buttonSua.setBackground(new java.awt.Color(245, 242, 242));
        buttonSua.setFont(new java.awt.Font("Times New Roman", 0, 14)); // NOI18N
        buttonSua.setForeground(new java.awt.Color(0, 102, 204));
        buttonSua.setText("Sửa hợp đồng");
        buttonSua.setName("buttonSua"); // NOI18N

        buttonXoa.setBackground(new java.awt.Color(245, 242, 242));
        buttonXoa.setFont(new java.awt.Font("Times New Roman", 0, 14)); // NOI18N
        buttonXoa.setForeground(new java.awt.Color(0, 102, 204));
        buttonXoa.setText("Xóa hợp đồng");
        buttonXoa.setName("buttonXoa"); // NOI18N

        buttonClear.setBackground(new java.awt.Color(245, 242, 242));
        buttonClear.setFont(new java.awt.Font("Times New Roman", 0, 14)); // NOI18N
        buttonClear.setForeground(new java.awt.Color(0, 102, 204));
        buttonClear.setText("Reset");
        buttonClear.setName("buttonClear"); // NOI18N

        button1.setBackground(new java.awt.Color(245, 242, 242));
        button1.setFont(new java.awt.Font("Times New Roman", 0, 14)); // NOI18N
        button1.setForeground(new java.awt.Color(0, 102, 204));
        button1.setText("Trở về");
        button1.setName("button1"); // NOI18N

        buttonThem.setBackground(new java.awt.Color(245, 242, 242));
        buttonThem.setFont(new java.awt.Font("Times New Roman", 0, 14)); // NOI18N
        buttonThem.setForeground(new java.awt.Color(0, 102, 204));
        buttonThem.setText("Tạo hợp đồng");
        buttonThem.setName("buttonThem"); // NOI18N

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 114, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addComponent(cboMaPhong, javax.swing.GroupLayout.Alignment.LEADING, 0, 177, Short.MAX_VALUE)
                                .addComponent(jLabel2, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 101, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(txtMaHD, javax.swing.GroupLayout.Alignment.LEADING))
                            .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 101, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 101, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cboMaKhachThue, javax.swing.GroupLayout.PREFERRED_SIZE, 177, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(51, 51, 51)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 101, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 101, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 101, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtSoNguoi)
                            .addComponent(dtpNgayBatDau, javax.swing.GroupLayout.DEFAULT_SIZE, 177, Short.MAX_VALUE)
                            .addComponent(dtpNgayKetThuc, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(54, 54, 54)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtTienCoc)
                            .addComponent(txtGiaPhong)
                            .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 101, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 101, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 101, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cboTrangThai, 0, 177, Short.MAX_VALUE))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 44, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(buttonSua, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(buttonXoa, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(buttonClear, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(button1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(buttonThem, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(24, 24, 24))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtMaHD, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtSoNguoi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtGiaPhong, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(12, 12, 12)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(txtTienCoc, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(cboMaPhong, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(dtpNgayBatDau, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 12, Short.MAX_VALUE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(jLabel11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(cboMaKhachThue, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(dtpNgayKetThuc, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cboTrangThai, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(7, 7, 7))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(23, 23, 23)
                        .addComponent(buttonThem)
                        .addGap(18, 18, 18)
                        .addComponent(buttonSua)
                        .addGap(18, 18, 18)
                        .addComponent(buttonXoa)
                        .addGap(18, 18, 18)
                        .addComponent(buttonClear)
                        .addGap(18, 18, 18)
                        .addComponent(button1)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(18, 18, 18))
        );

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));

        jLabel12.setFont(new java.awt.Font("Times New Roman", 1, 20)); // NOI18N
        jLabel12.setText("Bảng dữ liệu");

        dgvbanghopdong.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Mã hợp đồng", "Phòng", "Mã khách thuê", "Ngày bắt đầu"
            }
        ));
        dgvbanghopdong.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_ALL_COLUMNS);
        dgvbanghopdong.setName("dgvbanghopdong"); // NOI18N
        dgvbanghopdong.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        dgvbanghopdong.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        jScrollPane1.setViewportView(dgvbanghopdong);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 114, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(701, Short.MAX_VALUE))
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 825, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 12, Short.MAX_VALUE)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 216, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(19, 19, 19))
        );

        txtTimKiem.setName("txtTimKiem"); // NOI18N

        buttonTimKiem.setBackground(new java.awt.Color(245, 242, 242));
        buttonTimKiem.setFont(new java.awt.Font("Times New Roman", 0, 14)); // NOI18N
        buttonTimKiem.setForeground(new java.awt.Color(0, 102, 204));
        buttonTimKiem.setText("Tìm kiếm");
        buttonTimKiem.setName("buttonTimKiem"); // NOI18N

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(txtTimKiem, javax.swing.GroupLayout.PREFERRED_SIZE, 202, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(buttonTimKiem))
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(16, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtTimKiem)
                    .addComponent(buttonTimKiem, javax.swing.GroupLayout.DEFAULT_SIZE, 28, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(14, 14, 14))
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton button1;
    private javax.swing.JButton buttonClear;
    private javax.swing.JButton buttonSua;
    private javax.swing.JButton buttonThem;
    private javax.swing.JButton buttonTimKiem;
    private javax.swing.JButton buttonXoa;
    private javax.swing.JComboBox<String> cboMaKhachThue;
    private javax.swing.JComboBox<String> cboMaPhong;
    private javax.swing.JComboBox<String> cboTrangThai;
    private javax.swing.JTable dgvbanghopdong;
    private com.toedter.calendar.JDateChooser dtpNgayBatDau;
    private com.toedter.calendar.JDateChooser dtpNgayKetThuc;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextField txtGiaPhong;
    private javax.swing.JTextField txtMaHD;
    private javax.swing.JTextField txtSoNguoi;
    private javax.swing.JTextField txtTienCoc;
    private javax.swing.JTextField txtTimKiem;
    // End of variables declaration//GEN-END:variables

}
