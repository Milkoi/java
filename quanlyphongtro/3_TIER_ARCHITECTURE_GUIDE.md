# Mô Hình 3 Lớp (3-Tier Architecture) - Quản Lý Phòng Trọ

## 📋 Tổng Quan

Dự án này sử dụng **mô hình kiến trúc 3 lớp (MVC - Model-View-Controller)** để tổ chức code một cách có trật tự và dễ bảo trì.

## 🏗️ Cấu Trúc Dự Án

```
quanlyphongtro(cam)/
├── src/
│   ├── Database/
│   │   ├── Connectdatabase.java    # Kết nối CSDL
│   │   └── QLphongtro.sql
│   │
│   ├── Models/                      # TẦNG MODEL (Entities)
│   │   ├── PhongTro.java           # Phòng trọ
│   │   ├── KhachThue.java          # Khách thuê
│   │   ├── TaiKhoan.java           # Tài khoản
│   │   ├── HopDong.java            # Hợp đồng
│   │   ├── HoaDon.java             # Hóa đơn
│   │   ├── TienDien.java           # Tiền điện
│   │   ├── TienNuoc.java           # Tiền nước
│   │   └── TienDichVu.java         # Tiền dịch vụ
│   │
│   ├── DAO/                         # TẦNG DATA ACCESS (Database)
│   │   ├── PhongTroDAO.java        # CRUD phòng trọ
│   │   ├── KhachThueDAO.java       # CRUD khách thuê
│   │   ├── TaiKhoanDAO.java        # CRUD tài khoản
│   │   └── HoaDonDAO.java          # CRUD hóa đơn
│   │
│   ├── Services/                    # TẦNG BUSINESS LOGIC
│   │   ├── PhongTroService.java    # Logic phòng trọ
│   │   ├── KhachThueService.java   # Logic khách thuê
│   │   ├── AuthenticationService.java # Logic xác thực
│   │   └── HoaDonService.java      # Logic hóa đơn
│   │
│   ├── GUI/                         # TẦNG PRESENTATION (View)
│   │   ├── Admin_login.java
│   │   ├── Customer_Login.java
│   │   ├── Customer_Dashboard.java
│   │   ├── Customer_Signup.java
│   │   ├── Customer_Thongtindangky.java
│   │   ├── Overview.java
│   │   └── *.form (Swing Forms)
│   │
│   └── quanlyphongtro/
│       └── cam/
│           └── QuanlyphongtroCam.java  # Main entry point
│
└── build/
    └── classes/  # Compiled .class files
```

## 🔄 Quy Trình Hoạt Động

```
┌─────────────────────────────────────────────┐
│         TẦNG PRESENTATION (GUI)             │
│  Admin_login, Customer_Dashboard, etc.      │
└──────────────┬──────────────────────────────┘
               │
               │ Gọi hàm
               ▼
┌─────────────────────────────────────────────┐
│      TẦNG BUSINESS LOGIC (Services)         │
│ PhongTroService, KhachThueService, etc.     │
│  - Xử lý logic ứng dụng                     │
│  - Kiểm tra dữ liệu hợp lệ                  │
│  - Tính toán, quyết định                    │
└──────────────┬──────────────────────────────┘
               │
               │ Gọi hàm
               ▼
┌─────────────────────────────────────────────┐
│      TẦNG DATA ACCESS (DAO)                 │
│ PhongTroDAO, KhachThueDAO, HoaDonDAO, etc.  │
│  - CRUD operations (Create, Read,           │
│    Update, Delete)                          │
│  - Truy vấn database                        │
└──────────────┬──────────────────────────────┘
               │
               │ Thực hiện SQL
               ▼
┌─────────────────────────────────────────────┐
│       TẦNG DATABASE (SQL Server)            │
│   - Lưu trữ dữ liệu                         │
│   - Quản lý relationships                   │
│   - Triggers, constraints                   │
└─────────────────────────────────────────────┘
```

## 📦 Tầng Model (Models/)

**Mục đích**: Đại diện cho các entity/đối tượng trong hệ thống

### Danh Sách Model Classes:

1. **PhongTro.java**
   - Thuộc tính: maPhong, soTang, loaiPhong, dienTich, giaPhong, tienNghi, trangThai, anh, khuVuc
   - Getter/Setter, toString()

2. **KhachThue.java**
   - Thuộc tính: maKhachThue, maPhong, hoTen, ngaySinh, gioiTinh, dienThoai, email, diaChi, cccd, ngheNghiep

3. **TaiKhoan.java**
   - Thuộc tính: tenDangNhap, matKhau, vaiTro, maKhachThue

4. **HopDong.java**
   - Thuộc tính: maHopDong, maPhong, maKhachThue, soNguoi, ngayBatDau, ngayKetThuc, thoiHan, giaPhong, tienCoc, trangThai

5. **HoaDon.java**
   - Thuộc tính: id, maHoaDon, maPhong, soNguoi, ngayBatDau, ngayKetThuc, giaPhong, tienDien, tienNuoc, tienDichVu, tongTien, trangThai, thang

6. **TienDien.java**, **TienNuoc.java**, **TienDichVu.java**
   - Các model cho tiền điện, nước, dịch vụ

---

## 🗄️ Tầng DAO (DAO/)

**Mục đích**: Xử lý tất cả các thao tác với database (CRUD)

### Danh Sách DAO Classes:

1. **PhongTroDAO.java**
   ```java
   ✓ getAll()              - Lấy tất cả phòng
   ✓ getById(id)           - Lấy phòng theo ID
   ✓ insert(phong)         - Thêm phòng mới
   ✓ update(phong)         - Cập nhật phòng
   ✓ delete(id)            - Xóa phòng
   ✓ getAvailableRooms()   - Lấy phòng trống
   ```

2. **KhachThueDAO.java**
   ```java
   ✓ getAll()              - Lấy tất cả khách
   ✓ getById(id)           - Lấy khách theo ID
   ✓ insert(khach)         - Thêm khách mới
   ✓ update(khach)         - Cập nhật khách
   ✓ delete(id)            - Xóa khách
   ✓ getTenantsByRoom()    - Lấy khách của phòng
   ```

3. **TaiKhoanDAO.java**
   ```java
   ✓ getAll()              - Lấy tất cả tài khoản
   ✓ getById(id)           - Lấy tài khoản theo ID
   ✓ login(user, pass)     - Xác thực đăng nhập
   ✓ insert(tk)            - Tạo tài khoản mới
   ✓ update(tk)            - Cập nhật tài khoản
   ✓ delete(id)            - Xóa tài khoản
   ✓ usernameExists()      - Kiểm tra username
   ```

4. **HoaDonDAO.java**
   ```java
   ✓ getAll()              - Lấy tất cả hóa đơn
   ✓ getById(id)           - Lấy hóa đơn theo ID
   ✓ insert(hoaDon)        - Tạo hóa đơn
   ✓ update(hoaDon)        - Cập nhật hóa đơn
   ✓ delete(id)            - Xóa hóa đơn
   ✓ getInvoicesByRoom()   - Lấy hóa đơn của phòng
   ```

---

## ⚙️ Tầng Service (Services/)

**Mục đích**: Chứa business logic, xử lý yêu cầu từ GUI, điều phối DAO

### Danh Sách Service Classes:

1. **PhongTroService.java**
   ```java
   ✓ getAllRooms()         - Lấy tất cả phòng
   ✓ getRoomById()         - Lấy phòng theo ID
   ✓ addRoom()             - Thêm phòng mới (có validate)
   ✓ updateRoom()          - Cập nhật phòng
   ✓ deleteRoom()          - Xóa phòng
   ✓ getAvailableRooms()   - Lấy phòng trống
   ✓ getAvailableRoomsCount()  - Đếm phòng trống
   ✓ getRentedRoomsCount()     - Đếm phòng đã thuê
   ```

2. **KhachThueService.java**
   ```java
   ✓ getAllTenants()       - Lấy tất cả khách
   ✓ getTenantById()       - Lấy khách theo ID
   ✓ addTenant()           - Thêm khách mới (có validate)
   ✓ updateTenant()        - Cập nhật khách
   ✓ deleteTenant()        - Xóa khách
   ✓ getTenantsByRoom()    - Lấy khách của phòng
   ✓ getTotalTenantsCount() - Đếm tổng khách
   ```

3. **AuthenticationService.java**
   ```java
   ✓ login()               - Xác thực đăng nhập
   ✓ register()            - Đăng ký tài khoản mới
   ✓ changePassword()      - Đổi mật khẩu
   ✓ getAccount()          - Lấy thông tin tài khoản
   ✓ isAdmin()             - Kiểm tra quyền admin
   ✓ isCustomer()          - Kiểm tra quyền customer
   ```

4. **HoaDonService.java**
   ```java
   ✓ getAllInvoices()      - Lấy tất cả hóa đơn
   ✓ getInvoiceById()      - Lấy hóa đơn theo ID
   ✓ createInvoice()       - Tạo hóa đơn mới
   ✓ updateInvoice()       - Cập nhật hóa đơn
   ✓ deleteInvoice()       - Xóa hóa đơn
   ✓ getInvoicesByRoom()   - Lấy hóa đơn của phòng
   ✓ markAsPaid()          - Đánh dấu đã thanh toán
   ✓ calculateTotal()      - Tính tổng tiền
   ✓ getPendingInvoicesCount() - Đếm hóa đơn chưa trả
   ```

---

## 🖥️ Tầng Presentation (GUI/)

**Mục đích**: Giao diện người dùng, hiển thị dữ liệu

### Danh Sách GUI Classes:

1. **Admin_login.java** - Màn hình đăng nhập admin
2. **Customer_Login.java** - Màn hình đăng nhập khách hàng
3. **Customer_Signup.java** - Màn hình đăng ký tài khoản
4. **Customer_Dashboard.java** - Dashboard cho khách hàng
5. **Customer_Thongtindangky.java** - Thông tin đăng ký
6. **Overview.java** - Trang tổng quan

---

## 💾 Cách Sử Dụng Các Tầng

### Ví Dụ 1: Lấy danh sách phòng trống

```java
// Từ GUI (Presentation Layer)
PhongTroService service = new PhongTroService();
List<PhongTro> availableRooms = service.getAvailableRooms();

// PhongTroService gọi DAO
// PhongTroDAO.getAvailableRooms() 
//   -> Thực thi SQL query
//   -> Kết nối database
//   -> Trả về danh sách phòng
```

### Ví Dụ 2: Thêm phòng mới

```java
// Từ GUI
PhongTro newRoom = new PhongTro("P405", 4, "Phòng đôi", ...);
PhongTroService service = new PhongTroService();

try {
    service.addRoom(newRoom);  // Validate + insert
} catch (Exception e) {
    // Xử lý lỗi
}

// Service sẽ:
// 1. Kiểm tra dữ liệu hợp lệ
// 2. Gọi DAO.insert()
// 3. DAO thực hiện INSERT SQL
```

### Ví Dụ 3: Kiểm tra đăng nhập

```java
// Từ GUI (Login Form)
AuthenticationService authService = new AuthenticationService();

try {
    TaiKhoan user = authService.login(username, password);
    
    if (authService.isAdmin(user)) {
        // Mở admin dashboard
    } else if (authService.isCustomer(user)) {
        // Mở customer dashboard
    }
} catch (Exception e) {
    // Hiển thị lỗi đăng nhập
}
```

---

## ✨ Lợi Ích Của Mô Hình 3 Lớp

| Lợi Ích | Mô Tả |
|---------|-------|
| 🔒 **Bảo mật** | Tách biệt logic khỏi giao diện |
| 🔄 **Dễ bảo trì** | Mỗi tầng có trách nhiệm riêng |
| 🧪 **Dễ kiểm thử** | Test từng tầng độc lập |
| 📈 **Dễ mở rộng** | Thêm feature mà không ảnh hưởng các tầng khác |
| 👥 **Teamwork** | Nhiều lập trình viên có thể làm việc song song |
| 🔌 **Tái sử dụng** | Service có thể dùng cho nhiều GUI khác nhau |

---

## 🚀 Hạng Dụng Hiện Tại

✅ **Model Classes** - 8 classes đầy đủ  
✅ **DAO Classes** - 4 classes với CRUD hoàn chỉnh  
✅ **Service Classes** - 4 classes với business logic  
✅ **Database** - SQL Server với triggers  
✅ **Authentication** - Đăng nhập Windows Integrated  
✅ **Java 25** - Compiled với JDK 25 LTS  

---

## 📝 Tiếp Theo Cần Làm

1. ✅ Integrate Services vào GUI classes
2. ✅ Thêm error handling toàn hệ thống
3. ✅ Thêm logging/debugging
4. ✅ Unit tests cho Service layer
5. ✅ Documentation

---

**Cấu trúc hoàn chỉnh! Dự án sẵn sàng cho việc phát triển thêm!** 🎉
