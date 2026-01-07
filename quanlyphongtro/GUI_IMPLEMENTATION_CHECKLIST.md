# Danh sách kiểm tra triển khai GUI 3-tier

## 1. Overview.java ✓
- [x] Đã fix null Color bug
- [ ] Thêm action listeners cho jButton1 (CHỦ TRỌ)
- [ ] Thêm action listeners cho jButton2 (QUẢN TRỊ VIÊN)
- [ ] Tạo instance mới của Admin_login / Customer_Login

## 2. Admin_login.java
- [ ] Import Services.AuthenticationService
- [ ] Khai báo biến: private AuthenticationService authService
- [ ] Khởi tạo trong constructor: authService = new AuthenticationService()
- [ ] Implement btnLoginActionPerformed():
  - [ ] Validate username & password
  - [ ] Gọi authService.login()
  - [ ] Kiểm tra authService.isAdmin()
  - [ ] Nếu thành công: mở Admin_Dashboard, đóng form này
  - [ ] Nếu thất bại: hiển thị JOptionPane error
- [ ] Implement checkboxHienthi state change (hiển thị/ẩn password)
- [ ] Implement btnExit: System.exit(0)

## 3. Customer_Login.java
- [ ] Import Services.AuthenticationService
- [ ] Khai báo: private AuthenticationService authService
- [ ] Khởi tạo trong constructor
- [ ] Implement jButton1ActionPerformed (Đăng nhập):
  - [ ] Validate dữ liệu
  - [ ] Gọi authService.login()
  - [ ] Kiểm tra authService.isCustomer()
  - [ ] Mở Customer_Dashboard nếu thành công
- [ ] Implement jCheckBox1StateChanged (hiển thị password)
- [ ] Implement jLabel5MouseClicked (Link "Đăng ký ngay"):
  - [ ] Mở Customer_Signup
  - [ ] Đóng form này (this.dispose())
- [ ] Implement jButton2ActionPerformed (Thoát)

## 4. Customer_Signup.java
- [ ] Import Services.AuthenticationService & Services.KhachThueService
- [ ] Khai báo: authService, khachThueService
- [ ] Khởi tạo trong constructor
- [ ] Implement form validate:
  - [ ] Kiểm tra toàn bộ trường có rỗng không
  - [ ] Kiểm tra email hợp lệ (regex)
  - [ ] Kiểm tra password khớp với confirm
  - [ ] Kiểm tra username độ dài >= 6 ký tự
- [ ] Implement btnSignupActionPerformed():
  - [ ] Kiểm tra username đã tồn tại: authService.usernameExists()
  - [ ] Tạo KhachThue object từ form data
  - [ ] Gọi authService.register(username, password, khachThue)
  - [ ] Mở Customer_Login nếu thành công
- [ ] Thêm link quay lại đăng nhập

## 5. Customer_Dashboard.java
- [ ] Import Services: PhongTroService, HoaDonService, KhachThueService
- [ ] Khai báo: currentAccount, phongTroService, hoaDonService, khachThueService
- [ ] Khởi tạo trong constructor với parameter: TaiKhoan account
- [ ] Implement loadAvailableRooms():
  - [ ] Gọi phongTroService.getAvailableRooms()
  - [ ] Populate jTable_rooms với data (MaPhong, LoaiPhong, DienTich, GiaPhong, TienNghi)
- [ ] Implement loadPendingInvoices():
  - [ ] Lấy maPhong từ currentAccount
  - [ ] Gọi hoaDonService.getInvoicesByRoom(maPhong)
  - [ ] Populate jTable_invoices (MaHoaDon, Thang, GiaPhong, TienDien, TienNuoc, TongTien, TrangThai)
- [ ] Implement btnRent (Thuê phòng):
  - [ ] Lấy row đã chọn từ jTable_rooms
  - [ ] Tạo HopDong object
  - [ ] Mở dialog để nhập ngày bắt đầu, số người, v.v.
- [ ] Implement btnPay (Thanh toán):
  - [ ] Lấy invoice đã chọn
  - [ ] Gọi hoaDonService.markAsPaid(maHoaDon)
  - [ ] Tải lại danh sách hóa đơn
- [ ] Implement menu Thông tin cá nhân:
  - [ ] Mở Customer_Thongtindangky(currentAccount)
- [ ] Implement menu Đổi mật khẩu:
  - [ ] Hiển thị dialog nhập mật khẩu cũ & mới
  - [ ] Gọi authService.changePassword(username, oldPassword, newPassword)
- [ ] Implement menu Đăng xuất:
  - [ ] Xác nhận: JOptionPane.showConfirmDialog
  - [ ] Mở Overview
  - [ ] Đóng form này

## 6. Admin_Dashboard.java
- [ ] Import Services: PhongTroService, KhachThueService, HoaDonService
- [ ] Khai báo: adminAccount, phongTroService, khachThueService, hoaDonService
- [ ] Khởi tạo trong constructor với parameter: TaiKhoan account
- [ ] Tab 1 - Quản lý Phòng:
  - [ ] Implement loadAllRooms()
  - [ ] Implement btnAdd (Thêm phòng):
    - [ ] Validate input
    - [ ] Gọi phongTroService.addRoom(newRoom)
    - [ ] Reload bảng
  - [ ] Implement btnEdit (Sửa):
    - [ ] Gọi phongTroService.updateRoom(room)
    - [ ] Reload bảng
  - [ ] Implement btnDelete (Xóa):
    - [ ] Xác nhận
    - [ ] Gọi phongTroService.deleteRoom(maPhong)
    - [ ] Reload bảng
  - [ ] Implement btnSearch (Tìm kiếm)
- [ ] Tab 2 - Quản lý Khách Thuê:
  - [ ] Implement loadAllTenants()
  - [ ] Similar CRUD như phòng
- [ ] Tab 3 - Quản lý Hóa Đơn:
  - [ ] Implement loadAllInvoices()
  - [ ] Implement btnCreate (Tạo hóa đơn):
    - [ ] Gọi hoaDonService.createInvoice(...)
  - [ ] Implement btnMarkPaid
- [ ] Tab 4 - Quản lý Người dùng (optional):
  - [ ] Hiển thị danh sách tài khoản
  - [ ] Lock/Unlock account
- [ ] Menu Đăng xuất

## 7. Customer_Thongtindangky.java
- [ ] Import Services.KhachThueService
- [ ] Khai báo: currentAccount, khachThueService
- [ ] Khởi tạo trong constructor với parameter: TaiKhoan account
- [ ] Implement loadUserInfo():
  - [ ] Lấy KhachThue từ khachThueService.getTenantById(maKhachThue)
  - [ ] Hiển thị thông tin lên các text field
- [ ] Implement btnUpdate:
  - [ ] Collect dữ liệu từ form
  - [ ] Gọi khachThueService.updateTenant(khachThue)
  - [ ] Hiển thị success message
- [ ] Implement btnCancel: Đóng form

---

## Lỗi phổ biến cần tránh

❌ **KHÔNG làm:**
```java
// Không gọi SQL trực tiếp
Connection conn = DriverManager.getConnection(...);

// Không import DAO trực tiếp vào GUI
import DAO.*;

// Không để logic phức tạp trong GUI
if (condition1 && condition2 && ...) { ... }
```

✅ **NÊN làm:**
```java
// Gọi qua Service
authService.login(username, password);

// Import chỉ Services & Models
import Services.*;
import Models.*;

// Để logic trong Service
authService.validateLogin(username, password);
```

---

## Priority Implementation Order

1. **High Priority** (Cần thiết để chạy được):
   - Overview.java → Admin_login.java & Customer_Login.java
   - AuthenticationService integration
   
2. **Medium Priority** (Chức năng chính):
   - Customer_Dashboard.java
   - Admin_Dashboard.java (cơ bản)
   
3. **Low Priority** (Tùy chọn):
   - Admin_Dashboard.java (full features)
   - Customer_Thongtindangky.java

---

## Testing Checklist

- [ ] Đăng nhập Admin thành công
- [ ] Đăng nhập Customer thành công
- [ ] Đăng ký tài khoản mới
- [ ] Xem danh sách phòng trống
- [ ] Xem hóa đơn chưa thanh toán
- [ ] Cập nhật thông tin cá nhân
- [ ] Đổi mật khẩu
- [ ] Đăng xuất
- [ ] Thêm/Sửa/Xóa phòng (Admin)
- [ ] Tạo hóa đơn (Admin)

---

## Notes

- Tất cả exception phải được catch và hiển thị JOptionPane
- Sau khi thành công cần reload dữ liệu (loadAllRooms, loadAllTenants, v.v.)
- Kiểm tra null trước khi sử dụng object
- Trim() dữ liệu input
- Ẩn/hiển thị thích hợp (disable buttons khi không có dữ liệu)
