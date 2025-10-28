package com.example.quanlithuvien;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionHelper {
    private static String buildUrlWithInstance() {
        // Dùng cho SQLEXPRESS nếu bạn KHÔNG set cổng tĩnh 1433
        return "jdbc:jtds:sqlserver://" + DBConfig.HOST + "/" + DBConfig.DB
                + ";instance=SQLEXPRESS"
                + ";loginTimeout=5";
    }
    private static String buildUrlWithPort() {
        // Dùng khi bạn đã cấu hình cổng tĩnh 1433
        return "jdbc:jtds:sqlserver://" + DBConfig.HOST + ":" + DBConfig.PORT + "/" + DBConfig.DB
                + ";loginTimeout=5";
    }
    public static Connection open() throws SQLException, ClassNotFoundException {
        Class.forName("net.sourceforge.jtds.jdbc.Driver");  // nạp driver
        DriverManager.setLoginTimeout(5);
        String url = buildUrlWithInstance();  // hoặc buildUrlWithPort();
        return DriverManager.getConnection(url, DBConfig.USER, DBConfig.PASS);
    }
}
