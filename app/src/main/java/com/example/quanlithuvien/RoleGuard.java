package com.example.quanlithuvien;

import android.app.Activity;
import android.content.Intent;
import android.widget.Toast;
import java.util.HashSet;
import java.util.Set;

public class RoleGuard {
    public static void requireRole(Activity a, Session s, String... allowed) {
        String r = s.getVaiTro();
        if (r == null) { a.startActivity(new Intent(a, LoginActivity.class)); a.finish(); return; }
        Set<String> ok = new HashSet<>();
        for (String x : allowed) ok.add(x.toUpperCase());
        if (!ok.contains(r.toUpperCase())) {
            Toast.makeText(a, "Bạn không có quyền truy cập", Toast.LENGTH_LONG).show();
            a.finish();
        }
    }
}
