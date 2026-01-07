# Hướng dẫn thiết kế GUI với mô hình 3 lớp

## Tổng quan kiến trúc

```
┌─────────────────────────────────────────┐
│         GUI Layer (Presentation)        │
│  Overview, Admin_login, Customer_*      │
└─────────────────┬───────────────────────┘
                  │
┌─────────────────▼───────────────────────┐
│      Service Layer (Business Logic)     │
│  AuthenticationService                  │
│  PhongTroService                        │
│  KhachThueService                       │
│  HoaDonService                          │
└─────────────────┬───────────────────────┘
                  │
┌─────────────────▼───────────────────────┐
│    DAO Layer (Data Access)              │
│  PhongTroDAO, KhachThueDAO              │
│  TaiKhoanDAO, HoaDonDAO                 │
└─────────────────┬───────────────────────┘
                  │
┌─────────────────▼───────────────────────┐
│      Database (SQL Server)              │
│      QLphongtro                         │
└─────────────────────────────────────────┘
```

## 1. Overview.java - Trang đăng nhập ban đầu

**Chức năng**: Hiển thị 2 nút chọn: CHỦ TRỌ hoặc QUẢN TRỊ VIÊN

**Cấu trúc**:
```java
public class Overview extends javax.swing.JFrame {
    public Overview() {
        initComponents();
    }
    
    // Action Listeners:
    // - jButton1 (CHỦ TRỌ) -> mở Customer_Login
    // - jButton2 (QUẢN TRỊ VIÊN) -> mở Admin_login
}
```

---

## 2. Admin_login.java - Đăng nhập Admin

**Chức năng**: Xác thực người dùng là admin

**GUI Components**:
- `txbUsername`: JTextField nhập tên đăng nhập
- `txbPassWord`: JPasswordField nhập mật khẩu
- `checkboxHienthi`: JCheckBox hiển thị/ẩn mật khẩu
- `btnLogin`: JButton đăng nhập
- `btnExit`: JButton thoát

**Integration với 3-tier**:
```java
private Services.AuthenticationService authService;

public Admin_login() {
    initComponents();
    authService = new Services.AuthenticationService();
}

private void btnLoginActionPerformed(java.awt.event.ActionEvent evt) {
    String username = txbUsername.getText().trim();
    String password = new String(txbPassWord.getPassword());
    
    if (username.isEmpty() || password.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin");
        return;
    }
    
    try {
        // Gọi Service Layer
        TaiKhoan account = authService.login(username, password);
        
        if (account != null && authService.isAdmin()) {
            // Đăng nhập thành công, mở Dashboard
            AdminDashboard dashboard = new AdminDashboard(account);
            dashboard.setVisible(true);
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Tài khoản không phải admin hoặc sai mật khẩu");
        }
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage());
    }
}

private void checkboxHienthiStateChanged(javax.swing.event.ChangeEvent evt) {
    if (checkboxHienthi.isSelected()) {
        txbPassWord.setEchoChar('\0'); // Hiển thị
    } else {
        txbPassWord.setEchoChar('•'); // Ẩn
    }
}
```

---

## 3. Customer_Login.java - Đăng nhập Khách hàng

**Chức năng**: Xác thực người dùng là khách thuê

**GUI Components**:
- `jTextField4`: Tên đăng nhập
- `jTextField3`: Mật khẩu
- `jCheckBox1`: Hiển thị mật khẩu
- `jButton1`: Đăng nhập
- `jButton2`: Thoát
- `jLabel5`: Link đăng ký (clickable)

**Integration với 3-tier**:
```java
private Services.AuthenticationService authService;

public Customer_Login() {
    initComponents();
    authService = new Services.AuthenticationService();
}

private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {
    String username = jTextField4.getText().trim();
    String password = jTextField3.getText();
    
    if (username.isEmpty() || password.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin");
        return;
    }
    
    try {
        TaiKhoan account = authService.login(username, password);
        
        if (account != null && authService.isCustomer()) {
            Customer_Dashboard dashboard = new Customer_Dashboard(account);
            dashboard.setVisible(true);
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Sai tên đăng nhập hoặc mật khẩu");
        }
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage());
    }
}

private void jLabel5MouseClicked(java.awt.event.MouseEvent evt) {
    Customer_Signup signupFrame = new Customer_Signup();
    signupFrame.setVisible(true);
    this.dispose();
}
```

---

## 4. Customer_Signup.java - Đăng ký tài khoản

**Chức năng**: Tạo tài khoản khách hàng mới

**GUI Components**:
- Các trường nhập: Họ tên, Email, Điện thoại, CCCD, Nghề nghiệp
- Tên đăng nhập, Mật khẩu, Xác nhận mật khẩu
- Nút: Đăng ký, Hủy

**Integration với 3-tier**:
```java
private Services.AuthenticationService authService;
private Services.KhachThueService khachThueService;

public Customer_Signup() {
    initComponents();
    authService = new Services.AuthenticationService();
    khachThueService = new Services.KhachThueService();
}

private void btnSignupActionPerformed(java.awt.event.ActionEvent evt) {
    // Lấy dữ liệu từ form
    String hoTen = jTextField_name.getText().trim();
    String username = jTextField_username.getText().trim();
    String password = new String(jPasswordField_pass.getPassword());
    String confirmPass = new String(jPasswordField_confirm.getPassword());
    String email = jTextField_email.getText().trim();
    String dienThoai = jTextField_phone.getText().trim();
    
    // Validate
    if (hoTen.isEmpty() || username.isEmpty() || password.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin");
        return;
    }
    
    if (!password.equals(confirmPass)) {
        JOptionPane.showMessageDialog(this, "Mật khẩu không khớp");
        return;
    }
    
    try {
        // Kiểm tra username đã tồn tại
        if (authService.usernameExists(username)) {
            JOptionPane.showMessageDialog(this, "Tên đăng nhập đã tồn tại");
            return;
        }
        
        // Tạo đối tượng KhachThue
        Models.KhachThue khachThue = new Models.KhachThue();
        khachThue.setHoTen(hoTen);
        khachThue.setEmail(email);
        khachThue.setDienThoai(dienThoai);
        
        // Gọi Service để đăng ký
        authService.register(username, password, khachThue);
        
        JOptionPane.showMessageDialog(this, "Đăng ký thành công! Vui lòng đăng nhập");
        Customer_Login loginFrame = new Customer_Login();
        loginFrame.setVisible(true);
        this.dispose();
        
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage());
    }
}
```

---

## 5. Customer_Dashboard.java - Dashboard khách hàng

**Chức năng**: Hiển thị thông tin phòng, hóa đơn, thông tin cá nhân

**GUI Components**:
- Bảng hiển thị danh sách phòng trống
- Bảng hiển thị hóa đơn chưa thanh toán
- Nút: Thuê phòng, Xem chi tiết, Thanh toán
- Menu: Thông tin cá nhân, Đổi mật khẩu, Đăng xuất

**Integration với 3-tier**:
```java
private Models.TaiKhoan currentAccount;
private Services.PhongTroService phongTroService;
private Services.HoaDonService hoaDonService;
private Services.KhachThueService khachThueService;

public Customer_Dashboard(Models.TaiKhoan account) {
    initComponents();
    this.currentAccount = account;
    phongTroService = new Services.PhongTroService();
    hoaDonService = new Services.HoaDonService();
    khachThueService = new Services.KhachThueService();
    
    loadAvailableRooms();
    loadPendingInvoices();
}

private void loadAvailableRooms() {
    try {
        List<Models.PhongTro> rooms = phongTroService.getAvailableRooms();
        // Populate jTable_rooms with data
        DefaultTableModel model = (DefaultTableModel) jTable_rooms.getModel();
        model.setRowCount(0);
        
        for (Models.PhongTro room : rooms) {
            model.addRow(new Object[]{
                room.getMaPhong(),
                room.getLoaiPhong(),
                room.getDienTich(),
                room.getGiaPhong(),
                room.getTienNghi()
            });
        }
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Lỗi tải danh sách phòng: " + e.getMessage());
    }
}

private void loadPendingInvoices() {
    try {
        // Lấy thông tin khách thuê
        Models.KhachThue khachThue = khachThueService.getTenantById(currentAccount.getMaKhachThue());
        
        // Lấy hóa đơn chưa thanh toán
        List<Models.HoaDon> invoices = hoaDonService.getInvoicesByRoom(khachThue.getMaPhong());
        
        DefaultTableModel model = (DefaultTableModel) jTable_invoices.getModel();
        model.setRowCount(0);
        
        for (Models.HoaDon invoice : invoices) {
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
        JOptionPane.showMessageDialog(this, "Lỗi tải hóa đơn: " + e.getMessage());
    }
}

private void btnRentActionPerformed(java.awt.event.ActionEvent evt) {
    int selectedRow = jTable_rooms.getSelectedRow();
    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(this, "Vui lòng chọn một phòng");
        return;
    }
    
    String maPhong = (String) jTable_rooms.getValueAt(selectedRow, 0);
    // Mở dialog để tạo hợp đồng
}

private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {
    int result = JOptionPane.showConfirmDialog(this, "Bạn chắc chắn muốn đăng xuất?", 
                                               "Xác nhận", JOptionPane.YES_NO_OPTION);
    if (result == JOptionPane.YES_OPTION) {
        Overview overview = new Overview();
        overview.setVisible(true);
        this.dispose();
    }
}
```

---

## 6. Admin_Dashboard.java - Dashboard quản trị viên

**Chức năng**: Quản lý phòng, khách thuê, hóa đơn, người dùng

**GUI Components**:
- Tabs: Quản lý phòng, Quản lý khách thuê, Quản lý hóa đơn, Quản lý người dùng
- Các bảng hiển thị dữ liệu
- Buttons: Thêm, Sửa, Xóa, Tìm kiếm

**Integration với 3-tier**:
```java
private Models.TaiKhoan adminAccount;
private Services.PhongTroService phongTroService;
private Services.KhachThueService khachThueService;
private Services.HoaDonService hoaDonService;

public Admin_Dashboard(Models.TaiKhoan account) {
    initComponents();
    this.adminAccount = account;
    phongTroService = new Services.PhongTroService();
    khachThueService = new Services.KhachThueService();
    hoaDonService = new Services.HoaDonService();
    
    loadAllRooms();
    loadAllTenants();
    loadAllInvoices();
}

private void loadAllRooms() {
    try {
        List<Models.PhongTro> rooms = phongTroService.getAllRooms();
        DefaultTableModel model = (DefaultTableModel) jTable_rooms.getModel();
        model.setRowCount(0);
        
        for (Models.PhongTro room : rooms) {
            model.addRow(new Object[]{
                room.getMaPhong(),
                room.getLoaiPhong(),
                room.getDienTich(),
                room.getGiaPhong(),
                room.getTrangThai()
            });
        }
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage());
    }
}

private void btnAddRoomActionPerformed(java.awt.event.ActionEvent evt) {
    Models.PhongTro newRoom = new Models.PhongTro();
    // Collect data from form
    newRoom.setMaPhong(jTextField_roomId.getText());
    newRoom.setLoaiPhong(jComboBox_type.getSelectedItem().toString());
    newRoom.setGiaPhong(Double.parseDouble(jTextField_price.getText()));
    
    try {
        phongTroService.addRoom(newRoom);
        JOptionPane.showMessageDialog(this, "Thêm phòng thành công");
        loadAllRooms();
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage());
    }
}
```

---

## 7. Customer_Thongtindangky.java - Thông tin đăng ký

**Chức năng**: Xem và cập nhật thông tin cá nhân

**Integration**:
```java
private Models.TaiKhoan currentAccount;
private Services.KhachThueService khachThueService;

public Customer_Thongtindangky(Models.TaiKhoan account) {
    initComponents();
    this.currentAccount = account;
    khachThueService = new Services.KhachThueService();
    loadUserInfo();
}

private void loadUserInfo() {
    try {
        Models.KhachThue khachThue = khachThueService.getTenantById(currentAccount.getMaKhachThue());
        jTextField_name.setText(khachThue.getHoTen());
        jTextField_email.setText(khachThue.getEmail());
        jTextField_phone.setText(khachThue.getDienThoai());
        jTextField_cccd.setText(khachThue.getCccd());
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage());
    }
}

private void btnUpdateActionPerformed(java.awt.event.ActionEvent evt) {
    try {
        Models.KhachThue khachThue = khachThueService.getTenantById(currentAccount.getMaKhachThue());
        khachThue.setHoTen(jTextField_name.getText());
        khachThue.setEmail(jTextField_email.getText());
        khachThue.setDienThoai(jTextField_phone.getText());
        
        khachThueService.updateTenant(khachThue);
        JOptionPane.showMessageDialog(this, "Cập nhật thông tin thành công");
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage());
    }
}
```

---

## Các quy tắc thiết kế

### 1. Nhập liệu & Validate
- Luôn trim() dữ liệu nhập
- Kiểm tra rỗng trước khi submit
- Hiển thị thông báo lỗi rõ ràng

### 2. Exception Handling
```java
try {
    // Gọi Service
} catch (SQLException e) {
    JOptionPane.showMessageDialog(this, "Lỗi cơ sở dữ liệu: " + e.getMessage());
} catch (Exception e) {
    JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage());
}
```

### 3. Cập nhật UI
```java
// Sau khi thành công
loadData(); // Tải lại dữ liệu
jTable.repaint(); // Vẽ lại bảng
```

### 4. Navigation
```java
// Mở frame mới
FrameClass newFrame = new FrameClass(data);
newFrame.setVisible(true);

// Đóng frame hiện tại
this.dispose();
```

### 5. Imports cần thiết
```java
import Services.*;
import Models.*;
import DAO.*;
import javax.swing.*;
import java.util.List;
```

---

## Workflow ví dụ: Đăng nhập

```
1. Overview.java (Chọn Admin hoặc Customer)
   ↓
2. Admin_login.java / Customer_Login.java (Nhập username/password)
   ↓
3. Service: AuthenticationService.login(username, password)
   ↓
4. DAO: TaiKhoanDAO.login(username, password)
   ↓
5. Database Query → trả về TaiKhoan object
   ↓
6. Kiểm tra role (isAdmin / isCustomer)
   ↓
7. Mở Dashboard tương ứng
```

---

## Chỉnh sửa cần thiết cho từng file

| File | Thay đổi |
|------|----------|
| Overview.java | Thêm action listeners cho 2 nút |
| Admin_login.java | Thêm AuthenticationService, validate logic |
| Customer_Login.java | Thêm AuthenticationService, link signup |
| Customer_Signup.java | Thêm KhachThueService, validation |
| Customer_Dashboard.java | Thêm PhongTroService, HoaDonService, load data |
| Customer_Thongtindangky.java | Thêm KhachThueService, update user info |

---

Bạn muốn mình bắt đầu cập nhật từ file nào trước?
