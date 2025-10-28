package com.example.quanlithuvien;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO cho bảng dbo.TAIKHOAN
 * Cột: MaTK (PK, IDENTITY), TenDangNhap (UNIQUE), MatKhau, HoTen (NVARCHAR), VaiTro (ADMIN/THUTHU/DOCGIA)
 */
public class TaiKhoanDAO {

    /* ===================== ĐĂNG NHẬP ===================== */
    public TaiKhoan login(String username, String password) throws Exception {
        final String sql = "SELECT MaTK, TenDangNhap, HoTen, VaiTro " +
                "FROM dbo.TAIKHOAN WHERE TenDangNhap=? AND MatKhau=?";
        try (Connection c = ConnectionHelper.open();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new TaiKhoan(
                            rs.getInt("MaTK"),
                            rs.getString("TenDangNhap"),
                            rs.getString("HoTen"),
                            rs.getString("VaiTro"));
                }
            }
        }
        return null;
    }

    /* ===================== DANH SÁCH ===================== */
    public List<TaiKhoan> listThuThu() throws Exception { return listByRole("THUTHU"); }
    public List<TaiKhoan> listDocGia()  throws Exception { return listByRole("DOCGIA"); }

    public List<TaiKhoan> listByRole(String role) throws Exception {
        final String r = role == null ? "" : role.trim().toUpperCase();
        final String sql = "SELECT MaTK, TenDangNhap, HoTen, VaiTro " +
                "FROM dbo.TAIKHOAN WHERE VaiTro=? ORDER BY TenDangNhap";
        List<TaiKhoan> out = new ArrayList<>();
        try (Connection c = ConnectionHelper.open();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, r);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(new TaiKhoan(
                            rs.getInt("MaTK"),
                            rs.getString("TenDangNhap"),
                            rs.getString("HoTen"),
                            rs.getString("VaiTro")));
                }
            }
        }
        return out;
    }

    public TaiKhoan getById(int maTK) throws Exception {
        final String sql = "SELECT MaTK, TenDangNhap, HoTen, VaiTro FROM dbo.TAIKHOAN WHERE MaTK=?";
        try (Connection c = ConnectionHelper.open();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, maTK);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new TaiKhoan(
                            rs.getInt("MaTK"),
                            rs.getString("TenDangNhap"),
                            rs.getString("HoTen"),
                            rs.getString("VaiTro"));
                }
            }
        }
        return null;
    }

    public TaiKhoan findByUsername(String username) throws Exception {
        final String sql = "SELECT MaTK, TenDangNhap, HoTen, VaiTro FROM dbo.TAIKHOAN WHERE TenDangNhap=?";
        try (Connection c = ConnectionHelper.open();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new TaiKhoan(
                            rs.getInt("MaTK"),
                            rs.getString("TenDangNhap"),
                            rs.getString("HoTen"),
                            rs.getString("VaiTro"));
                }
            }
        }
        return null;
    }

    /* ===================== TẠO TÀI KHOẢN ===================== */
    public int createThuThu(String username, String password, String hoTen) throws Exception {
        return createUser(username, password, hoTen, "THUTHU");
    }
    public int createDocGia(String username, String password, String hoTen) throws Exception {
        return createUser(username, password, hoTen, "DOCGIA");
    }

    /**
     * Tạo user an toàn: dùng RETURN_GENERATED_KEYS (tránh OUTPUT/SCOPE_IDENTITY gây lỗi trên một số driver)
     */
    public int createUser(String username, String password, String hoTen, String vaiTro) throws Exception {
        String vt = (vaiTro == null ? "" : vaiTro.trim().toUpperCase());
        if (!(vt.equals("THUTHU") || vt.equals("DOCGIA") || vt.equals("ADMIN")))
            throw new IllegalArgumentException("Vai trò không hợp lệ: " + vaiTro);

        if (username == null || username.trim().isEmpty() || username.contains(" "))
            throw new IllegalArgumentException("Tên đăng nhập không hợp lệ");
        if (password == null || password.length() < 4)
            throw new IllegalArgumentException("Mật khẩu phải >= 4 ký tự");

        if (existsUsername(username))
            throw new IllegalStateException("Tên đăng nhập đã tồn tại");

        final String sql = "INSERT INTO dbo.TAIKHOAN (TenDangNhap, MatKhau, HoTen, VaiTro) VALUES (?,?,?,?)";

        try (Connection c = ConnectionHelper.open();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, username);
            ps.setString(2, password);
            if (hoTen == null || hoTen.trim().isEmpty()) ps.setNull(3, Types.NVARCHAR);
            else ps.setString(3, hoTen.trim()); // dùng setString cho tương thích rộng
            ps.setString(4, vt);

            int affected = ps.executeUpdate();
            if (affected == 0) throw new SQLException("Insert thất bại: 0 row affected");

            // Lấy ID mới
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
            // Fallback: tra lại theo username (phòng trường hợp driver không trả keys)
            try (PreparedStatement ps2 = c.prepareStatement(
                    "SELECT TOP 1 MaTK FROM dbo.TAIKHOAN WHERE TenDangNhap=? ORDER BY MaTK DESC")) {
                ps2.setString(1, username);
                try (ResultSet rs = ps2.executeQuery()) {
                    if (rs.next()) return rs.getInt(1);
                }
            }
            throw new SQLException("Không lấy được MaTK mới");

        } catch (SQLException ex) {
            String msg = "SQL lỗi (" + ex.getErrorCode() + "/" + ex.getSQLState() + "): " + ex.getMessage();
            throw new SQLException(msg, ex);
        }
    }

    /* ===================== CẬP NHẬT ===================== */
    public boolean updateUser(int maTK, String newFullName, String newPassword, String newRole) throws Exception {
        List<String> sets = new ArrayList<>();
        if (newFullName != null) sets.add("HoTen=?");
        if (newPassword != null) sets.add("MatKhau=?");
        if (newRole != null)     sets.add("VaiTro=?");
        if (sets.isEmpty()) return false;

        StringBuilder sql = new StringBuilder("UPDATE dbo.TAIKHOAN SET ");
        for (int i = 0; i < sets.size(); i++) {
            if (i > 0) sql.append(", ");
            sql.append(sets.get(i));
        }
        sql.append(" WHERE MaTK=?");

        try (Connection c = ConnectionHelper.open();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            int idx = 1;

            if (newFullName != null) {
                if (newFullName.trim().isEmpty()) ps.setNull(idx++, Types.NVARCHAR);
                else ps.setString(idx++, newFullName.trim());
            }
            if (newPassword != null) {
                if (newPassword.length() < 4) throw new IllegalArgumentException("Mật khẩu phải >= 4 ký tự");
                ps.setString(idx++, newPassword);
            }
            if (newRole != null) {
                String vt = newRole.trim().toUpperCase();
                if (!(vt.equals("THUTHU") || vt.equals("DOCGIA") || vt.equals("ADMIN")))
                    throw new IllegalArgumentException("Vai trò không hợp lệ: " + newRole);
                ps.setString(idx++, vt);
            }

            ps.setInt(idx, maTK);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean resetPassword(int maTK, String newPassword) throws Exception {
        if (newPassword == null || newPassword.length() < 4)
            throw new IllegalArgumentException("Mật khẩu phải >= 4 ký tự");
        final String sql = "UPDATE dbo.TAIKHOAN SET MatKhau=? WHERE MaTK=?";
        try (Connection c = ConnectionHelper.open();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, newPassword);
            ps.setInt(2, maTK);
            return ps.executeUpdate() > 0;
        }
    }

    /* ===================== XOÁ ===================== */
    public boolean deleteThuThu(int maTK) throws Exception {
        if (hasBorrowRef(maTK)) return false;
        final String sql = "DELETE FROM dbo.TAIKHOAN WHERE MaTK=? AND VaiTro='THUTHU'";
        try (Connection c = ConnectionHelper.open();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, maTK);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteDocGia(int maTK) throws Exception {
        if (hasBorrowRef(maTK)) return false;
        final String sql = "DELETE FROM dbo.TAIKHOAN WHERE MaTK=? AND VaiTro='DOCGIA'";
        try (Connection c = ConnectionHelper.open();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, maTK);
            return ps.executeUpdate() > 0;
        }
    }

    /* ===================== TRỢ GIÚP ===================== */
    private boolean existsUsername(String username) throws Exception {
        if (username == null) return false;
        final String sql = "SELECT 1 FROM dbo.TAIKHOAN WHERE TenDangNhap=?";
        try (Connection c = ConnectionHelper.open();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private boolean hasBorrowRef(int maTK) throws Exception {
        // Nếu MUONTRA tham chiếu MaTK người mượn, xoá sẽ bị chặn
        final String sql = "SELECT TOP 1 1 FROM dbo.MUONTRA WHERE MaTK=?";
        try (Connection c = ConnectionHelper.open();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, maTK);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
