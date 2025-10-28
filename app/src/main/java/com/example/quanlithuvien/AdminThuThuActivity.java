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

/**
 * Màn hình ADMIN quản lý tài khoản Thủ thư:
 * - Liệt kê Thủ thư
 * - Tạo mới (có chọn Vai trò: THỦ THƯ / ĐỘC GIẢ)
 * - Xoá (khi chưa phát sinh mượn)
 *
 * LƯU Ý: màn này chỉ hiển thị danh sách THỦ THƯ; nếu tạo DOCGIA thì không hiện trong list.
 */
public class AdminThuThuActivity extends AppCompatActivity implements ThuThuAdapter.OnAction {

    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private TaiKhoanDAO dao;
    private ThuThuAdapter adapter;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_thuthu_admin);

        // Toolbar + Logout
        MaterialToolbar tb = findViewById(R.id.toolbar);
        if (tb != null) {
            tb.setNavigationOnClickListener(v -> finish());
            tb.getMenu().clear();
            tb.inflateMenu(R.menu.menu_admin);
            tb.setOnMenuItemClickListener(item -> {
                if (item.getItemId() == R.id.action_logout) {
                    new Session(this).clear();
                    finishAffinity();
                    return true;
                }
                return false;
            });
        }

        // Bảo vệ quyền
        RoleGuard.requireRole(this, new Session(this), "ADMIN");

        dao = new TaiKhoanDAO();

        // RecyclerView
        RecyclerView rv = findViewById(R.id.rvUsers);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ThuThuAdapter(this);
        rv.setAdapter(adapter);

        // FAB tạo mới
        FloatingActionButton fab = findViewById(R.id.fabAdd);
        fab.setOnClickListener(v -> showCreateDialog());

        // Tải danh sách
        reload();
    }

    private void reload() {
        io.execute(() -> {
            try {
                List<TaiKhoan> list = dao.listThuThu();
                runOnUiThread(() -> adapter.submit(list));
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> toast("Lỗi tải danh sách: " + e.getMessage()));
            }
        });
    }

    private void showCreateDialog() {
        // Inflate dialog layout
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_thuthu_create, null, false);
        EditText edtUser  = view.findViewById(R.id.edtUsername);
        EditText edtPass  = view.findViewById(R.id.edtPassword);
        EditText edtHoTen = view.findViewById(R.id.edtHoTen);
        AutoCompleteTextView spRole = view.findViewById(R.id.spRole);

        // Adapter dropdown vai trò (display -> value)
        final String[] display = getResources().getStringArray(R.array.roles_display);
        final String[] values  = getResources().getStringArray(R.array.roles_value);
        ArrayAdapter<String> roleAdapter =
                new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, display);
        spRole.setAdapter(roleAdapter);
        if (display.length > 0) spRole.setText(display[0], false); // mặc định THỦ THƯ

        // Tạo dialog (không auto-dismiss khi bấm Tạo)
        final AlertDialog dlg = new AlertDialog.Builder(this)
                .setTitle(getString(R.string.title_create_account))
                .setView(view)
                .setNegativeButton(getString(R.string.action_cancel), null)
                .setPositiveButton(getString(R.string.action_create), null)
                .create();

        dlg.setOnShowListener(d -> {
            final android.widget.Button btnCreate = dlg.getButton(AlertDialog.BUTTON_POSITIVE);
            btnCreate.setOnClickListener(v -> {
                try {
                    String u = edtUser.getText() != null ? edtUser.getText().toString().trim() : "";
                    String p = edtPass.getText() != null ? edtPass.getText().toString().trim() : "";
                    String h = edtHoTen.getText() != null ? edtHoTen.getText().toString().trim() : "";
                    String chosen = spRole.getText() != null ? spRole.getText().toString() : "";

                    if (u.isEmpty() || u.contains(" ")) { toast("Tên đăng nhập không rỗng/không khoảng trắng"); return; }
                    if (p.length() < 4) { toast("Mật khẩu phải ≥ 4 ký tự"); return; }

                    // Map display -> value an toàn
                    String role = "THUTHU";
                    for (int i = 0; i < display.length && i < values.length; i++) {
                        if (display[i].equalsIgnoreCase(chosen)) {
                            role = values[i];
                            break;
                        }
                    }

                    btnCreate.setEnabled(false); // chặn double click

                    final String finalRole = role;
                    final String fullName  = h; // để dùng trong lambda

                    io.execute(() -> {
                        try {
                            int id = dao.createUser(u, p, fullName, finalRole);
                            runOnUiThread(() -> {
                                toast("Đã tạo (" + finalRole + ", MaTK=" + id + ")");
                                dlg.dismiss();
                                // Chỉ refresh khi là THUTHU (DOCGIA sẽ không hiển thị ở list này)
                                if ("THUTHU".equalsIgnoreCase(finalRole)) reload();
                            });
                        } catch (Exception ex) {
                            ex.printStackTrace();
                            runOnUiThread(() -> {
                                toast("Lỗi tạo: " + ex.getMessage());
                                btnCreate.setEnabled(true);
                            });
                        }
                    });
                } catch (Throwable t) {
                    // Bất kỳ lỗi nào ở UI xử lý tại đây để không crash app
                    t.printStackTrace();
                    toast("Lỗi: " + t.getMessage());
                }
            });
        });

        dlg.show();
    }

    @Override
    public void onDelete(TaiKhoan tk) {
        new AlertDialog.Builder(this)
                .setMessage("Xoá thủ thư \"" + tk.getTenDangNhap() + "\"?")
                .setPositiveButton("Xoá", (d, w) -> io.execute(() -> {
                    try {
                        boolean ok = dao.deleteThuThu(tk.getMaTK());
                        runOnUiThread(() -> {
                            if (ok) { toast("Đã xoá"); reload(); }
                            else     toast("Không thể xoá: tài khoản đã phát sinh mượn/trả.");
                        });
                    } catch (Exception e) {
                        e.printStackTrace();
                        runOnUiThread(() -> toast("Lỗi xoá: " + e.getMessage()));
                    }
                }))
                .setNegativeButton("Huỷ", null)
                .show();
    }

    private void toast(String m) { Toast.makeText(this, m, Toast.LENGTH_SHORT).show(); }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        io.shutdownNow();
    }
}
