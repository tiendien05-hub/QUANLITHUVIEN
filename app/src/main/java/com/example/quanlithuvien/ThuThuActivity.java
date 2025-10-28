package com.example.quanlithuvien;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

public class ThuThuActivity extends AppCompatActivity {
    private Session session;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_thuthu);   // đúng layout

        // Toolbar (dùng kiểu "độc lập")
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.getMenu().clear();
        toolbar.inflateMenu(R.menu.menu_logout); // dùng chung menu logout
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_logout) {
                doLogout();
                return true;
            }
            return false;
        });

        // Quyền + chào
        session = new Session(this);
        RoleGuard.requireRole(this, session, "THUTHU", "ADMIN");

        TextView tvWelcome = findViewById(R.id.tvWelcome);
        tvWelcome.setText("Xin chào THỦ THƯ: " +
                (session.getHoTen() != null ? session.getHoTen() : session.getUsername()));

        // Mượn/Trả
        findViewById(R.id.cardBorrow).setOnClickListener(v ->
                Toast.makeText(this, "Đi tới Mượn/Trả", Toast.LENGTH_SHORT).show());
        // Thêm sách
        findViewById(R.id.cardAddBook).setOnClickListener(v ->
                startActivity(new Intent(this, AddSachActivity.class)));
        // Kiểm kê
        findViewById(R.id.cardInventory).setOnClickListener(v ->
                Toast.makeText(this, "Đi tới Kiểm kê", Toast.LENGTH_SHORT).show());
        findViewById(R.id.cardBulk).setOnClickListener(v ->
                startActivity(new Intent(this, BulkAddSachActivity.class)));
        findViewById(R.id.cardBulk).setOnClickListener(v ->
                startActivity(new Intent(this, BulkAddSachActivity.class)));
        // Phạt
        findViewById(R.id.cardFines).setOnClickListener(v ->
                Toast.makeText(this, "Đi tới Phạt", Toast.LENGTH_SHORT).show());
        findViewById(R.id.cardAddBook).setOnClickListener(v ->
                startActivity(new Intent(this, AddSachActivity.class)));

        findViewById(R.id.cardInventory).setOnClickListener(v ->
                startActivity(new Intent(this, BulkAddSachActivity.class)));
    }
    private void doLogout() {
        session.clear();
        Intent i = new Intent(this, LoginActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }
}
