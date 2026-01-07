# 🎯 NEXT STEPS - Phase 2 Implementation

## 📋 Tiếp theo cần làm gì?

Hệ thống xác thực (Phase 1) đã hoàn thành! Bây giờ hãy xây dựng các Dashboard.

---

## 🏗️ Phase 2 Tasks

### Task 1: Admin_Dashboard (Admin Panel)
**File**: `src/GUI/Admin_Dashboard.java`

**Tính năng**:
- [ ] 4 Tabs:
  1. **Quản lý Phòng** (Rooms)
  2. **Quản lý Khách** (Tenants)
  3. **Quản lý Hóa đơn** (Invoices)
  4. **Quản lý Người dùng** (Users)
- [ ] Mỗi tab có JTable hiển thị dữ liệu
- [ ] Nút: Thêm, Sửa, Xóa, Tìm kiếm
- [ ] Tích hợp Services:
  - PhongTroService
  - KhachThueService
  - HoaDonService
  - AuthenticationService

**Code template**:
```java
public class Admin_Dashboard extends javax.swing.JFrame {
    private TaiKhoan currentUser;
    private PhongTroService phongTroService;
    private KhachThueService khachThueService;
    private HoaDonService hoaDonService;
    private AuthenticationService authService;
    
    public Admin_Dashboard(TaiKhoan user) {
        initComponents();
        this.currentUser = user;
        // Initialize services
        // Load data
        setupActionListeners();
    }
    
    // TODO: loadRooms() → phongTroService.getAllRooms()
    // TODO: loadTenants() → khachThueService.getAllTenants()
    // TODO: loadInvoices() → hoaDonService.getAllInvoices()
    // TODO: loadUsers() → authService.getAccount()
}
```

---

### Task 2: Customer_Dashboard - Hoàn thành
**File**: `src/GUI/Customer_Dashboard.java` (Partially done)

**Cần hoàn thành**:
- [ ] Load available rooms vào JTable
  ```java
  // TODO: phongTroService.getAvailableRooms()
  // Columns: MaPhong, TenPhong, Gia, DienTich, TrangThai
  ```
- [ ] Load pending invoices vào JTable
  ```java
  // TODO: hoaDonService.getInvoicesByCustomer(currentUser.getMaKhachThue())
  // Columns: MaHoaDon, NgayLap, SoTien, TrangThai
  ```
- [ ] Button listeners:
  - [ ] Edit Info → Open Customer_Thongtindangky
  - [ ] Request Room Change → Open dialog
  - [ ] Check Out → Confirm & update DB

---

### Task 3: Customer_Thongtindangky - Hoàn thành
**File**: `src/GUI/Customer_Thongtindangky.java` (Partially done)

**Cần hoàn thành**:
- [ ] Display all fields:
  - [ ] Họ tên
  - [ ] Ngày sinh
  - [ ] Giới tính
  - [ ] CCCD/CMT
  - [ ] Quê quán
  - [ ] Nghề nghiệp
  - [ ] Email
  - [ ] Số điện thoại
- [ ] Edit mode (Edit button)
- [ ] Save changes (Save button)
  ```java
  // khachThueService.updateTenant(updatedKhachThue)
  ```
- [ ] Cancel (Cancel button)

---

## 📊 Service Methods Cần Dùng

### PhongTroService
```java
getAllRooms() → List<PhongTro>
getAvailableRooms() → List<PhongTro>
getPhongById(maPhong) → PhongTro
addRoom(phongTro) → boolean
updateRoom(phongTro) → boolean
deleteRoom(maPhong) → boolean
```

### KhachThueService
```java
getAllTenants() → List<KhachThue>
getTenantById(maKhachThue) → KhachThue
addTenant(khachThue) → boolean
updateTenant(khachThue) → boolean
deleteTenant(maKhachThue) → boolean
```

### HoaDonService
```java
getAllInvoices() → List<HoaDon>
getInvoicesByRoom(maPhong) → List<HoaDon>
getInvoicesByCustomer(maKhachThue) → List<HoaDon>
getInvoiceById(maHoaDon) → HoaDon
addInvoice(hoaDon) → boolean
updateInvoice(hoaDon) → boolean
deleteInvoice(maHoaDon) → boolean
```

---

## 🎨 GUI Components để sử dụng

### JTable - Hiển thị dữ liệu
```java
JTable jTable = new JTable(data, columns);
JScrollPane scrollPane = new JScrollPane(jTable);
jPanel.add(scrollPane);
```

### JTabbedPane - Tab interface
```java
JTabbedPane tabbedPane = new JTabbedPane();
tabbedPane.addTab("Tab 1", jPanel1);
tabbedPane.addTab("Tab 2", jPanel2);
```

### Search/Filter
```java
JTextField searchField = new JTextField();
searchField.addKeyListener(new KeyAdapter() {
    @Override
    public void keyReleased(KeyEvent evt) {
        // Filter table rows
    }
});
```

### Dialogs
```java
// Add/Edit dialog
JOptionPane.showInputDialog(this, "Nhập dữ liệu:");

// Confirm dialog
int result = JOptionPane.showConfirmDialog(this, "Xóa bản ghi?");
if (result == JOptionPane.YES_OPTION) {
    // Delete
}
```

---

## 🧪 Test Cases

### Admin Login Flow
```
1. Start app → Overview
2. Click "CHỦ TRỊ" → Admin_login
3. Enter valid admin credentials
4. Click Login → Admin_Dashboard
5. Check all 4 tabs load data correctly
6. Test Add/Edit/Delete in each tab
```

### Customer Login Flow
```
1. Start app → Overview
2. Click "QUẢN TRỊ VIÊN" → Customer_login
3. Enter valid customer credentials
4. Click Login → Customer_Dashboard
5. Check rooms table loaded
6. Check invoices table loaded
7. Click "Edit Info" → Customer_Thongtindangky
8. Edit & Save
9. Back to Dashboard
```

### Customer Signup Flow
```
1. Click "Đăng ký" in Customer_login
2. Fill all fields correctly
3. Click Signup → Success message
4. Try login with new account
5. Check customer data in database
```

---

## 💡 Implementation Tips

1. **Always pass TaiKhoan to constructors**
   ```java
   new Customer_Dashboard(loggedInUser).setVisible(true);
   ```

2. **Load data in constructor after setupUI**
   ```java
   public Admin_Dashboard(TaiKhoan user) {
       initComponents();      // Generate UI
       setupActionListeners(); // Add listeners
       loadData();            // Load from DB
   }
   ```

3. **Use try-catch for all database calls**
   ```java
   try {
       List<PhongTro> rooms = phongTroService.getAllRooms();
       // Update table
   } catch (SQLException ex) {
       JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage());
   }
   ```

4. **Always validate data before saving**
   ```java
   if (maPhong.isEmpty() || tenPhong.isEmpty()) {
       JOptionPane.showMessageDialog(this, "Vui lòng điền đầy đủ!");
       return;
   }
   ```

5. **Refresh table after add/edit/delete**
   ```java
   // Delete
   phongTroService.deleteRoom(maPhong);
   loadRooms(); // Refresh table
   ```

---

## 📝 Compilation & Running

**Compile**:
```bash
cd "c:\Users\ADMIN\Documents\NetBeansProjects\quanlyphongtro(cam)"
javac -cp "lib\*;src" -d build\classes src\GUI\*.java src\Services\*.java src\DAO\*.java src\Models\*.java
```

**Run**:
```bash
C:\Users\ADMIN\.jdk\jdk-25\bin\java.exe -cp "build\classes;lib\*" GUI.Overview
```

**Or use batch file**:
```bash
run.bat
```

---

## 🚀 Prioritized Implementation Order

### Priority 1 (Core functionality)
1. ✅ Overview - DONE
2. ✅ Admin_login - DONE
3. ✅ Customer_Login - DONE
4. ✅ Customer_Signup - DONE
5. **Admin_Dashboard** - Next
6. **Customer_Dashboard** - Next

### Priority 2 (Supporting screens)
7. Customer_Thongtindangky - Complete
8. Room booking/changing feature
9. Invoice payment feature

### Priority 3 (Polish & Testing)
10. Error handling & edge cases
11. Data validation improvements
12. UI/UX refinements
13. Performance optimization

---

## 📞 Contacts & Links

- **Database**: SQL Server Express (DESKTOP-MHUPPS6\SQLEXPRESS)
- **Java Version**: JDK 25.0.1
- **Libraries**: mssql-jdbc-13.2.1.jre11
- **Project Structure**: 3-tier (GUI → Service → DAO → Database)

---

## ✅ Checklist for Next Phase

- [ ] Read this file completely
- [ ] Understand the 3-tier architecture
- [ ] Review Service class methods
- [ ] Plan Admin_Dashboard layout (4 tabs)
- [ ] Design Customer_Dashboard tables
- [ ] Start implementing Admin_Dashboard
- [ ] Test each feature as you build
- [ ] Compile & run frequently
- [ ] Fix errors immediately

---

**Ready?** Let's build! 🚀

**Estimated time for Phase 2**: 8-12 hours

Good luck! 💪
