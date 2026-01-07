# 📚 Master Index - GUI 3-Tier Design Documentation

## 📖 Danh sách tất cả tài liệu

### 1. **GUI_DESIGN_SUMMARY.md** ⭐ START HERE
   - 📊 Tóm tắt thiết kế toàn bộ GUI
   - 🎯 Tương tác giữa các form
   - 📝 Công thức chung cho mỗi file
   - ✅ Testing checklist
   - **Thời gian đọc**: 5-10 phút

### 2. **GUI_3TIER_DESIGN.md** - Chi tiết
   - 🏗️ Kiến trúc 3-tier diagram
   - 📌 Chi tiết từng file GUI
   - 🔐 Cách integrate AuthenticationService
   - 📊 Cách integrate PhongTroService, HoaDonService
   - **Thời gian đọc**: 20-30 phút

### 3. **QUICK_REFERENCE.md** - Cheat Sheet
   - 📋 Tóm tắt nhanh
   - 🔄 Workflow chính
   - 🎯 Hàm tiện ích
   - ❌ Sai cách vs ✅ Cách đúng
   - 🚀 Lệnh compile & run
   - **Dùng khi**: Cần nhớ cú pháp nhanh

### 4. **GUI_IMPLEMENTATION_CHECKLIST.md** - Implementation Guide
   - ✅ Danh sách kiểm tra từng file
   - 🚨 Lỗi phổ biến cần tránh
   - 🎯 Priority implementation order
   - **Dùng khi**: Đang code từng file

### 5. **GUI_TEMPLATE.java** - Code Template
   - 📝 Template code hoàn chỉnh
   - 💡 Ví dụ implement từng method
   - 🔧 Helper methods
   - **Dùng khi**: Copy-paste cấu trúc cơ bản

### 6. **3_TIER_ARCHITECTURE_GUIDE.md** - Architecture
   - 🏗️ Tổng thể kiến trúc
   - 📌 Model classes (8 lớp)
   - 📌 DAO classes (4 lớp)
   - 📌 Service classes (4 lớp)
   - **Dùng khi**: Cần hiểu kiến trúc backend

### 7. **JAVA_21_UPGRADE_SUMMARY.md** - Java 21 Info
   - 🔧 Java 21 LTS upgrade info
   - 📋 Bytecode & compilation details
   - **Dùng khi**: Cần biết về Java 21 setup

---

## 🚀 Quick Start (5 phút)

### Bước 1: Hiểu Kiến trúc
👉 Đọc: **GUI_DESIGN_SUMMARY.md** (Phần "Tóm tắt từng File")

### Bước 2: Hiểu Workflow
👉 Đọc: **GUI_DESIGN_SUMMARY.md** (Phần "Tương tác giữa các Form")

### Bước 3: Xem Code Template
👉 Xem: **GUI_TEMPLATE.java** (Copy cấu trúc)

### Bước 4: Implement File Đầu tiên
👉 Đọc: **GUI_IMPLEMENTATION_CHECKLIST.md** → Chọn file → Implement → Test

---

## 📋 Implementation Order

### ✅ Phase 1: Authentication (Yêu cầu tối thiểu)
```
1. Overview.java
   ↓
2. Admin_login.java + Customer_Login.java
   ↓
3. Customer_Signup.java
```
**Mục tiêu**: Có thể đăng nhập/đăng ký

### ✅ Phase 2: Customer Features
```
4. Customer_Dashboard.java
   ↓
5. Customer_Thongtindangky.java
```
**Mục tiêu**: Customer có thể xem phòng, hóa đơn

### ✅ Phase 3: Admin Features
```
6. Admin_Dashboard.java (tab 1-4)
```
**Mục tiêu**: Admin có thể quản lý toàn bộ

---

## 🎯 Workflow Implement Mỗi File

### 1️⃣ Đọc hướng dẫn
```
GUI_DESIGN_SUMMARY.md → tìm tên file → đọc chi tiết
```

### 2️⃣ Xem template
```
GUI_TEMPLATE.java → copy cấu trúc → customize
```

### 3️⃣ Implement
```
- Khai báo Services
- Khởi tạo Services trong constructor
- Implement loadData() nếu cần
- Implement action listeners
```

### 4️⃣ Compile & Test
```bash
javac -d "build\classes" -source 25 -target 25 \
  -cp "lib\mssql-jdbc-13.2.1.jre11.jar" \
  -sourcepath "src" "src\GUI\YourFile.java"
```

### 5️⃣ Check Checklist
```
GUI_IMPLEMENTATION_CHECKLIST.md → tìm file → check tất cả item
```

---

## 🔧 Services Reference

### AuthenticationService
- `login(username, password)` → TaiKhoan
- `register(username, password, khachThue)`
- `changePassword(username, oldPassword, newPassword)`
- `usernameExists(username)` → boolean
- `isAdmin()` → boolean
- `isCustomer()` → boolean

### PhongTroService
- `getAllRooms()` → List<PhongTro>
- `getAvailableRooms()` → List<PhongTro>
- `getRoomById(maPhong)` → PhongTro
- `addRoom(room)` → void
- `updateRoom(room)` → void
- `deleteRoom(maPhong)` → void

### KhachThueService
- `getAllTenants()` → List<KhachThue>
- `getTenantById(maKhachThue)` → KhachThue
- `addTenant(tenant)` → void
- `updateTenant(tenant)` → void
- `deleteTenant(maKhachThue)` → void
- `getTenantsByRoom(maPhong)` → List<KhachThue>

### HoaDonService
- `getAllInvoices()` → List<HoaDon>
- `getInvoicesByRoom(maPhong)` → List<HoaDon>
- `createInvoice(invoice)` → void
- `updateInvoice(invoice)` → void
- `deleteInvoice(maHoaDon)` → void
- `markAsPaid(maHoaDon)` → void
- `calculateTotal(maHoaDon)` → double

👉 Xem đầy đủ: **QUICK_REFERENCE.md** (Service Methods Reference)

---

## 🚨 Common Mistakes

❌ **KHÔNG**:
```java
// Gọi DAO trực tiếp
PhongTroDAO dao = new PhongTroDAO();

// Exception không handle
service.addRoom(room);

// Không trim input
String name = jTextField.getText();

// Không reload dữ liệu
service.deleteRoom(id);
// Quên: loadAllRooms();
```

✅ **ĐÚNG**:
```java
// Gọi qua Service
PhongTroService service = new PhongTroService();

// Handle exception
try {
    service.addRoom(room);
} catch (Exception e) {
    JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage());
}

// Trim input
String name = jTextField.getText().trim();

// Reload dữ liệu
service.deleteRoom(id);
loadAllRooms(); // ✓
```

👉 Xem đầy đủ: **QUICK_REFERENCE.md** (Sai cách & Cách đúng)

---

## 🔍 File Location

Tất cả tài liệu nằm ở root của project:
```
c:\Users\ADMIN\Documents\NetBeansProjects\quanlyphongtro(cam)\
├── GUI_DESIGN_SUMMARY.md
├── GUI_3TIER_DESIGN.md
├── QUICK_REFERENCE.md
├── GUI_IMPLEMENTATION_CHECKLIST.md
├── GUI_TEMPLATE.java
├── 3_TIER_ARCHITECTURE_GUIDE.md
├── JAVA_21_UPGRADE_SUMMARY.md
└── src/
    └── GUI/
        ├── Overview.java
        ├── Admin_login.java
        ├── Customer_Login.java
        └── ... (các file khác)
```

---

## 📞 Support & Tips

### Nếu không biết cách bắt đầu:
1. Đọc: **GUI_DESIGN_SUMMARY.md** (2 phút)
2. Đọc: **GUI_3TIER_DESIGN.md** → mục "1. Overview.java" (2 phút)
3. Xem: **GUI_TEMPLATE.java** → copy cấu trúc (5 phút)

### Nếu không nhớ cú pháp:
👉 Xem: **QUICK_REFERENCE.md**

### Nếu implement file nào đó:
👉 Xem: **GUI_IMPLEMENTATION_CHECKLIST.md** → tìm file → check item

### Nếu gặp lỗi:
👉 Xem: **QUICK_REFERENCE.md** → Sai cách & Cách đúng

### Nếu cần biết method gì:
👉 Xem: **QUICK_REFERENCE.md** → Service Methods Reference

---

## ✅ Validation Checklist

**Trước khi submit code:**

- [ ] Tất cả imports đúng (Services.*, Models.*)
- [ ] Services khởi tạo trong constructor
- [ ] Tất cả exception được catch
- [ ] Input trim() & validate
- [ ] JTable populate từ Service
- [ ] Sau add/update/delete → reload dữ liệu
- [ ] Confirm dialog cho delete
- [ ] Success/error message hiển thị
- [ ] Form open/close đúng
- [ ] Null check trước dùng

👉 Chi tiết: **GUI_IMPLEMENTATION_CHECKLIST.md** (Testing Checklist)

---

## 📊 Documentation Map

```
START HERE
    ↓
GUI_DESIGN_SUMMARY.md ⭐
    ├─→ Hiểu tổng quan
    ├─→ Biết workflow
    └─→ Xem implementation order
        ↓
GUI_3TIER_DESIGN.md (Chi tiết)
    ├─→ Xem chi tiết từng file
    ├─→ Copy code pattern
    └─→ Hiểu integration
        ↓
GUI_TEMPLATE.java (Template)
    ├─→ Copy cấu trúc
    ├─→ Copy helper methods
    └─→ Customize cho file của bạn
        ↓
GUI_IMPLEMENTATION_CHECKLIST.md (Implement)
    ├─→ Check item khi code
    ├─→ Tránh common mistakes
    └─→ Test & validate
        ↓
QUICK_REFERENCE.md (Cheat Sheet)
    ├─→ Nhớ lại cú pháp
    ├─→ Service methods
    └─→ Common patterns
```

---

## 🎓 Summary

- **Tổng cộng**: 7 tài liệu
- **Tổng thời gian đọc**: ~60 phút
- **Mục tiêu**: Hiểu & implement GUI 3-tier hoàn chỉnh
- **Kết quả**: Ứng dụng quản lý phòng trọ chạy được

---

**Good luck! 🚀**

*Nếu có câu hỏi, hãy tìm trong tài liệu tương ứng - tất cả đã được giải thích chi tiết!*
