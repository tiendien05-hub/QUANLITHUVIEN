package com.example.quanlithuvien;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

public class DocGiaActivity extends AppCompatActivity {

    private Session session;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        // Ưu tiên layout riêng cho độc giả. Nếu bạn chưa có, tạm dùng activity_main.
        setContentView(R.layout.activity_docgia);   // <-- nếu chưa có layout này, đổi lại activity_main

        session = new Session(this);
        // Cho phép DOCGIA (và tuỳ chọn cho THUTHU/ADMIN xem được)
        RoleGuard.requireRole(this, session, "DOCGIA", "THUTHU", "ADMIN");

        // Toolbar: gắn menu logout
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            toolbar.getMenu().clear();
            toolbar.inflateMenu(R.menu.menu_logout); // dùng chung menu
            toolbar.setOnMenuItemClickListener(item -> {
                if (item.getItemId() == R.id.action_logout) {
                    doLogout();
                    return true;
                }
                return false;
            });
        }

        // Lời chào (hỗ trợ cả id=tvWelcome hoặc tvHello)
        String ten = session.getHoTen() != null ? session.getHoTen() : session.getUsername();
        TextView tv = findViewById(R.id.tvWelcome);
        if (tv == null) tv = findViewById(R.id.tvHello);
        if (tv != null) tv.setText("Xin chào ĐỘC GIẢ: " + (ten != null ? ten : ""));

        Toast.makeText(this, "Màn hình Độc giả", Toast.LENGTH_SHORT).show();
        // TODO: bổ sung RecyclerView sách, lịch sử mượn, thông báo, v.v.
    }

    private void doLogout() {
        session.clear();
        Intent i = new Intent(this, LoginActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }
}
