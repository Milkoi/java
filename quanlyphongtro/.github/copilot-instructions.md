# AI Coding Agent Instructions - Quản Lý Phòng Trọ

## Project Overview
**Quản Lý Phòng Trọ** (Rental Property Management) is a Java Swing GUI application implementing a 3-tier architecture for managing rental properties. The system supports two user roles: **Admin** (Chủ Trọ) and **Customers** (Quản Trị Viên), with authentication, dashboard management, and rental operations.

**Status**: Phase 1 complete (authentication system). Phase 2 in progress (dashboards).  
**Technology**: Java 21, Swing GUI, SQL Server 2019, NetBeans IDE

---

## Architecture: 3-Tier Pattern

### Critical to Understand
```
GUI Layer (Swing JFrames)
    ↓ (calls) ↓
Service Layer (Business Logic)
    ↓ (calls) ↓
DAO Layer (Database Access)
    ↓ (calls) ↓
Database (SQL Server)
```

**Key Principle**: GUI never directly accesses database. Always use Service → DAO chain.

### File Organization
```
src/
├─ GUI/              # Swing frames & panels (never modify .form generated code)
├─ Services/         # Business logic (public methods returning models)
├─ DAO/              # Database CRUD (execute SQL, return typed objects)
├─ Models/           # Data classes (getters/setters only)
├─ Database/         # Connection config (Connectdatabase.getConnection())
└─ images/           # UI resources

build/classes/       # Compiled output (auto-generated)
lib/                 # JDBC driver & dependencies
```

---

## GUI Layer Conventions

### JFrame Structure (Critical Pattern)
**Every GUI file follows this structure** (see `Admin_login.java` as reference):

1. **Private Services in Field**
   ```java
   private AuthenticationService authService;  // Instantiate in constructor
   ```

2. **Constructor with Setup**
   ```java
   public Admin_login() {
       super("Admin-Đăng nhập");
       initComponents();  // NetBeans-generated UI
       this.authService = new AuthenticationService();
       setupActionListeners();  // Manual listeners (outside initComponents)
       setLocationRelativeTo(null);
       setResizable(false);
   }
   ```

3. **Action Listeners Setup** (NOT in initComponents block)
   ```java
   private void setupActionListeners() {
       btnLogin.addActionListener(evt -> handleLogin());
       btnExit.addActionListener(evt -> {
           FrameA frameA = new FrameA();
           frameA.setVisible(true);
           this.dispose();
       });
   }
   ```

4. **Validation & Service Call Pattern**
   ```java
   private void handleLogin() {
       String username = txbUsername.getText().trim();
       
       // Always validate before service call
       if (username.isEmpty()) {
           JOptionPane.showMessageDialog(this, "Vui lòng điền..!", "Lỗi", JOptionPane.ERROR_MESSAGE);
           return;
       }
       
       try {
           TaiKhoan user = authService.login(username, password);
           if (user != null) {
               // Check role before navigation
               if (authService.isAdmin(user)) {
                   Admin_Dashboard adminDash = new Admin_Dashboard(user);
                   adminDash.setVisible(true);
                   this.dispose();
               }
           }
       } catch (Exception ex) {
           JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
       }
   }
   ```

### Important: NetBeans Form Editor
- `initComponents()` is auto-generated between `//GEN-BEGIN` and `//GEN-END` comments
- **NEVER** manually edit these sections—they get overwritten
- Write custom listeners in `setupActionListeners()` outside the generated blocks
- Use component names from `.form` file (e.g., `txbUsername`, not generic `jTextField1`)

### JTable Population Pattern
```java
private void loadData() {
    try {
        List<Model> data = service.getAll();
        DefaultTableModel model = new DefaultTableModel(columnNames, 0);
        
        for (Model item : data) {
            model.addRow(new Object[]{item.getId(), item.getName(), ...});
        }
        
        jTable1.setModel(model);
    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, "Lỗi load dữ liệu: " + ex.getMessage(), 
            "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}
```

---

## Service Layer Conventions

### Method Signatures (Reference from `AuthenticationService.java`)
- **Always return typed objects** (not raw ResultSet): `TaiKhoan`, `PhongTro`, `List<HoaDon>`
- **Always throw `SQLException`**: Let caller handle GUI popups
- **Input validation**: Check for null/empty before DAO call
- **Boolean returns** for CRUD: `insert()`, `update()`, `delete()` return `boolean`

```java
public TaiKhoan login(String username, String password) throws SQLException {
    if (username == null || username.isEmpty()) {
        throw new IllegalArgumentException("Username cannot be null or empty");
    }
    return taiKhoanDAO.login(username, password);  // DAO returns model
}

public List<PhongTro> getAllRooms() throws SQLException {
    return phongTroDAO.getAll();  // Return typed list
}

public boolean addRoom(PhongTro room) throws SQLException {
    return phongTroDAO.insert(room);  // Boolean for CRUD
}
```

---

## DAO Layer Conventions

### SQL Patterns (Reference from `TaiKhoanDAO.java`)
- **Use PreparedStatement** for all queries (prevents SQL injection)
- **Column names**: Wrapped in brackets `[Tên đăng nhập]` (Vietnamese characters)
- **Try-with-resources**: Auto-close connections/statements

```java
public TaiKhoan getById(String tenDangNhap) throws SQLException {
    String sql = "SELECT [Tên đăng nhập], [Mật khẩu], [vai_tro], [ma_khach_thue] " +
                 "FROM tai_khoan WHERE [Tên đăng nhập] = ?";
    
    try (Connection conn = Connectdatabase.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        
        pstmt.setString(1, tenDangNhap);
        try (ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                return new TaiKhoan(rs.getString("Tên đăng nhập"), ...);
            }
        }
    }
    return null;
}
```

### CRUD Return Types
- `insert/update/delete`: Return `boolean` (success/failure)
- `getById/getAll`: Return model or `List<Model>`

---

## Database Connection

### Connectdatabase.getConnection()
```java
// Called in every DAO try-with-resources
try (Connection conn = Connectdatabase.getConnection();
     PreparedStatement pstmt = conn.prepareStatement(sql)) {
    // Use conn
}
```

**Configuration** (in `Connectdatabase.java`):
- **Server**: `DESKTOP-MHUPPS6\SQLEXPRESS` (Windows auth)
- **Database**: `QuanLyPhongTro2`
- **Driver**: SQL Server JDBC (jar in `lib/`)

---

## Model Classes

All models live in `Models/` package with standard structure:
```java
public class TaiKhoan {
    private String tenDangNhap;
    private String matKhau;
    private String vaiTro;  // "admin" or "khach"
    private String maKhachThue;
    
    // Constructors, getters, setters (auto-generated by IDE)
}
```

**Vietnamese Field Names** are intentional—they match database column names exactly.

---

## Common Workflows

### Adding a New Feature (e.g., Delete Room)

1. **Add DAO method** (`PhongTroDAO.java`)
   ```java
   public boolean delete(String maPhong) throws SQLException {
       String sql = "DELETE FROM phong_tro WHERE [ma_phong] = ?";
       try (Connection conn = Connectdatabase.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {
           pstmt.setString(1, maPhong);
           return pstmt.executeUpdate() > 0;
       }
   }
   ```

2. **Add Service method** (`PhongTroService.java`)
   ```java
   public boolean deleteRoom(String maPhong) throws SQLException {
       return phongTroDAO.delete(maPhong);
   }
   ```

3. **Add GUI handler** (in relevant JFrame)
   ```java
   private void deleteRoom() {
       int selectedRow = jTablePhong.getSelectedRow();
       if (selectedRow < 0) {
           JOptionPane.showMessageDialog(this, "Chọn phòng để xóa!");
           return;
       }
       
       String maPhong = (String) jTablePhong.getValueAt(selectedRow, 0);
       int confirm = JOptionPane.showConfirmDialog(this, "Xóa phòng này?", "Xác nhận", 
           JOptionPane.YES_NO_OPTION);
       
       if (confirm == JOptionPane.YES_OPTION) {
           try {
               phongTroService.deleteRoom(maPhong);
               JOptionPane.showMessageDialog(this, "Xóa thành công!", "Thành công", 
                   JOptionPane.INFORMATION_MESSAGE);
               loadPhongTroData();  // Refresh table
           } catch (SQLException ex) {
               JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage(), "Lỗi", 
                   JOptionPane.ERROR_MESSAGE);
           }
       }
   }
   ```

### Adding to ComboBox with Service Data
```java
private void loadComboBoxData() {
    try {
        List<PhongTro> rooms = phongTroService.getAllRooms();
        jComboBoxPhong.removeAllItems();
        for (PhongTro room : rooms) {
            jComboBoxPhong.addItem(room.getMaPhong() + " - " + room.getTenPhong());
        }
    } catch (SQLException ex) {
        ex.printStackTrace();
    }
}
```

---

## Build & Run Commands

### Compile (Single File)
```bash
javac -d "build\classes" -source 21 -target 21 ^
  -cp "lib\mssql-jdbc-13.2.1.jre11.jar" ^
  -sourcepath "src" "src\GUI\Admin_login.java"
```

### Compile All
```bash
javac -d "build\classes" -source 21 -target 21 ^
  -cp "lib\mssql-jdbc-13.2.1.jre11.jar" ^
  src\GUI\*.java src\Services\*.java src\DAO\*.java src\Models\*.java src\Database\*.java
```

### Run Application
```bash
java -cp "build\classes;lib\mssql-jdbc-13.2.1.jre11.jar" GUI.Overview
```

### Or Use Batch File
```bash
run.bat
```

---

## Language & Localization

- **UI Labels**: Vietnamese (e.g., "Đăng nhập", "Vui lòng điền...")
- **Logging/Errors**: English comments + Vietnamese console output
- **Database**: SQL keywords in English; column/table names in Vietnamese

---

## Error Handling Pattern

Always in this order:
```java
try {
    Object result = service.method();  // Throws SQLException
    // Success handling
} catch (IllegalArgumentException ex) {
    // Business logic violations (from Service validation)
    JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
} catch (SQLException ex) {
    // Database errors
    JOptionPane.showMessageDialog(this, "Lỗi kết nối cơ sở dữ liệu: " + ex.getMessage(), 
        "Lỗi", JOptionPane.ERROR_MESSAGE);
} catch (Exception ex) {
    // Unexpected
    ex.printStackTrace();
}
```

---

## Key Files & Their Purpose

| File | Purpose | When to Edit |
|------|---------|-------------|
| `src/GUI/*.java` | Swing frames | Adding UI features, button handlers |
| `src/Services/*.java` | Business logic | Adding validation, business rules |
| `src/DAO/*.java` | Database queries | Adding/modifying SQL operations |
| `src/Models/*.java` | Data classes | Adding model fields (rarely) |
| `Connectdatabase.java` | DB config | Changing server/database (production only) |
| `.form` files (NetBeans) | UI layout | Visual design (use IDE editor) |

---

## Phase 2 Priorities

Current work focuses on:
1. **Admin_Dashboard** (4 tabs: Phòng Trọ, Khách Thuê, Doanh Thu, Báo Cáo)
2. **Customer_Dashboard** (complete implementation)
3. **Report generation** panels

Reference existing `PhongTroService`, `KhachThueService`, `HoaDonService` when implementing.

---

## When Stuck

1. **"How do I query X?"** → See `TaiKhoanDAO.java` SQL patterns
2. **"How do I update UI from service?"** → See `Admin_login.handleLogin()` exception handling
3. **"How do I populate JTable?"** → See Phase 2 dashboard examples in PHASE_2_TODO.md
4. **"What's the database schema?"** → Check `src/Database/QuanLyPhongTro2.sql`

---

## Java Version & Tools
- **Java**: 21 LTS (configured in `nbproject/project.properties`)
- **IDE**: NetBeans (respects `.form` files)
- **Build**: Ant (via NetBeans) or `javac` directly
- **Database**: SQL Server 2019 with Windows authentication
