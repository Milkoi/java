# Quick Reference - GUI 3-Tier Integration

## 📋 Tóm tắt nhanh

### 1️⃣ Imports bắt buộc
```java
import Services.*;
import Models.*;
import javax.swing.*;
import java.util.List;
```

### 2️⃣ Khai báo Services
```java
private AuthenticationService authService;
private PhongTroService phongTroService;
private KhachThueService khachThueService;
private HoaDonService hoaDonService;
```

### 3️⃣ Khởi tạo Services
```java
public ClassName(TaiKhoan account) {
    initComponents(); // Từ Form Editor
    this.currentAccount = account;
    
    // Khởi tạo services
    try {
        authService = new AuthenticationService();
        phongTroService = new PhongTroService();
        khachThueService = new KhachThueService();
        hoaDonService = new HoaDonService();
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage());
    }
}
```

### 4️⃣ Validate Input
```java
String input = jTextField.getText().trim();

if (input.isEmpty()) {
    JOptionPane.showMessageDialog(this, "Không được để trống");
    return;
}
```

### 5️⃣ Gọi Service & Handle Exception
```java
try {
    List<PhongTro> rooms = phongTroService.getAvailableRooms();
    // Xử lý kết quả
} catch (Exception e) {
    JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage());
}
```

### 6️⃣ Populate JTable
```java
java.util.List<PhongTro> rooms = phongTroService.getAvailableRooms();
javax.swing.table.DefaultTableModel model = 
    (javax.swing.table.DefaultTableModel) jTable_rooms.getModel();
model.setRowCount(0); // Clear

for (PhongTro room : rooms) {
    model.addRow(new Object[]{
        room.getMaPhong(),
        room.getLoaiPhong(),
        room.getDienTich(),
        room.getGiaPhong()
    });
}
```

### 7️⃣ Mở Form mới & Đóng form cũ
```java
// Mở form mới
NewForm newForm = new NewForm(data);
newForm.setVisible(true);

// Đóng form hiện tại
this.dispose();
```

### 8️⃣ Xác nhận Dialog
```java
int result = JOptionPane.showConfirmDialog(this, 
    "Bạn chắc chắn?", 
    "Xác nhận", 
    JOptionPane.YES_NO_OPTION);

if (result == JOptionPane.YES_OPTION) {
    // Thực hiện action
}
```

---

## 🔄 Workflow chính

### Đăng nhập:
```
1. User nhập username/password
2. Gọi: authService.login(username, password)
3. Trả về: TaiKhoan object hoặc null
4. Kiểm tra: isAdmin() hoặc isCustomer()
5. Mở Dashboard tương ứng
```

### Xem danh sách:
```
1. Gọi: phongTroService.getAvailableRooms()
2. Trả về: List<PhongTro>
3. Loop & thêm vào JTable
```

### Thêm dữ liệu:
```
1. Lấy input từ form
2. Validate
3. Tạo object (PhongTro, KhachThue, v.v.)
4. Gọi: service.add...()
5. Reload danh sách
```

### Xóa dữ liệu:
```
1. Chọn row từ JTable
2. Xác nhận: JOptionPane.showConfirmDialog()
3. Lấy ID từ row
4. Gọi: service.delete...()
5. Reload danh sách
```

---

## 🎯 Hàm tiện ích

### Show Message
```java
// Error
JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage(), "Lỗi", 
    JOptionPane.ERROR_MESSAGE);

// Success
JOptionPane.showMessageDialog(this, "Thành công!", "OK", 
    JOptionPane.INFORMATION_MESSAGE);

// Warning
JOptionPane.showMessageDialog(this, "Cảnh báo!", "Cảnh báo", 
    JOptionPane.WARNING_MESSAGE);
```

### Lấy dữ liệu từ JTable
```java
int selectedRow = jTable.getSelectedRow();
if (selectedRow == -1) {
    JOptionPane.showMessageDialog(this, "Vui lòng chọn một row");
    return;
}

String value = (String) jTable.getValueAt(selectedRow, 0);
int intValue = (Integer) jTable.getValueAt(selectedRow, 1);
```

### Clear TextField
```java
jTextField_username.setText("");
jPasswordField_password.setText("");
```

### Disable/Enable button
```java
btnDelete.setEnabled(false);
btnDelete.setEnabled(true);
```

---

## ❌ Sai cách & ✅ Cách đúng

### ❌ KHÔNG làm cách này:
```java
// Gọi DAO trực tiếp
PhongTroDAO dao = new PhongTroDAO();
List<PhongTro> rooms = dao.getAll();

// Exception không được handle
authService.login(username, password);

// Không trim input
String name = jTextField_name.getText();
if (name.equals("")) { } // SAITRIM!

// Không check null
String value = jTable.getValueAt(row, 0).toString(); // Có thể NPE
```

### ✅ CÓ NÊN làm:
```java
// Gọi qua Service
PhongTroService service = new PhongTroService();
List<PhongTro> rooms = service.getAvailableRooms();

// Handle exception
try {
    authService.login(username, password);
} catch (Exception e) {
    JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage());
}

// Trim & check
String name = jTextField_name.getText().trim();
if (name.isEmpty()) { }

// Check null
Object value = jTable.getValueAt(row, 0);
if (value != null) {
    String text = value.toString();
}
```

---

## 📝 Checklist trước khi commit

- [ ] Tất cả imports đúng (Services.*, Models.*)
- [ ] Có khởi tạo Services trong constructor
- [ ] Tất cả exception được catch
- [ ] Input được trim() & validate
- [ ] JTable được populate từ Service
- [ ] Sau khi add/update/delete → reload dữ liệu
- [ ] Confirm dialog cho delete
- [ ] Hiển thị success/error message
- [ ] Form mở/đóng được đúng cách
- [ ] Null check trước khi sử dụng

---

## 🚀 Lệnh Compile & Run

```bash
# Compile một file
javac -d "build\classes" -source 25 -target 25 ^
  -cp "lib\mssql-jdbc-13.2.1.jre11.jar" ^
  -sourcepath "src" "src\GUI\Overview.java"

# Compile tất cả GUI
javac -d "build\classes" -source 25 -target 25 ^
  -cp "lib\mssql-jdbc-13.2.1.jre11.jar" ^
  -sourcepath "src" src\GUI\*.java

# Run ứng dụng
java -cp "build\classes;lib\mssql-jdbc-13.2.1.jre11.jar" ^
  "-Djava.library.path=lib" ^
  "--enable-native-access=ALL-UNNAMED" ^
  quanlyphongtro.cam.QuanlyphongtroCam
```

---

## 🔗 Service Methods Reference

### AuthenticationService
```java
TaiKhoan login(String username, String password)
void register(String username, String password, KhachThue tenant)
void changePassword(String username, String oldPassword, String newPassword)
boolean usernameExists(String username)
boolean isAdmin()
boolean isCustomer()
```

### PhongTroService
```java
List<PhongTro> getAllRooms()
List<PhongTro> getAvailableRooms()
PhongTro getRoomById(String maPhong)
void addRoom(PhongTro room)
void updateRoom(PhongTro room)
void deleteRoom(String maPhong)
int getAvailableRoomsCount()
int getRentedRoomsCount()
```

### KhachThueService
```java
List<KhachThue> getAllTenants()
KhachThue getTenantById(String maKhachThue)
void addTenant(KhachThue tenant)
void updateTenant(KhachThue tenant)
void deleteTenant(String maKhachThue)
List<KhachThue> getTenantsByRoom(String maPhong)
int getTotalTenantsCount()
```

### HoaDonService
```java
List<HoaDon> getAllInvoices()
HoaDon getInvoiceById(String maHoaDon)
void createInvoice(HoaDon invoice)
void updateInvoice(HoaDon invoice)
void deleteInvoice(String maHoaDon)
List<HoaDon> getInvoicesByRoom(String maPhong)
void markAsPaid(String maHoaDon)
double calculateTotal(String maHoaDon)
int getPendingInvoicesCount()
```

---

**Hãy sử dụng các hàm này từ Service, đừng gọi DAO trực tiếp!**
