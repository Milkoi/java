# 🎨 Visual GUI 3-Tier Design Guide

## 🏗️ Architecture Layer Diagram

```
┌─────────────────────────────────────────────────────────┐
│                    PRESENTATION LAYER                    │
│                    (GUI - Swing/JFrame)                 │
├─────────────────────────────────────────────────────────┤
│ Overview │ Admin_login │ Customer_Login │ ...           │
│           │ Customer_Signup │ Dashboards                │
└────────────────────┬────────────────────────────────────┘
                     │ (Call Service methods)
                     ▼
┌─────────────────────────────────────────────────────────┐
│                   BUSINESS LOGIC LAYER                   │
│                    (Service Classes)                    │
├─────────────────────────────────────────────────────────┤
│ AuthenticationService │ PhongTroService                 │
│ KhachThueService │ HoaDonService                        │
│ (Validate + Delegate to DAO)                           │
└────────────────────┬────────────────────────────────────┘
                     │ (Call DAO methods)
                     ▼
┌─────────────────────────────────────────────────────────┐
│                 DATA ACCESS LAYER                        │
│                    (DAO Classes)                        │
├─────────────────────────────────────────────────────────┤
│ TaiKhoanDAO │ PhongTroDAO │ KhachThueDAO │ HoaDonDAO   │
│ (Execute SQL queries)                                  │
└────────────────────┬────────────────────────────────────┘
                     │ (SQL)
                     ▼
┌─────────────────────────────────────────────────────────┐
│                   DATABASE LAYER                         │
│                  SQL Server Express                     │
├─────────────────────────────────────────────────────────┤
│ Tables: TaiKhoan, PhongTro, KhachThue, HoaDon, ...     │
└─────────────────────────────────────────────────────────┘
```

---

## 🔄 Data Flow Example: Login

```
USER INPUT
    │
    ▼
┌──────────────────────┐
│  Admin_login.java    │
│ btnLoginActionPerformed() ──┐
└──────────────────────┘      │
                              │ username
                              │ password
                              ▼
                    ┌──────────────────────┐
                    │ AuthenticationService│
                    │ login()              ├─┐
                    └──────────────────────┘ │
                                            │
                                    service layer
                                    validation
                                            │
                                            ▼
                                ┌──────────────────────┐
                                │ TaiKhoanDAO          │
                                │ login()              ├─┐
                                └──────────────────────┘ │
                                                        │
                                                SQL query
                                                        │
                                                        ▼
                                            ┌─────────────────────┐
                                            │ Database Query      │
                                            │ SELECT * FROM       │
                                            │ TaiKhoan WHERE...   │
                                            └─────────────────────┘
                                                        │
                                                    result
                                                        │
                    ┌───────────────────────────────────┘
                    │
                    ▼
            ┌──────────────────────┐
            │ TaiKhoan object      │ ◄─────┐
            │ (maKhachThue,        │       │
            │  tenDangNhap, role)  │       │
            └──────────────────────┘       │
                    │                      │
                    │ check isAdmin()      │
                    │ or isCustomer()      │
                    ▼                      │
            ┌──────────────────────┐       │
            │ AdminDashboard or    ├──────┘
            │ CustomerDashboard    │
            └──────────────────────┘
                    │
                    ▼
                SUCCESS ✓
```

---

## 📱 GUI Navigation Map

```
                    ┌─────────┐
                    │Overview │
                    └────┬────┘
                         │
         ┌───────────────┼───────────────┐
         │               │               │
         ▼               ▼               ▼
   ┌──────────┐   ┌──────────┐   ┌────────────┐
   │Admin     │   │Customer  │   │Customer    │
   │_login    │   │_login    │   │_signup     │
   │          │   │          │   │            │
   │[Login]   │   │[Login]   │   │[Register]  │
   │[Exit]    │   │[Signup→] │   │[Back]      │
   └────┬─────┘   └────┬─────┘   └────────────┘
        │              │
        │ ✓ admin      │ ✓ customer
        │              │
        ▼              ▼
   ┌──────────────┐   ┌──────────────────────┐
   │AdminDashboard│   │CustomerDashboard     │
   │              │   │                      │
   │Tabs:         │   │- Phòng trống         │
   │- Phòng       │   │- Hóa đơn             │
   │- Khách       │   │- Thông tin cá nhân   │
   │- Hóa đơn     │   │                      │
   │- Người dùng  │   │Menu:                 │
   │              │   │- Thông tin           │
   │- Đăng xuất   │   │- Đổi mật khẩu        │
   │              │   │- Đăng xuất           │
   └──────────────┘   └──┬───────────────────┘
        │                │
        │ Đăng xuất      │ click Thông tin
        │                │
        └────┬───────────┤
             │           ▼
             │      ┌──────────────────┐
             │      │Customer_         │
             │      │Thongtindangky    │
             │      │                  │
             │      │- Xem thông tin   │
             │      │- Cập nhật        │
             │      │- Quay lại        │
             │      └──────┬───────────┘
             │             │
             └─────┬───────┘
                   │
                   ▼
             ┌──────────┐
             │ Overview │
             └──────────┘
```

---

## 💻 Code Structure Pattern

```
Every GUI File Should Have:

┌──────────────────────────────────────┐
│        1. IMPORTS                    │
│ import Services.*;                   │
│ import Models.*;                     │
│ import javax.swing.*;                │
└──────────────────────────────────────┘
         ▼
┌──────────────────────────────────────┐
│   2. SERVICE DECLARATIONS            │
│ private AuthenticationService auth;  │
│ private PhongTroService rooms;       │
└──────────────────────────────────────┘
         ▼
┌──────────────────────────────────────┐
│   3. CONSTRUCTOR                     │
│ public ClassName() {                 │
│   initComponents();                  │
│   initializeServices();              │
│ }                                    │
└──────────────────────────────────────┘
         ▼
┌──────────────────────────────────────┐
│   4. SERVICE INITIALIZATION          │
│ private void initializeServices() {  │
│   try {                              │
│     auth = new AuthService();        │
│   } catch (Exception e) { ... }      │
│ }                                    │
└──────────────────────────────────────┘
         ▼
┌──────────────────────────────────────┐
│   5. DATA LOADING (if needed)        │
│ private void loadData() {            │
│   try {                              │
│     List data = service.getAll();    │
│     populateTable(data);             │
│   } catch (Exception e) { ... }      │
│ }                                    │
└──────────────────────────────────────┘
         ▼
┌──────────────────────────────────────┐
│   6. ACTION LISTENERS                │
│ private void btnActionPerformed(...) │
│ {                                    │
│   try {                              │
│     // Validate input                │
│     // Call service                  │
│     // Update UI                     │
│   } catch (Exception e) { ... }      │
│ }                                    │
└──────────────────────────────────────┘
         ▼
┌──────────────────────────────────────┐
│   7. HELPER METHODS                  │
│ private void showError(String msg)   │
│ private void showSuccess(String msg) │
│ private void clearForm()             │
└──────────────────────────────────────┘
         ▼
┌──────────────────────────────────────┐
│   8. GENERATED CODE                  │
│ @SuppressWarnings("unchecked")       │
│ private void initComponents() { ... }│
│ public static void main(String[] args)
└──────────────────────────────────────┘
```

---

## 📊 JTable Population Pattern

```
Service Layer provides data:
┌─────────────────────────────┐
│ List<PhongTro> rooms =      │
│ service.getAvailableRooms() │
└──────────────┬──────────────┘
               │
               ▼
GUI receives data and populates table:
┌─────────────────────────────────────┐
│ DefaultTableModel model =           │
│ (DefaultTableModel) jTable.getModel()
└──────────────┬──────────────────────┘
               │
               ▼
┌─────────────────────────────────────┐
│ model.setRowCount(0) // Clear       │
└──────────────┬──────────────────────┘
               │
               ▼
┌─────────────────────────────────────┐
│ for (PhongTro room : rooms) {       │
│   model.addRow(new Object[]{        │
│     room.getId(),                   │
│     room.getType(),                 │
│     room.getPrice()                 │
│   });                               │
│ }                                   │
└──────────────┬──────────────────────┘
               │
               ▼
        ┌──────────────┐
        │ Table Display│
        │  ┌─────────┐ │
        │  │ID│Type│$│ │
        │  ├─────────┤ │
        │  │P1│Single│ │
        │  │P2│Double│ │
        │  │P3│Suite │ │
        │  └─────────┘ │
        └──────────────┘
```

---

## 🔐 Authentication Flow Chart

```
┌─────────────────┐
│ User Input Form │
└────────┬────────┘
         │ username
         │ password
         ▼
┌──────────────────┐
│ Validate Input   │──NO──┐
│ (not empty)      │      │
└────┬─────────────┘      │
     │YES                 │
     ▼                    │
┌──────────────────┐      │
│ AuthService.     │      │
│ login()          │      │
└────┬─────────────┘      │
     │                    │
     ▼                    │
┌──────────────────┐      │
│ Return TaiKhoan  │      │
│ or null          │      │
└────┬─────────────┘      │
     │                    │
     ▼                    ▼
┌─────────────┬────────────────┐
│ if null     │ if not null    │
│ (Failed)    │ (Success)      │
└─────┬───────┴────────────┬───┘
      │                    │
      ▼                    ▼
┌──────────────┐   ┌──────────────────┐
│ Show Error   │   │ Check role       │
│ Message      │   │ isAdmin() ?       │
└──────────────┘   │ isCustomer() ?    │
                   └────┬──────┬───────┘
                        │      │
                   YES  │      │  NO
                        ▼      ▼
                   ┌───────┐ ┌────────┐
                   │Open   │ │Error   │
                   │Dash   │ │Message │
                   │board  │ └────────┘
                   └───────┘
```

---

## 🎯 Exception Handling Pattern

```
User Action
    │
    ▼
┌─────────────┐
│ try {       │
│   // Code   │
│ }           │
└──────┬──────┘
       │
    ┌──┴──────────────────────┐
    │                         │
SUCCESS                   EXCEPTION
    │                         │
    ▼                         ▼
┌──────────────┐      ┌──────────────────┐
│ Update UI    │      │ catch(Exception) │
│ Show Success │      │ Show Error Dialog│
│ Reload Data  │      │ getMessage()     │
└──────────────┘      └──────────────────┘
```

---

## 📋 Validation Pattern

```
Input from Form
    │
    ▼
┌──────────────┐
│ .trim()      │─── Remove spaces
└──────┬───────┘
       │
       ▼
┌──────────────────┐
│ .isEmpty() ?     │──YES──┐
└──────┬───────────┘       │
       NO                  │
       │                   │
       ▼                   │
┌──────────────────┐       │
│ isValidEmail() ? │       │
│ isValidPhone() ? │───NO──┤
└──────┬───────────┘       │
       YES                 │
       │                   │
       ▼                   ▼
   ✓ VALID          ✗ INVALID
       │                   │
       ▼                   ▼
   Call Service      Show Error
                   & Clear Field
```

---

## 🚀 Typical Button Click Flow

```
User clicks button
    │
    ▼
┌──────────────────────┐
│ btnActionPerformed() │
└──────────┬───────────┘
           │
           ▼
┌─────────────────────┐
│ Get Input from Form │
│ text1, text2, etc   │
└──────────┬──────────┘
           │
           ▼
┌──────────────────────┐
│ Validate Input       │
│ if (input.isEmpty()) │─NO──┐
│   return             │     │
└──────────┬───────────┘     │
          YES                │
           │                 │
           ▼                 │
┌──────────────────────┐     │
│ Create Object        │     │
│ new PhongTro()       │     │
└──────────┬───────────┘     │
           │                 │
           ▼                 │
┌──────────────────────┐     │
│ try {                │     │
│ service.add()        │     │
│ } catch (Exception)  │     │
└──────────┬───────────┘     │
           │                 │
    ┌──────┴──────────┐      │
    │                 │      │
 SUCCESS          EXCEPTION  │
    │                 │      │
    ▼                 ▼      ▼
┌─────────┐    ┌──────────┐ ┌────────┐
│SUCCESS  │    │ERROR MSG │ │ERROR   │
│Reload   │    │Show Error│ │MSG     │
│Clear    │    │Dialog    │ │Show    │
└─────────┘    └──────────┘ └────────┘
```

---

## 💾 Data Flow: Add Room

```
┌─────────────────────────────────────┐
│ 1. Admin clicks "Add Room" button    │
└──────────────┬──────────────────────┘
               │
               ▼
┌─────────────────────────────────────┐
│ 2. btnAddRoomActionPerformed()       │
│    Gets data from form fields       │
│    - maPhong: "P101"                │
│    - loaiPhong: "Single"            │
│    - giaPhong: 5000000              │
└──────────────┬──────────────────────┘
               │
               ▼
┌─────────────────────────────────────┐
│ 3. Validate input                   │
│    Check for empty fields           │
│    Check types are correct          │
└──────────────┬──────────────────────┘
               │
               ▼
┌─────────────────────────────────────┐
│ 4. Create PhongTro object           │
│    room.setMaPhong("P101")          │
│    room.setLoaiPhong("Single")      │
│    room.setGiaPhong(5000000)        │
└──────────────┬──────────────────────┘
               │
               ▼
┌─────────────────────────────────────┐
│ 5. Call service layer               │
│    phongTroService.addRoom(room)    │
└──────────────┬──────────────────────┘
               │
               ▼
┌─────────────────────────────────────┐
│ 6. Service validates business logic │
│    - Check if room already exists   │
│    - Validate price > 0             │
│    - Validate type is valid         │
└──────────────┬──────────────────────┘
               │
               ▼
┌─────────────────────────────────────┐
│ 7. Service calls DAO                │
│    phongTroDAO.insert(room)         │
└──────────────┬──────────────────────┘
               │
               ▼
┌─────────────────────────────────────┐
│ 8. DAO executes SQL                 │
│    INSERT INTO PhongTro VALUES(...) │
└──────────────┬──────────────────────┘
               │
               ▼
┌─────────────────────────────────────┐
│ 9. Database adds record             │
│    1 row inserted                   │
└──────────────┬──────────────────────┘
               │
               ▼
┌─────────────────────────────────────┐
│ 10. Return to GUI                   │
│     Show success message             │
│     loadAllRooms() to refresh       │
│     JTable updated with new room    │
└──────────────┬──────────────────────┘
               │
               ▼
          ✓ COMPLETE
```

---

**These diagrams show the complete flow and patterns!**
