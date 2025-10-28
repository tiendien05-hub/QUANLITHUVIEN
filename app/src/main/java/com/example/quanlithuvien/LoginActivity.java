package com.example.quanlithuvien;

import android.content.Intent;
import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Màn đăng nhập dùng JDBC trực tiếp tới SQL Server.
 * Yêu cầu:
 *  - TaiKhoanDAO, Session, ConnectionHelper, DBConfig cùng package com.example.quanlithuvien
 *  - layout: res/layout/activity_login.xml có các id: edtUsername, edtPassword, cbRemember, btnLogin, tvStatus
 */
public class LoginActivity extends AppCompatActivity {

    private EditText edtUsername, edtPassword;
    private CheckBox cbRemember;
    private TextView tvStatus;
    private Button btnLogin;

    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private TaiKhoanDAO dao;
    private Session session;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_login);

        // init
        dao = new TaiKhoanDAO();
        session = new Session(this);

        // Nếu đã ghi nhớ -> vào thẳng màn theo vai trò
        if (session.isRemembered() && session.getUsername() != null) {
            goHome();
            return;
        }

        // bind views
        edtUsername = findViewById(R.id.edtUsername);
        edtPassword = findViewById(R.id.edtPassword);
        cbRemember  = findViewById(R.id.cbRemember);
        tvStatus    = findViewById(R.id.tvStatus);
        btnLogin    = findViewById(R.id.btnLogin);

        // Enter trên bàn phím sẽ submit
        edtPassword.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                btnLogin.performClick();
                return true;
            }
            return false;
        });

        btnLogin.setOnClickListener(v -> doLogin());
    }

    private void doLogin() {
        final String u = edtUsername.getText().toString().trim();
        final String p = edtPassword.getText().toString().trim();

        // validate nhẹ
        if (u.isEmpty()) { edtUsername.setError("Nhập tên đăng nhập"); edtUsername.requestFocus(); return; }
        if (p.isEmpty()) { edtPassword.setError("Nhập mật khẩu"); edtPassword.requestFocus(); return; }

        tvStatus.setText("Đang kiểm tra...");
        btnLogin.setEnabled(false);

        io.execute(() -> {
            try {
                TaiKhoan tk = dao.login(u, p);
                runOnUiThread(() -> {
                    btnLogin.setEnabled(true);
                    if (tk == null) {
                        tvStatus.setText("Sai tài khoản hoặc mật khẩu");
                        Toast.makeText(this, "Đăng nhập thất bại", Toast.LENGTH_SHORT).show();
                    } else {
                        session.saveUser(
                                tk.getMaTK(),
                                tk.getTenDangNhap(),
                                tk.getHoTen(),
                                tk.getVaiTro(),
                                cbRemember.isChecked()
                        );
                        Toast.makeText(
                                this,
                                "Xin chào " + (tk.getHoTen() != null ? tk.getHoTen() : tk.getTenDangNhap()),
                                Toast.LENGTH_SHORT
                        ).show();
                        goHome();
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    btnLogin.setEnabled(true);
                    tvStatus.setText("Lỗi kết nối: " + e.getMessage());
                    Toast.makeText(this, "Lỗi: " + e.getClass().getSimpleName(), Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    /** Điều hướng theo vai trò đã lưu trong Session */
    private void goHome() {
        String role = session.getVaiTro();
        Intent i;
        if ("ADMIN".equalsIgnoreCase(role)) {
            i = new Intent(this, AdminActivity.class);
        } else if ("THUTHU".equalsIgnoreCase(role)) {
            i = new Intent(this, ThuThuActivity.class);
        } else { // DOCGIA hoặc null -> độc giả
            i = new Intent(this, DocGiaActivity.class);
        }
        startActivity(i);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        io.shutdownNow();
    }
}
