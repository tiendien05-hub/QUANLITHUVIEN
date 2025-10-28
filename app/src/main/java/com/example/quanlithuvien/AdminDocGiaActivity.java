package com.example.quanlithuvien;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** ADMIN quản lý tài khoản Độc giả */
public class AdminDocGiaActivity extends AppCompatActivity implements ThuThuAdapter.OnAction {

    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private TaiKhoanDAO dao;
    private ThuThuAdapter adapter; // tái dùng adapter hiện có

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_docgia_admin); // layout mới bên dưới

        MaterialToolbar tb = findViewById(R.id.toolbar);
        if (tb != null) {
            tb.setTitle("Quản lý Độc giả");
            tb.setNavigationOnClickListener(v -> finish());
            tb.getMenu().clear();
            tb.inflateMenu(R.menu.menu_admin);
            tb.setOnMenuItemClickListener(item -> {
                if (item.getItemId() == R.id.action_logout) {
                    new Session(this).clear(); finishAffinity(); return true;
                }
                return false;
            });
        }
        RoleGuard.requireRole(this, new Session(this), "ADMIN");

        dao = new TaiKhoanDAO();

        RecyclerView rv = findViewById(R.id.rvUsers);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ThuThuAdapter(this);  // dùng chung
        rv.setAdapter(adapter);

        FloatingActionButton fab = findViewById(R.id.fabAdd);
        fab.setOnClickListener(v -> showCreateDialog());

        reload();
    }

    private void reload() {
        io.execute(() -> {
            try {
                List<TaiKhoan> list = dao.listDocGia();
                runOnUiThread(() -> adapter.submit(list));
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> toast("Lỗi tải danh sách: " + e.getMessage()));
            }
        });
    }

    private void showCreateDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_thuthu_create, null, false);
        EditText edtUser  = view.findViewById(R.id.edtUsername);
        EditText edtPass  = view.findViewById(R.id.edtPassword);
        EditText edtHoTen = view.findViewById(R.id.edtHoTen);
        AutoCompleteTextView spRole = view.findViewById(R.id.spRole);

        // dùng arrays.xml sẵn có, mặc định chọn "Độc giả"
        final String[] display = getResources().getStringArray(R.array.roles_display);
        final String[] values  = getResources().getStringArray(R.array.roles_value);
        ArrayAdapter<String> roleAdapter =
                new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, display);
        spRole.setAdapter(roleAdapter);
        // tìm vị trí DOCGIA để set mặc định
        int idxDocGia = 0;
        for (int i = 0; i < values.length; i++) if ("DOCGIA".equalsIgnoreCase(values[i])) { idxDocGia = i; break; }
        spRole.setText(display[idxDocGia], false);

        final AlertDialog dlg = new AlertDialog.Builder(this)
                .setTitle("Tạo tài khoản")
                .setView(view)
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_create, null)
                .create();

        dlg.setOnShowListener(d -> {
            final android.widget.Button btnCreate = dlg.getButton(AlertDialog.BUTTON_POSITIVE);
            btnCreate.setOnClickListener(v -> {
                String u = edtUser.getText()==null? "": edtUser.getText().toString().trim();
                String p = edtPass.getText()==null? "": edtPass.getText().toString().trim();
                String h = edtHoTen.getText()==null? "": edtHoTen.getText().toString().trim();
                String chosen = spRole.getText()==null? "": spRole.getText().toString();

                if (u.isEmpty() || u.contains(" ")) { toast("Tên đăng nhập không rỗng/không khoảng trắng"); return; }
                if (p.length() < 4) { toast("Mật khẩu phải ≥ 4 ký tự"); return; }

                String role = "DOCGIA";
                for (int i = 0; i < display.length && i < values.length; i++)
                    if (display[i].equalsIgnoreCase(chosen)) { role = values[i]; break; }

                btnCreate.setEnabled(false);
                final String roleFinal = role; final String nameFinal = h;

                io.execute(() -> {
                    try {
                        int id = dao.createUser(u, p, nameFinal, roleFinal);
                        runOnUiThread(() -> {
                            toast("Đã tạo (" + roleFinal + ", MaTK=" + id + ")");
                            dlg.dismiss();
                            if ("DOCGIA".equalsIgnoreCase(roleFinal)) reload();
                        });
                    } catch (Exception ex) {
                        ex.printStackTrace();
                        runOnUiThread(() -> { toast("Lỗi tạo: " + ex.getMessage()); btnCreate.setEnabled(true); });
                    }
                });
            });
        });

        dlg.show();
    }

    @Override
    public void onDelete(TaiKhoan tk) {
        new AlertDialog.Builder(this)
                .setMessage("Xoá độc giả \"" + tk.getTenDangNhap() + "\"?")
                .setPositiveButton("Xoá", (d, w) -> io.execute(() -> {
                    try {
                        boolean ok = dao.deleteDocGia(tk.getMaTK());
                        runOnUiThread(() -> { if (ok) { toast("Đã xoá"); reload(); } else toast("Không thể xoá: đã phát sinh mượn."); });
                    } catch (Exception e) {
                        e.printStackTrace();
                        runOnUiThread(() -> toast("Lỗi xoá: " + e.getMessage()));
                    }
                }))
                .setNegativeButton("Huỷ", null)
                .show();
    }

    private void toast(String m){ Toast.makeText(this, m, Toast.LENGTH_SHORT).show(); }
    @Override protected void onDestroy(){ super.onDestroy(); io.shutdownNow(); }
}
