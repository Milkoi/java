package GUI;

import Services.AuthenticationService;
import java.awt.Color;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.regex.Pattern;
import javax.swing.BorderFactory;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.border.Border;

public class Chutro_Signup extends javax.swing.JFrame {
    
    private AuthenticationService authService;
    private static final String USERNAME_REGEX = "^[a-zA-Z0-9_]{5,20}$";
    
    // Email: Chuẩn RFC 5322 (cơ bản)
    private static final String EMAIL_REGEX = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
    
    // Password: Tối thiểu 8 ký tự, ít nhất 1 chữ cái và 1 số (Bạn có thể thêm ký tự đặc biệt nếu muốn khó hơn)
    private static final String PASSWORD_REGEX = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d@$!%*#?&]{8,}$";

    // Border mặc định và Border thông báo trạng thái
    private final Border defaultBorder = BorderFactory.createLineBorder(Color.GRAY);
    private final Border errorBorder = BorderFactory.createLineBorder(Color.RED, 1);
    private final Border successBorder = BorderFactory.createLineBorder(new Color(46, 204, 113), 1);
    public Chutro_Signup() {
        super("Chủ Trọ Đăng ký");
        initComponents();
        this.authService = new AuthenticationService();
        setupActionListeners();
        setupRealTimeValidation(); // Gọi hàm kiểm tra realtime
        setLocationRelativeTo(null);
        setResizable(false);
    }
    
    /**
     * Setup action listeners for buttons
     */
    private void setupActionListeners() {
        // Signup button
        btn_dangky.addActionListener(evt -> handleSignup());
        
        // Hỗ trợ phím ENTER để gọi hàm đăng ký (UX tốt hơn)
        this.getRootPane().setDefaultButton(btn_dangky);
        
        // Exit button
        btn_Thoat.addActionListener(evt -> {
            Overview overview = new Overview();
            overview.setVisible(true);
            this.dispose();
        });
        
        // Login link button
        lbl_dangnhap.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        lbl_dangnhap.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                Chutro_Login loginFrame = new Chutro_Login();
                loginFrame.setVisible(true);
                Chutro_Signup.this.dispose();
            }
        });
        
        // Show/hide password checkbox
        jCheckBox12.addActionListener(evt -> togglePasswordVisibility());
    }
    private void setupRealTimeValidation() {
        // Validate Username khi gõ
        addValidationListener(tendangnhap, USERNAME_REGEX, "Tên đăng nhập: 5-20 ký tự, không dấu cách, không ký tự đặc biệt.");

        // Validate Email khi gõ
        addValidationListener(email, EMAIL_REGEX, "Email không đúng định dạng.");

        // Validate Password khi gõ
        jPasswordField1_nhapmk.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String pw = new String(jPasswordField1_nhapmk.getPassword());
                if (Pattern.matches(PASSWORD_REGEX, pw)) {
                    jPasswordField1_nhapmk.setBorder(successBorder);
                    jPasswordField1_nhapmk.setToolTipText("Mật khẩu hợp lệ");
                } else {
                    jPasswordField1_nhapmk.setBorder(errorBorder);
                    jPasswordField1_nhapmk.setToolTipText("Tối thiểu 8 ký tự, bao gồm chữ và số.");
                }
                checkPasswordMatch(); // Kiểm tra khớp mật khẩu ngay khi gõ password chính
            }
        });

        // Validate Confirm Password khi gõ
        jPasswordField2_nhaplaimk.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                checkPasswordMatch();
            }
        });
    }

    // Hàm phụ trợ để gắn sự kiện cho TextField
    private void addValidationListener(JTextField field, String regex, String errorMsg) {
        field.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String text = field.getText().trim();
                if (Pattern.matches(regex, text)) {
                    field.setBorder(successBorder);
                    field.setToolTipText("Hợp lệ");
                } else {
                    field.setBorder(errorBorder);
                    field.setToolTipText(errorMsg); // Hiển thị lỗi khi di chuột vào
                }
            }
        });
    }

    // Hàm kiểm tra 2 mật khẩu có khớp nhau không
    private void checkPasswordMatch() {
        String pw1 = new String(jPasswordField1_nhapmk.getPassword());
        String pw2 = new String(jPasswordField2_nhaplaimk.getPassword());

        if (!pw2.isEmpty()) {
            if (pw1.equals(pw2)) {
                jPasswordField2_nhaplaimk.setBorder(successBorder);
            } else {
                jPasswordField2_nhaplaimk.setBorder(errorBorder);
                jPasswordField2_nhaplaimk.setToolTipText("Mật khẩu nhập lại không khớp.");
            }
        }
    }
    
    private void togglePasswordVisibility() {
        if (jCheckBox12.isSelected()) {
            jPasswordField1_nhapmk.setEchoChar((char) 0);
            jPasswordField2_nhaplaimk.setEchoChar((char) 0);
        } else {
            jPasswordField1_nhapmk.setEchoChar('•');
            jPasswordField2_nhaplaimk.setEchoChar('•');
        }
    }
    
    /**
     * Handle signup process
     */
    private void handleSignup() {
        String emailText = email.getText().trim();
        String username = tendangnhap.getText().trim();
        String password = new String(jPasswordField1_nhapmk.getPassword()).trim();
        String confirmPassword = new String(jPasswordField2_nhaplaimk.getPassword()).trim();
        
        // --- 3. KIỂM TRA LOGIC CHẶT CHẼ ---
        
        // Check rỗng
        if (emailText.isEmpty() || username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            showMessage("Vui lòng điền đầy đủ tất cả các trường!", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Check Regex Username
        if (!Pattern.matches(USERNAME_REGEX, username)) {
            showMessage("Tên đăng nhập không hợp lệ!\n(5-20 ký tự, viết liền không dấu, không ký tự đặc biệt)", JOptionPane.WARNING_MESSAGE);
            tendangnhap.requestFocus();
            return;
        }
        
        // Check Regex Email
        if (!Pattern.matches(EMAIL_REGEX, emailText)) {
            showMessage("Email không đúng định dạng (ví dụ: abc@gmail.com)!", JOptionPane.WARNING_MESSAGE);
            email.requestFocus();
            return;
        }

        // Check Regex Password (Độ mạnh mật khẩu)
        if (!Pattern.matches(PASSWORD_REGEX, password)) {
            showMessage("Mật khẩu quá yếu!\nYêu cầu: Tối thiểu 8 ký tự, bao gồm ít nhất 1 chữ cái và 1 số.", JOptionPane.WARNING_MESSAGE);
            jPasswordField1_nhapmk.requestFocus();
            return;
        }
        
        // Check khớp mật khẩu
        if (!password.equals(confirmPassword)) {
            showMessage("Mật khẩu nhập lại không khớp!", JOptionPane.ERROR_MESSAGE);
            jPasswordField2_nhaplaimk.setText("");
            jPasswordField2_nhaplaimk.requestFocus();
            return;
        }
        
        // Gọi Service
        try {
            boolean success = authService.registerChutro(username, password, emailText, "CHUTRO");
            
            if (success) {
                showMessage("Đăng ký thành công! Vui lòng đăng nhập.", JOptionPane.INFORMATION_MESSAGE);
                Chutro_Login loginFrame = new Chutro_Login();
                loginFrame.setVisible(true);
                this.dispose();
            } else {
                showMessage("Đăng ký thất bại! Tên đăng nhập hoặc Email có thể đã tồn tại.", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            showMessage("Lỗi hệ thống: " + ex.getMessage(), JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    private void showMessage(String msg, int type) {
        JOptionPane.showMessageDialog(this, msg, "Thông báo", type);
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        // [Giữ nguyên toàn bộ UI components từ code gốc]
        // Chỉ cần thay đổi các action listeners ở setupActionListeners()
        
        jPanel1 = new javax.swing.JPanel();
        jPanel8 = new javax.swing.JPanel();
        jLabel78 = new javax.swing.JLabel();
        jLabel79 = new javax.swing.JLabel();
        jLabel80 = new javax.swing.JLabel();
        tendangnhap = new javax.swing.JTextField();
        btn_Thoat = new javax.swing.JButton();
        jLabel81 = new javax.swing.JLabel();
        email = new javax.swing.JTextField();
        jLabel82 = new javax.swing.JLabel();
        jCheckBox12 = new javax.swing.JCheckBox();
        btn_dangky = new javax.swing.JButton();
        jLabel_dacotaikhoan = new javax.swing.JLabel();
        lbl_dangnhap = new javax.swing.JLabel();
        jPasswordField1_nhapmk = new javax.swing.JPasswordField();
        jPasswordField2_nhaplaimk = new javax.swing.JPasswordField();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(255, 204, 204));
        jPanel1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jPanel8.setBackground(new java.awt.Color(255, 255, 255));
        jPanel8.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jLabel78.setFont(new java.awt.Font("Times New Roman", 1, 22));
        jLabel78.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel78.setText("ĐĂNG KÝ");

        jLabel79.setFont(new java.awt.Font("Times New Roman", 0, 16));
        jLabel79.setText("Tên đăng nhập: ");

        jLabel80.setFont(new java.awt.Font("Times New Roman", 0, 16));
        jLabel80.setText("Mật khẩu: ");

        tendangnhap.setFont(new java.awt.Font("Times New Roman", 0, 14));

        btn_Thoat.setFont(new java.awt.Font("Times New Roman", 0, 16));
        btn_Thoat.setText("Thoát");
        btn_Thoat.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));

        jLabel81.setFont(new java.awt.Font("Times New Roman", 0, 16));
        jLabel81.setText("Email: ");

        email.setFont(new java.awt.Font("Times New Roman", 0, 14));

        jLabel82.setFont(new java.awt.Font("Times New Roman", 0, 16));
        jLabel82.setText("Nhập lại mật khẩu: ");

        jCheckBox12.setSelected(true);
        jCheckBox12.setText("Hiển thị mật khẩu");

        btn_dangky.setFont(new java.awt.Font("Times New Roman", 0, 16));
        btn_dangky.setText("Đăng ký");
        btn_dangky.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));

        jLabel_dacotaikhoan.setFont(new java.awt.Font("Segoe UI", 0, 16));
        jLabel_dacotaikhoan.setText("Đã có tài khoản?");

        lbl_dangnhap.setFont(new java.awt.Font("Times New Roman", 1, 16));
        lbl_dangnhap.setForeground(new java.awt.Color(0, 0, 102));
        lbl_dangnhap.setText("Đăng nhập");

        jPasswordField1_nhapmk.setFont(new java.awt.Font("Times New Roman", 0, 14));
        jPasswordField2_nhaplaimk.setFont(new java.awt.Font("Times New Roman", 0, 14));

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addGap(50, 50, 50)
                .addComponent(jLabel78, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel81)
                    .addComponent(jLabel79)
                    .addComponent(jLabel80)
                    .addComponent(jLabel82))
                .addGap(30, 30, 30)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(email, javax.swing.GroupLayout.DEFAULT_SIZE, 250, Short.MAX_VALUE)
                    .addComponent(tendangnhap, javax.swing.GroupLayout.DEFAULT_SIZE, 250, Short.MAX_VALUE)
                    .addComponent(jPasswordField1_nhapmk, javax.swing.GroupLayout.DEFAULT_SIZE, 250, Short.MAX_VALUE)
                    .addComponent(jPasswordField2_nhaplaimk, javax.swing.GroupLayout.DEFAULT_SIZE, 250, Short.MAX_VALUE))
                .addGap(30, 30, 30))
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addGap(80, 80, 80)
                .addComponent(jCheckBox12)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addGap(60, 60, 60)
                .addComponent(btn_dangky, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(50, 50, 50)
                .addComponent(btn_Thoat, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addGap(100, 100, 100)
                .addComponent(jLabel_dacotaikhoan)
                .addGap(10, 10, 10)
                .addComponent(lbl_dangnhap)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(jLabel78, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel81)
                    .addComponent(email, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(15, 15, 15)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel79)
                    .addComponent(tendangnhap, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(15, 15, 15)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel80)
                    .addComponent(jPasswordField1_nhapmk, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(15, 15, 15)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel82)
                    .addComponent(jPasswordField2_nhaplaimk, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addComponent(jCheckBox12)
                .addGap(20, 20, 20)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_dangky, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_Thoat, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(20, 20, 20)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel_dacotaikhoan)
                    .addComponent(lbl_dangnhap))
                .addContainerGap(20, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(jPanel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(30, 30, 30))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(jPanel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(30, 30, 30))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new Chutro_Signup().setVisible(true));
    }

    private javax.swing.JButton btn_Thoat;
    private javax.swing.JButton btn_dangky;
    private javax.swing.JCheckBox jCheckBox12;
    private javax.swing.JLabel jLabel78;
    private javax.swing.JLabel jLabel79;
    private javax.swing.JLabel jLabel80;
    private javax.swing.JLabel jLabel81;
    private javax.swing.JLabel jLabel82;
    private javax.swing.JLabel jLabel_dacotaikhoan;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPasswordField jPasswordField1_nhapmk;
    private javax.swing.JPasswordField jPasswordField2_nhaplaimk;
    private javax.swing.JLabel lbl_dangnhap;
    private javax.swing.JTextField email;
    private javax.swing.JTextField tendangnhap;
}