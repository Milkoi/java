# 📊 Tóm tắt Thiết kế GUI 3-Tier

## 📁 Các file tài liệu đã tạo

1. **GUI_3TIER_DESIGN.md** - Hướng dẫn chi tiết thiết kế toàn bộ GUI
2. **GUI_IMPLEMENTATION_CHECKLIST.md** - Danh sách kiểm tra implementation
3. **GUI_TEMPLATE.java** - Template code cho GUI integration
4. **QUICK_REFERENCE.md** - Quick reference & cheat sheet

---

## 🎯 Tóm tắt từng File

### 📌 Overview.java
- **Chức năng**: Trang chủ, chọn CHỦ TRỌ hoặc QUẢN TRỊ VIÊN
- **Thay đổi cần thiết**: Thêm action listeners cho 2 button
- **Lệnh compile**: `javac -d "build\classes" -source 25 -target 25 -cp "lib\..." src\GUI\Overview.java`

---

### 🔐 Admin_login.java
**GUI Components**:
- `txbUsername`: Tên đăng nhập
- `txbPassWord`: Mật khẩu  
- `checkboxHienthi`: Hiển thị/ẩn mật khẩu
- `btnLogin`: Đăng nhập
- `btnExit`: Thoát

**Integration 3-tier**:
```java
private AuthenticationService authService;

// Trong btnLoginActionPerformed():
TaiKhoan account = authService.login(username, password);
if (account != null && authService.isAdmin()) {
    new AdminDashboard(account).setVisible(true);
    this.dispose();
}
```

**Flow**: 
```
Admin_login → AuthenticationService.login() 
→ TaiKhoanDAO → Database 
→ Mở AdminDashboard
```

---

### 🔐 Customer_Login.java
**GUI Components**:
- `jTextField4`: Tên đăng nhập
- `jTextField3`: Mật khẩu
- `jCheckBox1`: Hiển thị mật khẩu
- `jButton1`: Đăng nhập
- `jLabel5`: Link "Đăng ký ngay" (clickable)

**Integration 3-tier**:
```java
private AuthenticationService authService;

// Trong jButton1ActionPerformed():
TaiKhoan account = authService.login(username, password);
if (account != null && authService.isCustomer()) {
    new Customer_Dashboard(account).setVisible(true);
    this.dispose();
}

// Trong jLabel5MouseClicked():
new Customer_Signup().setVisible(true);
this.dispose();
```

---

### ✍️ Customer_Signup.java
**GUI Components**:
- Trường nhập: Họ tên, Email, Điện thoại, CCCD, v.v.
- `jTextField_username`: Tên đăng nhập
- `jPasswordField_pass`: Mật khẩu
- `jPasswordField_confirm`: Xác nhận mật khẩu
- `btnSignup`: Đăng ký

**Integration 3-tier**:
```java
private AuthenticationService authService;
private KhachThueService khachThueService;

// Trong btnSignupActionPerformed():
if (authService.usernameExists(username)) {
    showError("Username đã tồn tại");
    return;
}

KhachThue khachThue = new KhachThue();
khachThue.setHoTen(hoTen);
khachThue.setEmail(email);

authService.register(username, password, khachThue);
new Customer_Login().setVisible(true);
this.dispose();
```

---

### 📊 Customer_Dashboard.java
**Chức năng**: Xem phòng trống, hóa đơn, thông tin cá nhân

**GUI Components**:
- `jTable_rooms`: Bảng danh sách phòng trống
- `jTable_invoices`: Bảng hóa đơn chưa thanh toán
- `btnRent`: Thuê phòng
- `btnPay`: Thanh toán
- Menu: Thông tin cá nhân, Đổi mật khẩu, Đăng xuất

**Integration 3-tier**:
```java
private TaiKhoan currentAccount;
private PhongTroService phongTroService;
private HoaDonService hoaDonService;

public Customer_Dashboard(TaiKhoan account) {
    initComponents();
    this.currentAccount = account;
    phongTroService = new PhongTroService();
    hoaDonService = new HoaDonService();
    loadAvailableRooms();
    loadPendingInvoices();
}

private void loadAvailableRooms() {
    List<PhongTro> rooms = phongTroService.getAvailableRooms();
    // Populate jTable_rooms
}

private void loadPendingInvoices() {
    List<HoaDon> invoices = hoaDonService
        .getInvoicesByRoom(currentAccount.getMaKhachThue());
    // Populate jTable_invoices
}
```

---

### ⚙️ Admin_Dashboard.java
**Chức năng**: Quản lý phòng, khách thuê, hóa đơn, người dùng

**GUI Components** (Tabs):
- **Tab 1 - Quản lý Phòng**: Bảng + buttons Thêm/Sửa/Xóa
- **Tab 2 - Quản lý Khách Thuê**: Bảng + CRUD
- **Tab 3 - Quản lý Hóa Đơn**: Bảng + Tạo/Thanh toán
- **Tab 4 - Quản lý Người dùng**: Xem danh sách tài khoản

**Integration 3-tier**:
```java
private PhongTroService phongTroService;
private KhachThueService khachThueService;
private HoaDonService hoaDonService;

private void loadAllRooms() {
    List<PhongTro> rooms = phongTroService.getAllRooms();
    // Populate jTable_rooms
}

private void btnAddRoomActionPerformed(...) {
    PhongTro room = new PhongTro();
    room.setMaPhong(jTextField_roomId.getText());
    phongTroService.addRoom(room);
    loadAllRooms(); // Reload
}

private void btnDeleteRoomActionPerformed(...) {
    if (confirm("Xóa?")) {
        phongTroService.deleteRoom(selectedRoomId);
        loadAllRooms(); // Reload
    }
}
```

---

### 👤 Customer_Thongtindangky.java
**Chức năng**: Xem & cập nhật thông tin cá nhân

**GUI Components**:
- `jTextField_name`: Họ tên
- `jTextField_email`: Email
- `jTextField_phone`: Điện thoại
- `jTextField_cccd`: CCCD
- `btnUpdate`: Cập nhật

**Integration 3-tier**:
```java
private KhachThueService khachThueService;

private void loadUserInfo() {
    KhachThue tenant = khachThueService
        .getTenantById(currentAccount.getMaKhachThue());
    jTextField_name.setText(tenant.getHoTen());
    jTextField_email.setText(tenant.getEmail());
}

private void btnUpdateActionPerformed(...) {
    tenant.setHoTen(jTextField_name.getText());
    tenant.setEmail(jTextField_email.getText());
    khachThueService.updateTenant(tenant);
    showSuccess("Cập nhật thành công");
}
```

---

## 🔄 Tương tác giữa các Form

```
┌─────────────┐
│  Overview   │  
│ (Chọn role) │  
└──────┬──────┘
       │
       ├─────────────────────┬──────────────────────┐
       │                     │                      │
   ┌───▼─────┐          ┌────▼────┐           ┌────▼────┐
   │  Admin  │          │Customer │           │Customer │
   │  Login  │          │ Login   │           │ Signup  │
   └───┬─────┘          └────┬────┘           └────┬────┘
       │                     │                     │
       │ ✓                   │ ✓                   │ ✓
       │                     │                     │
       ▼                     ▼                     ▼
   ┌─────────────┐      ┌────────────────┐    (register)
   │Admin        │      │Customer        │        │
   │Dashboard    │      │Dashboard       │        │
   │- Quản lý    │      │- Xem phòng     │        │
   │  phòng      │      │- Xem hóa đơn   │        │
   │- Quản lý    │      │- Thông tin     │        │
   │  khách      │      │  cá nhân       │        │
   │- Quản lý    │      │- Đăng xuất     │        │
   │  hóa đơn    │      │                │        │
   └─────────────┘      └────────────────┘        │
                                                  │
         ┌─────────────────────────────────────────┘
         │
         ▼
    ┌────────────────────┐
    │Customer_Signup     │
    │(Khi click "Đăng ký")
    └────────────────────┘
```

---

## 🛠️ Implementation Strategy

### Phase 1: Authentication (Tuần 1)
1. ✅ Overview.java (button listeners)
2. ✅ Admin_login.java (AuthenticationService)
3. ✅ Customer_Login.java (AuthenticationService)
4. ✅ Customer_Signup.java (Register flow)

### Phase 2: Customer Dashboard (Tuần 2)
5. ✅ Customer_Dashboard.java (PhongTroService, HoaDonService)
6. ✅ Customer_Thongtindangky.java (KhachThueService)

### Phase 3: Admin Dashboard (Tuần 3)
7. ✅ Admin_Dashboard.java (All Services, CRUD)

---

## 📝 Công thức chung

Mỗi GUI file cần:

1. **Imports**
```java
import Services.*;
import Models.*;
import javax.swing.*;
```

2. **Khai báo Services**
```java
private AuthenticationService authService;
private PhongTroService phongTroService;
// ... etc
```

3. **Khởi tạo trong Constructor**
```java
public ClassName(TaiKhoan account) {
    initComponents();
    this.currentAccount = account;
    authService = new AuthenticationService();
    // ... etc
}
```

4. **Tải dữ liệu nếu cần**
```java
private void loadData() {
    try {
        // Gọi service
        List<...> data = service.getAll...();
        // Populate table
    } catch (Exception e) {
        showError("Lỗi: " + e.getMessage());
    }
}
```

5. **Handle events**
```java
private void btnActionPerformed(...) {
    try {
        // Validate input
        // Gọi service
        // Reload data nếu cần
        // Show success message
    } catch (Exception e) {
        showError("Lỗi: " + e.getMessage());
    }
}
```

---

## ✅ Validation Rules

| Field | Rule |
|-------|------|
| Username | >= 6 ký tự, không trống |
| Password | >= 6 ký tự, không trống |
| Email | Có @ và domain |
| Phone | 10 ký tự, chỉ số |
| CCCD | 12 ký tự, chỉ số |
| Room Price | > 0 |
| Area | > 0 |

---

## 🚀 Testing Checklist

- [ ] Admin đăng nhập thành công
- [ ] Customer đăng nhập thành công
- [ ] Customer đăng ký tài khoản mới
- [ ] Xem danh sách phòng trống
- [ ] Xem hóa đơn chưa thanh toán
- [ ] Cập nhật thông tin cá nhân
- [ ] Đổi mật khẩu
- [ ] Đăng xuất
- [ ] Admin thêm/sửa/xóa phòng
- [ ] Admin tạo hóa đơn
- [ ] Admin xem danh sách khách

---

**Tài liệu này hướng dẫn chi tiết cách thiết kế toàn bộ GUI theo mô hình 3-tier!**
