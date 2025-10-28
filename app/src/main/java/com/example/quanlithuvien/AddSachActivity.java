package com.example.quanlithuvien;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddSachActivity extends AppCompatActivity {
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private SachDAO sachDAO;

    private EditText edtTen, edtTacGia, edtTheLoai, edtSoLuong;
    private Button btnSave;

    @Override
    protected void onCreate(Bundle b){
        super.onCreate(b);
        setContentView(R.layout.activity_add_sach);

        MaterialToolbar tb = findViewById(R.id.toolbar);
        if (tb != null) tb.setNavigationOnClickListener(v -> finish());

        sachDAO   = new SachDAO();
        edtTen    = findViewById(R.id.edtTenSach);
        edtTacGia = findViewById(R.id.edtTacGia);
        edtTheLoai= findViewById(R.id.edtTheLoai);
        edtSoLuong= findViewById(R.id.edtSoLuong);
        btnSave   = findViewById(R.id.btnSave);

        btnSave.setOnClickListener(v -> save());
    }

    private void save() {
        String ten = safeText(edtTen);
        String tg  = safeText(edtTacGia);
        String tl  = safeText(edtTheLoai);

        int sl;
        try {
            sl = Integer.parseInt(safeText(edtSoLuong));
        } catch (Exception e) {
            sl = 0; // cho phép để trống = 0
        }

        if (ten.isEmpty()) { toast("Nhập tên sách"); return; }
        if (sl < 0)        { toast("Số lượng phải ≥ 0"); return; }

        final int finalSl = sl;
        setBusy(true);

        io.execute(() -> {
            try {
                // upsert: nếu đã tồn tại (Ten+TacGia+TheLoai) thì cộng dồn số lượng
                int maSach = sachDAO.upsertSach(ten, tg, tl, finalSl);
                runOnUiThread(() -> {
                    toast("OK: MaSach=" + maSach + " (+ " + finalSl + ")");
                    finish(); // hoặc xóa finish() nếu muốn tiếp tục thêm
                });
            } catch (Exception ex) {
                ex.printStackTrace();
                runOnUiThread(() -> {
                    toast("Lỗi thêm sách: " + ex.getMessage());
                    setBusy(false);
                });
            }
        });
    }

    private void setBusy(boolean busy){
        btnSave.setEnabled(!busy);
        edtTen.setEnabled(!busy);
        edtTacGia.setEnabled(!busy);
        edtTheLoai.setEnabled(!busy);
        edtSoLuong.setEnabled(!busy);
    }

    private String safeText(EditText e){
        return e.getText() == null ? "" : e.getText().toString().trim();
    }

    private void toast(String m){
        Toast.makeText(this, m, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy(){
        super.onDestroy();
        io.shutdownNow();
    }
}
