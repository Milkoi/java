/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package GUI;
import Database.DatabaseConnection; 
import java.awt.HeadlessException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Vector;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class HoaDonPanel extends javax.swing.JPanel {
    private Formtrangchu _formchinh;

    private String MaHoaDonDuocChon = "";
    private String HoaDonIDDuocChon = "";
    private String MaPhongDuocChon = "";

    private DefaultTableModel DtTienDien = new DefaultTableModel();
    private DefaultTableModel DtTienNuoc = new DefaultTableModel();
    private DefaultTableModel DtTienDichVu = new DefaultTableModel();
    private final SimpleDateFormat sqlDateFormat = new SimpleDateFormat("yyyy-MM-dd");

    public HoaDonPanel(Formtrangchu mainForm) {
        this._formchinh = mainForm;
        initComponents(); 
        KhoiTaoDataTable();
        hoadon_Load();
        addEvents();
    }
    private void hienThiBang(String sql, javax.swing.JTable table) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);
            
            DefaultTableModel model = (DefaultTableModel) table.getModel();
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

    // 2. Lấy dữ liệu trả về DefaultTableModel (Thay ExecuteQuery)
    private DefaultTableModel getDatatable(String sql) {
        DefaultTableModel model = new DefaultTableModel();
        try {
            Connection conn = DatabaseConnection.getConnection();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);
            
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
        }
        return model;
    }

    // 3. Thực thi INSERT/UPDATE/DELETE (Thay ExecuteNonQuery)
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
    
    // 4. Lấy giá phòng
    private Double layGiaPhong(String maPhong) {
        Double gia = null;
        String sql = "SELECT [Giá phòng] FROM dbo.phong_tro WHERE [Mã phòng] = '" + maPhong + "'";
        try {
            Connection conn = DatabaseConnection.getConnection();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);
            if (rs.next()) {
                gia = rs.getDouble(1);
            }
            rs.close();
            st.close();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return gia;
    }

    // 5. Kiểm tra trùng hóa đơn
    private boolean kiemTraTrungHoaDon(String maPhong, String thang, String idLoaiTru) {
        boolean isTrung = false;
        String sql = "SELECT COUNT(*) FROM dbo.hoa_don WHERE [Mã phòng] = '" + maPhong + "' AND [Tháng] = N'" + thang + "'";
        if (!idLoaiTru.isEmpty()) {
            sql += " AND ID != " + idLoaiTru;
        }
        try {
            Connection conn = DatabaseConnection.getConnection();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);
            if (rs.next()) {
                isTrung = rs.getInt(1) > 0;
            }
            rs.close();
            st.close();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return isTrung;
    }

    // =========================================================================
    // KẾT THÚC KHU VỰC HÀM DATABASE
    // =========================================================================

    private void hoadon_Load() {
        LoadDataToDGV();
        LoadComboBoxes();
        
        // Set ngày mặc định (Trừ 1 tháng)
        dtpdenngaybatdau.setDate(addMonths(new Date(), -1));
        dtpnuocngaybatdau.setDate(addMonths(new Date(), -1));
        dtpdvngaybatdau.setDate(addMonths(new Date(), -1));
        
        // Cấu hình bảng
        caidat(dgvhoadon);
        caidat(dgvtiendien);
        caidat(dgvtiennuoc);
        caidat(dgvtiendichvu);
    }
    
    private Date addMonths(Date date, int months) {
        if (date == null) return null;
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.setTime(date);
        cal.add(java.util.Calendar.MONTH, months);
        return cal.getTime();
    }
    
    private void caidat(javax.swing.JTable table) {
        table.getTableHeader().setBackground(java.awt.Color.LIGHT_GRAY);
        table.getTableHeader().setForeground(java.awt.Color.BLACK);
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        table.setDefaultEditor(Object.class, null);
        table.setSelectionBackground(new java.awt.Color(57, 105, 138)); 
        table.setSelectionForeground(java.awt.Color.WHITE);
        table.setRowHeight(25);
    }
    
    private void KhoiTaoDataTable() {
        // Bảng Điện
        DtTienDien = new DefaultTableModel();
        DtTienDien.addColumn("Mã phòng");
        DtTienDien.addColumn("Chỉ số đầu");
        DtTienDien.addColumn("Chỉ số cuối");
        DtTienDien.addColumn("Giá điện");
        DtTienDien.addColumn("Số điện");
        DtTienDien.addColumn("Thành tiền");
        DtTienDien.addColumn("Ngày BĐ");
        DtTienDien.addColumn("Ngày KT");
        dgvtiendien.setModel(DtTienDien);

        // Bảng Nước
        DtTienNuoc = new DefaultTableModel();
        DtTienNuoc.addColumn("Mã phòng");
        DtTienNuoc.addColumn("Giá tiền");
        DtTienNuoc.addColumn("Ngày BĐ");
        DtTienNuoc.addColumn("Ngày KT");
        dgvtiennuoc.setModel(DtTienNuoc);

        // Bảng Dịch vụ
        DtTienDichVu = new DefaultTableModel();
        DtTienDichVu.addColumn("Mã phòng");
        DtTienDichVu.addColumn("Tên dịch vụ");
        DtTienDichVu.addColumn("Giá tiền");
        DtTienDichVu.addColumn("Ngày BĐ");
        DtTienDichVu.addColumn("Ngày KT");
        dgvtiendichvu.setModel(DtTienDichVu);
    }
    
    private void LoadDataToDGV() {
        String sql = "SELECT " +
                     "hd.ID, hd.[Mã hoá đơn], pt.[Mã phòng], pt.[Loại phòng], hd.[Giá phòng], " +
                     "hd.[Ngày bắt đầu], hd.[Ngày kết thúc], hd.[Ngày thanh toán], hd.[Tổng tiền], hd.[Trạng thái], hd.[Tháng] "+
                     "FROM dbo.hoa_don hd " +
                     "INNER JOIN dbo.phong_tro pt ON hd.[Mã phòng] = pt.[Mã phòng]";
        hienThiBang(sql, dgvhoadon);
    }
    
    private void LoadComboBoxes() {
        cbomaphong.removeAllItems();
        try {
            Connection conn = DatabaseConnection.getConnection();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT [Mã phòng] FROM dbo.phong_tro");
            while(rs.next()){
                cbomaphong.addItem(rs.getString("Mã phòng"));
            }
            rs.close();
            st.close();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        cbotrangthai.removeAllItems();
        cbotrangthai.addItem("Chưa thanh toán");
        cbotrangthai.addItem("Đã thanh toán");
        cbotrangthai.setSelectedIndex(0);
    }
    
    private void cbomaphong_SelectedIndexChanged() {
        if (cbomaphong.getSelectedItem() == null) {
            return;
        }
        String maPhong = cbomaphong.getSelectedItem().toString();
        Double gia = layGiaPhong(maPhong);

        if (gia != null) {
            java.text.DecimalFormat df = new java.text.DecimalFormat("#");
            txtgiaphong.setText(df.format(gia));
        } else {
            txtgiaphong.setText(""); 
        }
    }
    
    private String GetTrangThai() {
        return "N'" + cbotrangthai.getSelectedItem().toString() + "'";
    }
    
    private void ResetForm() {
        MaHoaDonDuocChon = "";
        HoaDonIDDuocChon = "";
        MaPhongDuocChon = "";
        txtmahd.setText("");
        txtthang.setText("");
        txttimkiemphong.setText("");
        if(cbomaphong.getItemCount() > 0) cbomaphong.setSelectedIndex(0);
        
        txtgiaphong.setText("");
        txttongtien.setText("");
        dtpngaybatdau.setDate(new Date());
        dtpngayketthuc.setDate(addMonths(new Date(), 1));
        dtpngaythanhtoan.setDate(null);
        cbotrangthai.setSelectedIndex(0);
        
        ResetInputChiTiet();
        DtTienDien.setRowCount(0);   
        DtTienNuoc.setRowCount(0);   
        DtTienDichVu.setRowCount(0); 
    }
    
    private void ResetInputChiTiet() {
        txtchisodau.setText("");
        txtchisocuoi.setText("");
        txtgiadien.setText(""); 
        dtpdenngaybatdau.setDate(addMonths(new Date(), -1));
        dtpdenngayketthuc.setDate(null);

        txtgiatiennuoc.setText("");
        dtpnuocngaybatdau.setDate(addMonths(new Date(), -1));
        dtpnuocngayketthuc.setDate(null);

        txttendichvu.setText("");
        txtgiatiendv.setText("");
        dtpdvngaybatdau.setDate(addMonths(new Date(), -1));
        dtpdvngayketthuc.setDate(null);
    }

    // --- SỰ KIỆN THÊM ---
    private void btnthem_Click() {
        if (_formchinh == null) return;

        String maPhong = cbomaphong.getSelectedItem() != null ? cbomaphong.getSelectedItem().toString() : "";
        Date ngayBatDau = dtpngaybatdau.getDate();
        Date ngayKetThuc = dtpngayketthuc.getDate();
        SimpleDateFormat monthFormat = new SimpleDateFormat("MM/yyyy");
        String thangStr = "";
        if (ngayBatDau != null) {
            thangStr = monthFormat.format(ngayBatDau);
        }
        if (maPhong.isEmpty() || txtgiaphong.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn Mã phòng và kiểm tra Giá phòng.", "Thiếu Thông Tin", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (ngayKetThuc.before(ngayBatDau)) {
            JOptionPane.showMessageDialog(this, "Ngày kết thúc phải sau ngày bắt đầu!", "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (kiemTraTrungHoaDon(maPhong, thangStr, "")) {
             JOptionPane.showMessageDialog(this, "Không thể tạo hóa đơn!\nPhòng " + maPhong + " đã có hóa đơn trong tháng " + thangStr + " rồi.", "Trùng Hóa Đơn", JOptionPane.ERROR_MESSAGE);
             return; 
        }
        if (DtTienDien.getRowCount() == 0 && DtTienNuoc.getRowCount() == 0 && DtTienDichVu.getRowCount() == 0) {
             JOptionPane.showMessageDialog(this, "Vui lòng thêm chi tiết tiền điện, nước hoặc dịch vụ trước khi tạo hóa đơn!", "Thiếu Chi Tiết", JOptionPane.WARNING_MESSAGE);
             return; 
        }
        
        String giaPhong = txtgiaphong.getText().replace(",", "");
        String trangThai = GetTrangThai();
        Date dateThanhToanVal = dtpngaythanhtoan.getDate();
        String ngayThanhToan = (dateThanhToanVal != null) ? "'" + sqlDateFormat.format(dateThanhToanVal) + "'" : "NULL";
        
        String sqlInsertHD = "INSERT INTO dbo.hoa_don " + 
        "([Mã phòng], [Ngày bắt đầu], [Ngày kết thúc], [Giá phòng], [Ngày thanh toán], [Trạng thái], [Tháng]) " + 
        "VALUES ('" + maPhong + "', '" + sqlDateFormat.format(ngayBatDau) + "', '" + 
        sqlDateFormat.format(ngayKetThuc) + "', " + giaPhong + ", " + 
        ngayThanhToan + ", " + trangThai + ", N'" + thangStr + "')";
        
        String newHoaDonID = "0";
        try {
            Connection conn = DatabaseConnection.getConnection();
            Statement st = conn.createStatement();
            st.executeUpdate(sqlInsertHD, Statement.RETURN_GENERATED_KEYS);
            ResultSet rs = st.getGeneratedKeys();
            if (rs.next()) {
                newHoaDonID = rs.getString(1);
            }
            rs.close();
            st.close();
            conn.close();
            
            if (newHoaDonID.equals("0")) {
                JOptionPane.showMessageDialog(this, "Không lấy được ID Hóa đơn mới.", "Lỗi Hệ Thống", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi khi thêm Hóa đơn gốc: " + ex.getMessage(), "Lỗi SQL", JOptionPane.ERROR_MESSAGE);
            return;
        }

        ThemChiTiet(newHoaDonID, maPhong);
        JOptionPane.showMessageDialog(this, "Thêm hóa đơn và chi tiết thành công!", "Thành Công", JOptionPane.INFORMATION_MESSAGE);
        LoadDataToDGV();
        ResetForm();
    }
    
    // --- SỰ KIỆN SỬA ---
    private void btnsus_Click() {
        if (HoaDonIDDuocChon.isEmpty() || MaHoaDonDuocChon.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn Hóa đơn cần Sửa trên bảng danh sách.", "Chưa chọn", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String maPhong = cbomaphong.getSelectedItem().toString();
        Date ngayBatDau = dtpngaybatdau.getDate();
        Date ngayKetThuc = dtpngayketthuc.getDate();
        SimpleDateFormat monthFormat = new SimpleDateFormat("MM/yyyy");
        String thangStr = "";
        if (ngayBatDau != null) {
            thangStr = monthFormat.format(ngayBatDau);
        }

        if (maPhong.isEmpty() || txtgiaphong.getText().isEmpty() || ngayBatDau == null || ngayKetThuc == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin chung.", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (ngayKetThuc.before(ngayBatDau)) {
            JOptionPane.showMessageDialog(this, "Ngày kết thúc phải sau ngày bắt đầu!", "Lỗi ngày tháng", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (DtTienDien.getRowCount() == 0 && DtTienNuoc.getRowCount() == 0 && DtTienDichVu.getRowCount() == 0) {
             JOptionPane.showMessageDialog(this, "Vui lòng thêm chi tiết tiền điện, nước hoặc dịch vụ!", "Thiếu Chi Tiết", JOptionPane.WARNING_MESSAGE);
             return; 
        }
        if (kiemTraTrungHoaDon(maPhong, thangStr, HoaDonIDDuocChon)) {
             JOptionPane.showMessageDialog(this, "Không thể cập nhật!\nPhòng " + maPhong + " đã có hóa đơn khác trong tháng " + thangStr + " rồi.", "Trùng lặp dữ liệu", JOptionPane.ERROR_MESSAGE);
             return;
        }

        if (JOptionPane.showConfirmDialog(this, "Bạn có chắc chắn muốn cập nhật hóa đơn này?", "Xác nhận Sửa", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            String giaPhong = txtgiaphong.getText().replace(",", "");
            String trangThai = GetTrangThai();
            Date dateTT = dtpngaythanhtoan.getDate();
            String ngayTT = (dateTT != null) ? "'" + sqlDateFormat.format(dateTT) + "'" : "NULL";

            String sqlUpdateHD = "UPDATE dbo.hoa_don SET " +
                                 "[Mã phòng] = '" + maPhong + "', " +
                                 "[Ngày bắt đầu] = '" + sqlDateFormat.format(ngayBatDau) + "', " +
                                 "[Ngày kết thúc] = '" + sqlDateFormat.format(ngayKetThuc) + "', " +
                                 "[Giá phòng] = " + giaPhong + ", " +
                                 "[Ngày thanh toán] = " + ngayTT + ", " +
                                 "[Trạng thái] = " + trangThai + ", " +
                                 "[Tháng] = N'" + thangStr + "' " +
                                 "WHERE ID = " + HoaDonIDDuocChon;
            
            if (executeUpdate(sqlUpdateHD) > 0) {
                String sqlDelete = "DELETE FROM dbo.tien_dien WHERE [Mã hoá đơn] = " + HoaDonIDDuocChon + "; " +
                                   "DELETE FROM dbo.tien_nuoc WHERE [Mã hoá đơn] = " + HoaDonIDDuocChon + "; " +
                                   "DELETE FROM dbo.tien_dich_vu WHERE [Mã hoá đơn] = " + HoaDonIDDuocChon;
                executeUpdate(sqlDelete);
                ThemChiTiet(HoaDonIDDuocChon, maPhong);
                JOptionPane.showMessageDialog(this, "Cập nhật hóa đơn thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
                LoadDataToDGV(); 
                ResetForm();      
            } else {
                JOptionPane.showMessageDialog(this, "Cập nhật thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // --- SỰ KIỆN XÓA ---
    private void btnxoa_Click() {
        if (MaHoaDonDuocChon.isEmpty() || HoaDonIDDuocChon.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn Hóa đơn cần Xóa.", "Thông Báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (JOptionPane.showConfirmDialog(this, "Bạn có chắc chắn muốn xóa Hóa đơn '" + MaHoaDonDuocChon + "'?", "Xác nhận Xóa", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            String sqlDeleteDetails = "DELETE FROM dbo.tien_dien WHERE [Mã hoá đơn] = " + HoaDonIDDuocChon + "; " +
                                      "DELETE FROM dbo.tien_nuoc WHERE [Mã hoá đơn] = " + HoaDonIDDuocChon + "; " +
                                      "DELETE FROM dbo.tien_dich_vu WHERE [Mã hoá đơn] = " + HoaDonIDDuocChon;
            executeUpdate(sqlDeleteDetails);
            String sqlDeleteHD = "DELETE FROM dbo.hoa_don WHERE ID = " + HoaDonIDDuocChon;

            if (executeUpdate(sqlDeleteHD) > 0) {
                JOptionPane.showMessageDialog(this, "Xóa hóa đơn thành công!", "Thành Công", JOptionPane.INFORMATION_MESSAGE);
                LoadDataToDGV();
                ResetForm();
            } else {
                JOptionPane.showMessageDialog(this, "Xóa hóa đơn thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    // --- SỰ KIỆN TÌM KIẾM ---
    private void btntimkiem_Click() {
        String keyword = txttimkiemphong.getText().trim();
        if (keyword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập mã phòng hoặc mã hóa đơn để tìm kiếm!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            txttimkiemphong.requestFocus(); 
            return;
        }
        String sql = "SELECT hd.ID, hd.[Mã hoá đơn], pt.[Mã phòng], pt.[Loại phòng], hd.[Giá phòng], " +
                 "hd.[Ngày bắt đầu], hd.[Ngày kết thúc], hd.[Ngày thanh toán], hd.[Tổng tiền], hd.[Trạng thái], hd.[Tháng] " +
                 "FROM dbo.hoa_don hd " +
                 "INNER JOIN dbo.phong_tro pt ON hd.[Mã phòng] = pt.[Mã phòng] " +
                 "WHERE hd.[Mã phòng] LIKE N'%" + keyword + "%' OR hd.[Mã hoá đơn] LIKE N'%" + keyword + "%'";
        hienThiBang(sql, dgvhoadon);
    }
 
    private void lammoitoanbo(){
           ResetForm();
           ResetInputChiTiet();
           hoadon_Load();
    }
    
    // --- CLICK BẢNG HÓA ĐƠN ---
    private void dgvhoadon_CellClick() {
        int index = dgvhoadon.getSelectedRow();
        if (index >= 0) {
            HoaDonIDDuocChon = dgvhoadon.getValueAt(index, 0).toString();
            MaHoaDonDuocChon = dgvhoadon.getValueAt(index, 1).toString();
            MaPhongDuocChon = dgvhoadon.getValueAt(index, 2).toString();

            txtmahd.setText(MaHoaDonDuocChon);
            cbomaphong.setSelectedItem(MaPhongDuocChon);
            txtgiaphong.setText(dgvhoadon.getValueAt(index, 4).toString());

            try {
                Object objBD = dgvhoadon.getValueAt(index, 5);
                if(objBD != null) dtpngaybatdau.setDate(sqlDateFormat.parse(objBD.toString()));

                Object objKT = dgvhoadon.getValueAt(index, 6);
                if(objKT != null) dtpngayketthuc.setDate(sqlDateFormat.parse(objKT.toString()));

                Object objTT = dgvhoadon.getValueAt(index, 7);
                if (objTT != null) {
                    dtpngaythanhtoan.setDate(sqlDateFormat.parse(objTT.toString()));
                } else {
                    dtpngaythanhtoan.setDate(null); 
                }
                Object objThang = dgvhoadon.getValueAt(index, 10);
                if (objThang != null) {
                    txtthang.setText(objThang.toString());
                } else {
                    txtthang.setText("");
                }
            } catch (ParseException e) {
                e.printStackTrace();
            }

            if (dgvhoadon.getValueAt(index, 8) != null)
                txttongtien.setText(dgvhoadon.getValueAt(index, 8).toString());
            else 
                txttongtien.setText("");

            if (dgvhoadon.getValueAt(index, 9) != null)
                cbotrangthai.setSelectedItem(dgvhoadon.getValueAt(index, 9).toString());

            LoadChiTiet(HoaDonIDDuocChon);
            ResetInputChiTiet();
        }
    }
    
    private void LoadChiTiet(String hoaDonID) {
        DtTienDien.setRowCount(0);
        DtTienNuoc.setRowCount(0);
        DtTienDichVu.setRowCount(0);

        String sqlTD = "SELECT [Mã phòng], [Chỉ số đầu], [Chỉ số cuối], [Giá điện], " +
                       "([Chỉ số cuối] - [Chỉ số đầu]) AS SoDien, " +
                       "(([Chỉ số cuối] - [Chỉ số đầu]) * [Giá điện]) AS ThanhTien, [Ngày bắt đầu], [Ngày kết thúc] "+
                       "FROM dbo.tien_dien WHERE [Mã hoá đơn] = " + hoaDonID;
        DefaultTableModel dtTD = getDatatable(sqlTD);
        if (dtTD != null) copyModelData(dtTD, DtTienDien);

        String sqlTN = "SELECT [Mã phòng], [Giá tiền], [Ngày bắt đầu], [Ngày kết thúc] " + "FROM dbo.tien_nuoc WHERE [Mã hoá đơn] = " + hoaDonID;
        DefaultTableModel dtTN = getDatatable(sqlTN);
        if (dtTN != null) {
             for (int i = 0; i < dtTN.getRowCount(); i++) {
                DtTienNuoc.addRow(new Object[]{dtTN.getValueAt(i, 0), dtTN.getValueAt(i, 1), null, null});
            }
        }

        String sqlDV = "SELECT [Mã phòng], [Tên dịch vụ], [Giá tiền], [Ngày bắt đầu], [Ngày kết thúc] " + " FROM dbo.tien_dich_vu WHERE [Mã hoá đơn] = " + hoaDonID;
        DefaultTableModel dtDV = getDatatable(sqlDV);
        if (dtDV != null) {
            for (int i = 0; i < dtDV.getRowCount(); i++) {
                DtTienDichVu.addRow(new Object[]{dtDV.getValueAt(i, 0), dtDV.getValueAt(i, 1), dtDV.getValueAt(i, 2), null, null});
            }
        }
    }
    
    private void copyModelData(DefaultTableModel source, DefaultTableModel dest) {
        for (int i = 0; i < source.getRowCount(); i++) {
            Vector<Object> row = new Vector<>();
            for (int j = 0; j < source.getColumnCount(); j++) {
                row.add(source.getValueAt(i, j));
            }
            while(row.size() < dest.getColumnCount()) {
                row.add(null);
            }
            dest.addRow(row);
        }
    }
    
    private void ThemChiTiet(String hoaDonID, String maPhong) {
        String ngayBD = sqlDateFormat.format(dtpngaybatdau.getDate());
        String ngayKT = sqlDateFormat.format(dtpngayketthuc.getDate());

        // 1. Thêm Điện
        for (int i = 0; i < DtTienDien.getRowCount(); i++) {
            String sqlTD = "INSERT INTO dbo.tien_dien " + 
                           "([Mã hoá đơn], [Mã phòng], [Chỉ số đầu], [Chỉ số cuối], [Giá điện], [Ngày bắt đầu], [Ngày kết thúc]) " +
                           "VALUES (" + hoaDonID + ", '" + maPhong + "', " + 
                           DtTienDien.getValueAt(i, 1) + ", " + 
                           DtTienDien.getValueAt(i, 2) + ", " + 
                           DtTienDien.getValueAt(i, 3) + ", '" + 
                           ngayBD + "', '" + ngayKT + "')";
            executeUpdate(sqlTD);
        }

        // 2. Thêm Nước
        for (int i = 0; i < DtTienNuoc.getRowCount(); i++) {
            String sqlTN = "INSERT INTO dbo.tien_nuoc " + 
                           "([Mã hoá đơn], [Mã phòng], [Giá tiền], [Ngày bắt đầu], [Ngày kết thúc]) " +
                           "VALUES (" + hoaDonID + ", '" + maPhong + "', " + 
                           DtTienNuoc.getValueAt(i, 1) + ", '" + 
                           ngayBD + "', '" + ngayKT + "')";
            executeUpdate(sqlTN);
        }

        // 3. Thêm Dịch Vụ
        for (int i = 0; i < DtTienDichVu.getRowCount(); i++) {
            String sqlDV = "INSERT INTO dbo.tien_dich_vu " + 
                           "([Mã hoá đơn], [Mã phòng], [Tên dịch vụ], [Giá tiền], [Ngày bắt đầu], [Ngày kết thúc]) " +
                           "VALUES (" + hoaDonID + ", '" + maPhong + "', N'" + 
                           DtTienDichVu.getValueAt(i, 1) + "', " + 
                           DtTienDichVu.getValueAt(i, 2) + ", '" + 
                           ngayBD + "', '" + ngayKT + "')";
            executeUpdate(sqlDV);
        }
    }
    
    // --- CÁC SỰ KIỆN CHI TIẾT ĐIỆN, NƯỚC, DỊCH VỤ ---
    private void dgvtiendien_CellClick() {
        int index = dgvtiendien.getSelectedRow();
        if (index >= 0) {
            txtchisodau.setText(dgvtiendien.getValueAt(index, 1).toString());
            txtchisocuoi.setText(dgvtiendien.getValueAt(index, 2).toString());
            txtgiadien.setText(dgvtiendien.getValueAt(index, 3).toString());
            try {
                Object objBD = dgvtiendien.getValueAt(index, 6);
                if (objBD != null && !objBD.toString().isEmpty()) dtpdenngaybatdau.setDate(sqlDateFormat.parse(objBD.toString()));
                else dtpdenngaybatdau.setDate(null);
                Object objKT = dgvtiendien.getValueAt(index, 7);
                if (objKT != null && !objKT.toString().isEmpty()) dtpdenngayketthuc.setDate(sqlDateFormat.parse(objKT.toString()));
                else dtpdenngayketthuc.setDate(null);
            } catch (ParseException e) { e.printStackTrace(); }
        }
    }
    
    private void btnaddtiendien_Click() {
        if (txtchisodau.getText().isEmpty() || txtchisocuoi.getText().isEmpty() || txtgiadien.getText().isEmpty() || 
            dtpdenngaybatdau.getDate() == null || dtpdenngayketthuc.getDate() == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin điện.", "Thiếu Dữ Liệu", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            int csd = Integer.parseInt(txtchisodau.getText());
            int csc = Integer.parseInt(txtchisocuoi.getText());
            double giadien = Double.parseDouble(txtgiadien.getText().replace(",", ""));
            if (csc < csd) {
                JOptionPane.showMessageDialog(this, "Chỉ số cuối phải lớn hơn chỉ số đầu.", "Lỗi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (dtpdenngayketthuc.getDate().before(dtpdenngaybatdau.getDate())) {
                 JOptionPane.showMessageDialog(this, "Ngày kết thúc phải sau ngày bắt đầu!", "Lỗi", JOptionPane.WARNING_MESSAGE);
                 return;
            }
            int soDien = csc - csd;
            double thanhTien = soDien * giadien;
            DtTienDien.addRow(new Object[]{
                cbomaphong.getSelectedItem(), csd, csc, giadien, soDien, thanhTien,
                sqlDateFormat.format(dtpdenngaybatdau.getDate()), sqlDateFormat.format(dtpdenngayketthuc.getDate())
            });
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Số liệu không hợp lệ.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void btnremovetiendien_Click() {
        int idx = dgvtiendien.getSelectedRow();
        if (idx >= 0) DtTienDien.removeRow(idx);
    }
    
    private void dgvtiennuoc_CellClick() {
        int index = dgvtiennuoc.getSelectedRow();
        if (index >= 0) {
            txtgiatiennuoc.setText(dgvtiennuoc.getValueAt(index, 1).toString());
            try {
                Object objBD = dgvtiennuoc.getValueAt(index, 2);
                if (objBD != null && !objBD.toString().isEmpty()) dtpnuocngaybatdau.setDate(sqlDateFormat.parse(objBD.toString()));
                else dtpnuocngaybatdau.setDate(null);
                Object objKT = dgvtiennuoc.getValueAt(index, 3);
                if (objKT != null && !objKT.toString().isEmpty()) dtpnuocngayketthuc.setDate(sqlDateFormat.parse(objKT.toString()));
                else dtpnuocngayketthuc.setDate(null);
            } catch (ParseException e) { e.printStackTrace(); }
        }
    }

    private void btnaddtiennuoc_Click() {
        if (txtgiatiennuoc.getText().isEmpty() || dtpnuocngaybatdau.getDate() == null || dtpnuocngayketthuc.getDate() == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin nước.", "Thiếu Dữ Liệu", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
             if (dtpnuocngayketthuc.getDate().before(dtpnuocngaybatdau.getDate())) {
                 JOptionPane.showMessageDialog(this, "Ngày kết thúc phải sau ngày bắt đầu!", "Lỗi", JOptionPane.WARNING_MESSAGE);
                 return;
            }
            double gianuoc = Double.parseDouble(txtgiatiennuoc.getText().replace(",", ""));
            DtTienNuoc.addRow(new Object[]{
                cbomaphong.getSelectedItem(), gianuoc, 
                sqlDateFormat.format(dtpnuocngaybatdau.getDate()), sqlDateFormat.format(dtpnuocngayketthuc.getDate())
            });
        } catch (NumberFormatException e) {
             JOptionPane.showMessageDialog(this, "Giá tiền phải là số.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btnremovetiennuoc_Click() {
        int idx = dgvtiennuoc.getSelectedRow();
        if (idx >= 0) DtTienNuoc.removeRow(idx);
    }
    
    private void dgvtiendichvu_CellClick() {
        int index = dgvtiendichvu.getSelectedRow();
        if (index >= 0) {
            txttendichvu.setText(dgvtiendichvu.getValueAt(index, 1).toString());
            txtgiatiendv.setText(dgvtiendichvu.getValueAt(index, 2).toString());
            try {
                Object objBD = dgvtiendichvu.getValueAt(index, 3);
                if (objBD != null && !objBD.toString().isEmpty()) dtpdvngaybatdau.setDate(sqlDateFormat.parse(objBD.toString()));
                else dtpdvngaybatdau.setDate(null);
                Object objKT = dgvtiendichvu.getValueAt(index, 4);
                if (objKT != null && !objKT.toString().isEmpty()) dtpdvngayketthuc.setDate(sqlDateFormat.parse(objKT.toString()));
                else dtpdvngayketthuc.setDate(null);
            } catch (ParseException e) { e.printStackTrace(); }
        }
    }

    private void btnaddtiendichvu_Click() {
        if (txttendichvu.getText().isEmpty() || txtgiatiendv.getText().isEmpty() || dtpdvngaybatdau.getDate() == null || dtpdvngayketthuc.getDate() == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin dịch vụ.", "Thiếu Dữ Liệu", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
             if (dtpdvngayketthuc.getDate().before(dtpdvngaybatdau.getDate())) {
                 JOptionPane.showMessageDialog(this, "Ngày kết thúc phải sau ngày bắt đầu!", "Lỗi", JOptionPane.WARNING_MESSAGE);
                 return;
            }
            double giadv = Double.parseDouble(txtgiatiendv.getText().replace(",", ""));
            DtTienDichVu.addRow(new Object[]{
                cbomaphong.getSelectedItem(), txttendichvu.getText(), giadv,
                sqlDateFormat.format(dtpdvngaybatdau.getDate()), sqlDateFormat.format(dtpdvngayketthuc.getDate())
            });
            txttendichvu.setText("");
            txtgiatiendv.setText("");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Giá dịch vụ phải là số.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void btnremovetiendichvu_Click() {
        int idx = dgvtiendichvu.getSelectedRow();
        if (idx >= 0) DtTienDichVu.removeRow(idx);
    }

    private void addEvents() {
        btnthem.addActionListener(e -> btnthem_Click());
        btnsus.addActionListener(e -> btnsus_Click());
        btnxoa.addActionListener(e -> btnxoa_Click());
        btnreset.addActionListener(e -> ResetForm());
        button1.addActionListener(e -> lammoitoanbo());
        btntimkiem.addActionListener(e -> btntimkiem_Click());
        
        btnaddtiendien.addActionListener(e -> btnaddtiendien_Click());
        btnremovetiendien.addActionListener(e -> btnremovetiendien_Click());
        btnaddtiennuoc.addActionListener(e -> btnaddtiennuoc_Click());
        btnremovetiennuoc.addActionListener(e -> btnremovetiennuoc_Click());
        btnaddtiendichvu.addActionListener(e -> btnaddtiendichvu_Click());
        btnremovetiendichvu.addActionListener(e -> btnremovetiendichvu_Click());

        dgvhoadon.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { dgvhoadon_CellClick(); }
        });
        dgvtiendien.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { dgvtiendien_CellClick(); }
        });
        dgvtiennuoc.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { dgvtiennuoc_CellClick(); }
        });
        dgvtiendichvu.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { dgvtiendichvu_CellClick(); }
        });
        cbomaphong.addActionListener(e -> cbomaphong_SelectedIndexChanged());
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jCheckBox2 = new javax.swing.JCheckBox();
        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        txtmahd = new javax.swing.JTextField();
        cbomaphong = new javax.swing.JComboBox<>();
        txttongtien = new javax.swing.JTextField();
        dtpngaythanhtoan = new com.toedter.calendar.JDateChooser();
        dtpngayketthuc = new com.toedter.calendar.JDateChooser();
        cbotrangthai = new javax.swing.JComboBox<>();
        jCheckBox1 = new javax.swing.JCheckBox();
        txtgiaphong = new javax.swing.JTextField();
        dtpngaybatdau = new com.toedter.calendar.JDateChooser();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel4 = new javax.swing.JPanel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        txtgiadien = new javax.swing.JTextField();
        txtchisocuoi = new javax.swing.JTextField();
        txtchisodau = new javax.swing.JTextField();
        dtpdenngaybatdau = new com.toedter.calendar.JDateChooser();
        dtpdenngayketthuc = new com.toedter.calendar.JDateChooser();
        btnaddtiendien = new javax.swing.JButton();
        btnremovetiendien = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        dgvtiendien = new javax.swing.JTable();
        jPanel5 = new javax.swing.JPanel();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        txtgiatiennuoc = new javax.swing.JTextField();
        dtpnuocngaybatdau = new com.toedter.calendar.JDateChooser();
        dtpnuocngayketthuc = new com.toedter.calendar.JDateChooser();
        btnaddtiennuoc = new javax.swing.JButton();
        btnremovetiennuoc = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        dgvtiennuoc = new javax.swing.JTable();
        jPanel6 = new javax.swing.JPanel();
        jLabel17 = new javax.swing.JLabel();
        jLabel18 = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        txttendichvu = new javax.swing.JTextField();
        txtgiatiendv = new javax.swing.JTextField();
        dtpdvngaybatdau = new com.toedter.calendar.JDateChooser();
        dtpdvngayketthuc = new com.toedter.calendar.JDateChooser();
        jScrollPane3 = new javax.swing.JScrollPane();
        dgvtiendichvu = new javax.swing.JTable();
        btnaddtiendichvu = new javax.swing.JButton();
        btnremovetiendichvu = new javax.swing.JButton();
        btnthem = new javax.swing.JButton();
        btnsus = new javax.swing.JButton();
        btnxoa = new javax.swing.JButton();
        btnreset = new javax.swing.JButton();
        button1 = new javax.swing.JButton();
        jLabel22 = new javax.swing.JLabel();
        txtthang = new javax.swing.JTextField();
        jLabel23 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jScrollPane4 = new javax.swing.JScrollPane();
        dgvhoadon = new javax.swing.JTable();
        jLabel21 = new javax.swing.JLabel();
        txttimkiemphong = new javax.swing.JTextField();
        btntimkiem = new javax.swing.JButton();

        jCheckBox2.setText("jCheckBox2");

        setBackground(new java.awt.Color(200, 230, 255));

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(204, 204, 204)));

        jLabel1.setText("Mã hóa đơn");

        jLabel2.setText("Giá phòng");

        jLabel3.setText("Tổng tiền");

        jLabel4.setText("Ngày bắt đầu");

        jLabel5.setText("Ngày trả");

        jLabel6.setText("Ngày kết thúc");

        jLabel7.setText("Mã phòng");

        jLabel8.setText("Trạng thái");

        txtmahd.setEditable(false);
        txtmahd.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(178, 173, 173)));

        cbomaphong.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "P101", "P102", "P201", "P202" }));

        txttongtien.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(178, 173, 173)));

        cbotrangthai.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Chưa thanh toán", "Đã thanh toán" }));
        cbotrangthai.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cbotrangthaiActionPerformed(evt);
            }
        });

        jCheckBox1.setText("jCheckBox1");

        txtgiaphong.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(178, 173, 173)));
        txtgiaphong.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtgiaphongActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1)
                            .addComponent(jLabel7))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(cbomaphong, 0, 130, Short.MAX_VALUE)
                            .addComponent(txtmahd)))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel2)
                            .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel4)
                            .addComponent(jLabel6)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jCheckBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 19, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jLabel8))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(txtgiaphong, javax.swing.GroupLayout.DEFAULT_SIZE, 130, Short.MAX_VALUE)
                            .addComponent(txttongtien)
                            .addComponent(cbotrangthai, 0, 130, Short.MAX_VALUE)
                            .addComponent(dtpngaythanhtoan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(dtpngayketthuc, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(dtpngaybatdau, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel1)
                    .addComponent(txtmahd, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(cbomaphong, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtgiaphong, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txttongtien, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel4)
                    .addComponent(dtpngaybatdau, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(dtpngayketthuc, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel6))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(dtpngaythanhtoan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel5)
                        .addComponent(jCheckBox1)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cbotrangthai, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel8))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jTabbedPane1.setBackground(new java.awt.Color(255, 255, 255));
        jTabbedPane1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(204, 204, 204)));

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));

        jLabel9.setText("Ngày kết thúc");

        jLabel10.setText("Chỉ số đầu");

        jLabel11.setText("Ngày bắt đầu");

        jLabel12.setText("Giá tiền");

        jLabel13.setText("Chỉ số cuối");

        txtgiadien.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(178, 173, 173)));

        txtchisocuoi.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(178, 173, 173)));

        txtchisodau.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(178, 173, 173)));

        btnaddtiendien.setText("Thêm");

        btnremovetiendien.setText("Xóa");

        dgvtiendien.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(dgvtiendien);

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(jPanel4Layout.createSequentialGroup()
                                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel10, javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jLabel12, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(29, 29, 29)
                                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(txtgiadien, javax.swing.GroupLayout.DEFAULT_SIZE, 105, Short.MAX_VALUE)
                                    .addComponent(txtchisodau)))
                            .addGroup(jPanel4Layout.createSequentialGroup()
                                .addComponent(jLabel11)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(dtpdenngaybatdau, javax.swing.GroupLayout.DEFAULT_SIZE, 107, Short.MAX_VALUE)))
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(jPanel4Layout.createSequentialGroup()
                                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel4Layout.createSequentialGroup()
                                        .addGap(18, 18, 18)
                                        .addComponent(jLabel13))
                                    .addGroup(jPanel4Layout.createSequentialGroup()
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(jLabel9)))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(dtpdenngayketthuc, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtchisocuoi, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(jPanel4Layout.createSequentialGroup()
                                .addGap(47, 47, 47)
                                .addComponent(btnaddtiendien, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(btnremovetiendien, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addContainerGap(15, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel10)
                    .addComponent(txtchisodau, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel13)
                    .addComponent(txtchisocuoi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel12)
                        .addComponent(txtgiadien, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel9))
                    .addComponent(dtpdenngayketthuc, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btnaddtiendien, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnremovetiendien, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel11)
                            .addComponent(dtpdenngaybatdau, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 107, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Tiền điện", jPanel4);

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));

        jLabel14.setText("Giá nước");

        jLabel15.setText("Ngày bắt đầu");

        jLabel16.setText("Ngày kết thúc");

        txtgiatiennuoc.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(178, 173, 173)));

        btnaddtiennuoc.setText("Thêm");

        btnremovetiennuoc.setText("Xóa");

        dgvtiennuoc.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane2.setViewportView(dgvtiennuoc);

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(jPanel5Layout.createSequentialGroup()
                                .addComponent(jLabel14)
                                .addGap(32, 32, 32)
                                .addComponent(txtgiatiennuoc, javax.swing.GroupLayout.PREFERRED_SIZE, 103, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel5Layout.createSequentialGroup()
                                .addComponent(jLabel15)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(dtpnuocngaybatdau, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                                .addComponent(jLabel16)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(dtpnuocngayketthuc, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                                .addComponent(btnaddtiennuoc, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(btnremovetiennuoc, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addContainerGap(17, Short.MAX_VALUE))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel14)
                        .addComponent(jLabel16)
                        .addComponent(txtgiatiennuoc, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(dtpnuocngayketthuc, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel15)
                    .addComponent(dtpnuocngaybatdau, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btnremovetiennuoc)
                        .addComponent(btnaddtiennuoc, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Tiền nước", jPanel5);

        jPanel6.setBackground(new java.awt.Color(255, 255, 255));

        jLabel17.setText("Tên dịch vụ");

        jLabel18.setText("Giá tiền");

        jLabel19.setText("Ngày kết thúc");

        jLabel20.setText("Ngày bắt đầu");

        txttendichvu.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(178, 173, 173)));

        txtgiatiendv.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(178, 173, 173)));

        dgvtiendichvu.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        dgvtiendichvu.setGridColor(new java.awt.Color(242, 242, 242));
        dgvtiendichvu.setSelectionBackground(new java.awt.Color(242, 242, 242));
        jScrollPane3.setViewportView(dgvtiendichvu);

        btnaddtiendichvu.setText("Thêm");

        btnremovetiendichvu.setText("Xóa");

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel6Layout.createSequentialGroup()
                                .addGap(15, 15, 15)
                                .addComponent(jLabel18))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup()
                                .addContainerGap(19, Short.MAX_VALUE)
                                .addComponent(jLabel17)))
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel6Layout.createSequentialGroup()
                                .addGap(1, 1, 1)
                                .addComponent(txtgiatiendv, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(txttendichvu, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel19, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel20, javax.swing.GroupLayout.Alignment.TRAILING))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(dtpdvngaybatdau, javax.swing.GroupLayout.DEFAULT_SIZE, 105, Short.MAX_VALUE)
                            .addComponent(dtpdvngayketthuc, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnaddtiendichvu, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnremovetiendichvu, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(19, 19, 19))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel17)
                        .addComponent(jLabel20)
                        .addComponent(txttendichvu, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(dtpdvngaybatdau, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(txtgiatiendv, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel18)
                        .addComponent(jLabel19))
                    .addComponent(dtpdvngayketthuc, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnremovetiendichvu)
                    .addComponent(btnaddtiendichvu, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        jTabbedPane1.addTab("Tiền dịch vụ", jPanel6);

        btnthem.setBackground(new java.awt.Color(245, 242, 242));
        btnthem.setFont(new java.awt.Font("Times New Roman", 0, 14)); // NOI18N
        btnthem.setForeground(new java.awt.Color(0, 102, 204));
        btnthem.setText("Tạo hóa đơn");
        btnthem.setName("btnthem"); // NOI18N

        btnsus.setBackground(new java.awt.Color(245, 242, 242));
        btnsus.setFont(new java.awt.Font("Times New Roman", 0, 14)); // NOI18N
        btnsus.setForeground(new java.awt.Color(0, 102, 204));
        btnsus.setText("Sửa hóa đơn");
        btnsus.setName("btnsus"); // NOI18N

        btnxoa.setBackground(new java.awt.Color(245, 242, 242));
        btnxoa.setFont(new java.awt.Font("Times New Roman", 0, 14)); // NOI18N
        btnxoa.setForeground(new java.awt.Color(0, 102, 204));
        btnxoa.setText("Xóa hóa đơn");
        btnxoa.setName("btnxoa"); // NOI18N
        btnxoa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnxoaActionPerformed(evt);
            }
        });

        btnreset.setBackground(new java.awt.Color(245, 242, 242));
        btnreset.setFont(new java.awt.Font("Times New Roman", 0, 14)); // NOI18N
        btnreset.setForeground(new java.awt.Color(0, 102, 204));
        btnreset.setText("Reset");
        btnreset.setName("btnreset"); // NOI18N

        button1.setBackground(new java.awt.Color(245, 242, 242));
        button1.setFont(new java.awt.Font("Times New Roman", 0, 14)); // NOI18N
        button1.setForeground(new java.awt.Color(0, 102, 204));
        button1.setText("Trở về");
        button1.setName("button1"); // NOI18N

        jLabel22.setFont(new java.awt.Font("Times New Roman", 1, 20)); // NOI18N
        jLabel22.setText("Nhập thông tin");

        jLabel23.setText("Tháng");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel22)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel23)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtthang))
                    .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 416, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btnthem, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnreset, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnxoa, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnsus, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(button1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel22)
                            .addComponent(jLabel23)
                            .addComponent(txtthang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 255, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(btnthem)
                        .addGap(18, 18, 18)
                        .addComponent(btnsus)
                        .addGap(18, 18, 18)
                        .addComponent(btnxoa)
                        .addGap(18, 18, 18)
                        .addComponent(btnreset)
                        .addGap(18, 18, 18)
                        .addComponent(button1)))
                .addGap(0, 0, Short.MAX_VALUE))
        );

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));

        dgvhoadon.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Hóa đơn", "Mã hóa đơn", "Phòng", "Loại phòng"
            }
        ));
        dgvhoadon.setSelectionBackground(new java.awt.Color(255, 255, 255));
        dgvhoadon.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_INTERVAL_SELECTION);
        dgvhoadon.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        jScrollPane4.setViewportView(dgvhoadon);

        jLabel21.setFont(new java.awt.Font("Times New Roman", 1, 20)); // NOI18N
        jLabel21.setText("Bảng thông tin hóa đơn");

        txttimkiemphong.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(178, 173, 173)));
        txttimkiemphong.setName("txttimkiemphong"); // NOI18N

        btntimkiem.setBackground(new java.awt.Color(245, 242, 242));
        btntimkiem.setFont(new java.awt.Font("Times New Roman", 0, 14)); // NOI18N
        btntimkiem.setForeground(new java.awt.Color(0, 102, 204));
        btntimkiem.setText("Tìm kiếm");
        btntimkiem.setName("btntimkiem"); // NOI18N
        btntimkiem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btntimkiemActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jScrollPane4)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel21)
                        .addGap(294, 294, 294)
                        .addComponent(txttimkiemphong, javax.swing.GroupLayout.PREFERRED_SIZE, 214, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btntimkiem)))
                .addGap(20, 20, 20))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel21)
                    .addComponent(txttimkiemphong)
                    .addComponent(btntimkiem, javax.swing.GroupLayout.DEFAULT_SIZE, 28, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 219, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(14, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(26, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
    }// </editor-fold>//GEN-END:initComponents

    private void cbotrangthaiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbotrangthaiActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cbotrangthaiActionPerformed

    private void txtgiaphongActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtgiaphongActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtgiaphongActionPerformed

    private void btnxoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnxoaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnxoaActionPerformed

    private void btntimkiemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btntimkiemActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btntimkiemActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnaddtiendichvu;
    private javax.swing.JButton btnaddtiendien;
    private javax.swing.JButton btnaddtiennuoc;
    private javax.swing.JButton btnremovetiendichvu;
    private javax.swing.JButton btnremovetiendien;
    private javax.swing.JButton btnremovetiennuoc;
    private javax.swing.JButton btnreset;
    private javax.swing.JButton btnsus;
    private javax.swing.JButton btnthem;
    private javax.swing.JButton btntimkiem;
    private javax.swing.JButton btnxoa;
    private javax.swing.JButton button1;
    private javax.swing.JComboBox<String> cbomaphong;
    private javax.swing.JComboBox<String> cbotrangthai;
    private javax.swing.JTable dgvhoadon;
    private javax.swing.JTable dgvtiendichvu;
    private javax.swing.JTable dgvtiendien;
    private javax.swing.JTable dgvtiennuoc;
    private com.toedter.calendar.JDateChooser dtpdenngaybatdau;
    private com.toedter.calendar.JDateChooser dtpdenngayketthuc;
    private com.toedter.calendar.JDateChooser dtpdvngaybatdau;
    private com.toedter.calendar.JDateChooser dtpdvngayketthuc;
    private com.toedter.calendar.JDateChooser dtpngaybatdau;
    private com.toedter.calendar.JDateChooser dtpngayketthuc;
    private com.toedter.calendar.JDateChooser dtpngaythanhtoan;
    private com.toedter.calendar.JDateChooser dtpnuocngaybatdau;
    private com.toedter.calendar.JDateChooser dtpnuocngayketthuc;
    private javax.swing.JCheckBox jCheckBox1;
    private javax.swing.JCheckBox jCheckBox2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JTextField txtchisocuoi;
    private javax.swing.JTextField txtchisodau;
    private javax.swing.JTextField txtgiadien;
    private javax.swing.JTextField txtgiaphong;
    private javax.swing.JTextField txtgiatiendv;
    private javax.swing.JTextField txtgiatiennuoc;
    private javax.swing.JTextField txtmahd;
    private javax.swing.JTextField txttendichvu;
    private javax.swing.JTextField txtthang;
    private javax.swing.JTextField txttimkiemphong;
    private javax.swing.JTextField txttongtien;
    // End of variables declaration//GEN-END:variables
}
