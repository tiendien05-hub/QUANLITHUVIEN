package com.example.quanlithuvien;

import android.content.Context;
import android.content.SharedPreferences;

public class Session {
    private final SharedPreferences sp;

    public Session(Context ctx) {
        sp = ctx.getSharedPreferences("qltv_session", Context.MODE_PRIVATE);
    }

    // Lưu thông tin người dùng khi đăng nhập
    public void saveUser(int maTK, String username, String hoTen, String vaiTro, boolean remember) {
        sp.edit()
                .putInt("MaTK", maTK)
                .putString("Username", username)
                .putString("HoTen", hoTen)
                .putString("VaiTro", vaiTro)
                .putBoolean("Remember", remember)
                .apply();
    }

    // Đọc lại thông tin
    public boolean isRemembered() { return sp.getBoolean("Remember", false); }
    public int getMaTK() { return sp.getInt("MaTK", -1); }
    public String getUsername() { return sp.getString("Username", null); }
    public String getHoTen() { return sp.getString("HoTen", null); }
    public String getVaiTro() { return sp.getString("VaiTro", null); }

    // Xóa session
    public void clear() { sp.edit().clear().apply(); }
}
