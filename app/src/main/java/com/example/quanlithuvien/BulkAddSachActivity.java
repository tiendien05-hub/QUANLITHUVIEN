package com.example.quanlithuvien;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BulkAddSachActivity extends AppCompatActivity {

    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private SachDAO dao;
    private EditText edtCsv;
    private Button btnImport;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_bulk_add_sach);

        ((MaterialToolbar)findViewById(R.id.toolbar)).setNavigationOnClickListener(v -> finish());
        dao = new SachDAO();

        edtCsv = findViewById(R.id.edtCsv);
        btnImport = findViewById(R.id.btnImport);

        // ĐẢM BẢO KHÔNG PREFILL
        // (nếu file layout cũ từng setText, xóa đi; ở đây mình chủ động clear)
        edtCsv.setText("");

        btnImport.setOnClickListener(v -> startImport());
    }

    private void startImport() {
        String raw = edtCsv.getText() == null ? "" : edtCsv.getText().toString();
        if (TextUtils.isEmpty(raw.trim())) {
            toast("Dán CSV vào ô trên trước đã.");
            return;
        }

        // Parse CSV thành danh sách BookInput
        List<SachDAO.BookInput> rows = new ArrayList<>();
        String[] lines = raw.split("\\r?\\n"); // theo dòng
        int lineNo = 0;
        for (String line : lines) {
            lineNo++;
            if (line == null) continue;
            line = line.trim();
            if (line.isEmpty()) continue;

            // Tách 4 cột, giữ cột rỗng
            String[] parts = line.split(",", -1);
            if (parts.length < 4) {
                // gộp các phần dư nếu người dùng lỡ có dấu phẩy trong tên
                // (đơn giản: ghép lại từ cột 0..(len-2))
                // nhưng ở đây mình báo lỗi rõ ràng:
                rows.add(new SachDAO.BookInput(line, null, null, 0, lineNo)); // đánh dấu để báo lỗi
                continue;
            }
            String ten = parts[0].trim();
            String tg  = parts[1].trim();
            String tl  = parts[2].trim();
            String slS = parts[3].trim();

            int sl = 0;
            try { sl = Integer.parseInt(slS); } catch (Exception ignore) {}
            if (sl < 0) sl = 0;

            if (ten.isEmpty()) {
                rows.add(new SachDAO.BookInput("(ten rong)", tg, tl, sl, lineNo));
                continue;
            }
            rows.add(new SachDAO.BookInput(ten, tg, tl, sl, lineNo));
        }

        if (rows.isEmpty()) {
            toast("Không có dòng hợp lệ.");
            return;
        }

        btnImport.setEnabled(false);
        io.execute(() -> {
            try {
                SachDAO.BulkResult r = dao.addMany(rows);
                runOnUiThread(() -> {
                    toast("Nhập xong: OK=" + r.successCount + ", lỗi=" + r.failCount);
                    if (!r.failMessages.isEmpty()) {
                        // In lỗi ngắn gọn
                        StringBuilder sb = new StringBuilder();
                        int show = Math.min(5, r.failMessages.size());
                        for (int i = 0; i < show; i++) sb.append("- ").append(r.failMessages.get(i)).append("\n");
                        if (r.failMessages.size() > show) sb.append("... ");
                        Toast.makeText(this, sb.toString().trim(), Toast.LENGTH_LONG).show();
                    }
                    // Clear nội dung sau khi thành công
                    edtCsv.setText("");
                    btnImport.setEnabled(true);
                });
            } catch (Exception ex) {
                ex.printStackTrace();
                runOnUiThread(() -> {
                    toast("Lỗi nhập: " + ex.getMessage());
                    btnImport.setEnabled(true);
                });
            }
        });
    }

    private void toast(String m){ Toast.makeText(this, m, Toast.LENGTH_SHORT).show(); }

    @Override protected void onDestroy() {
        super.onDestroy();
        io.shutdownNow();
    }
}
