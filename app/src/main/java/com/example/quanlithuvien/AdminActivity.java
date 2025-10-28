package com.example.quanlithuvien;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

public class AdminActivity extends AppCompatActivity {

    private Session session;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_admin);

        // ---- Toolbar ----
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.getMenu().clear();
        toolbar.inflateMenu(R.menu.menu_admin);
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_logout) {
                doLogout();
                return true;
            }
            return false;
        });

        // ---- Quyền + chào ----
        session = new Session(this);
        RoleGuard.requireRole(this, session, "ADMIN");

        TextView tvWelcome = findViewById(R.id.tvWelcome);
        tvWelcome.setText("Xin chào ADMIN: " +
                (session.getHoTen() != null ? session.getHoTen() : session.getUsername()));

        // ---- Điều hướng các thẻ ----
        // Quản lý THỦ THƯ
        findViewById(R.id.cardQLThuThu).setOnClickListener(v ->
                startActivity(new Intent(this, AdminThuThuActivity.class)));

        // Quản lý ĐỘC GIẢ
        findViewById(R.id.cardQLDocGia).setOnClickListener(v ->
                startActivity(new Intent(this, AdminDocGiaActivity.class)));


    }

    private void doLogout() {
        session.clear();
        Intent i = new Intent(this, LoginActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }
}
