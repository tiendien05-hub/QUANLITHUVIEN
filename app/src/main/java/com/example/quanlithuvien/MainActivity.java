package com.example.quanlithuvien;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.net.InetSocketAddress;
import java.net.Socket;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "SQL_TEST";
    private final ExecutorService io = Executors.newSingleThreadExecutor(); // <-- giữ làm field

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // ✅ Test kết nối: TCP -> JDBC -> SELECT TOP 1 (chạy trên thread pool io)
        io.execute(() -> {
            try {
                int portToTest = DBConfig.PORT > 0 ? DBConfig.PORT : 1433;
                try (Socket s = new Socket()) {
                    s.connect(new InetSocketAddress(DBConfig.HOST, portToTest), 3000);
                }
                Log.i(TAG, "TCP OK " + DBConfig.HOST + ":" + portToTest);

                Class.forName("net.sourceforge.jtds.jdbc.Driver");
                try (Connection c = ConnectionHelper.open();
                     PreparedStatement ps = c.prepareStatement(
                             "SELECT TOP 1 TenSach FROM dbo.SACH ORDER BY TenSach");
                     ResultSet rs = ps.executeQuery()) {

                    String msg = "✅ JDBC OK";
                    if (rs.next()) msg += " — Ví dụ sách: " + rs.getNString(1);
                    String finalMsg = msg;
                    runOnUiThread(() -> Toast.makeText(this, finalMsg, Toast.LENGTH_LONG).show());
                }
            } catch (Exception e) {
                Log.e(TAG, "Lỗi", e);
                String err = "❌ " + e.getClass().getSimpleName() + ": " + e.getMessage();
                runOnUiThread(() -> Toast.makeText(this, err, Toast.LENGTH_LONG).show());
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        io.shutdownNow(); // <-- đóng ExecutorService để hết cảnh báo rò rỉ
    }
}
