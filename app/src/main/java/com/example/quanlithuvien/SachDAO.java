package com.example.quanlithuvien;

import android.util.Log;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SachDAO {
    private static final String TAG = "SachDAO";

    /** Thêm sách; nếu trùng (Ten+TacGia+TheLoai) thì cộng dồn SoLuong và thêm bản sao tương ứng. */
    public int upsertSach(String ten, String tacGia, String theLoai, int soLuong) throws Exception {
        if (ten == null || ten.trim().isEmpty()) throw new IllegalArgumentException("Tên sách rỗng");
        if (soLuong < 0) soLuong = 0;

        // 1) Thử tìm sách trùng (Ten+TacGia+TheLoai)
        String sqlFind =
                "SELECT TOP 1 MaSach, SoLuong FROM dbo.SACH WHERE " +
                        "ISNULL(TenSach,'') = ? AND ISNULL(TacGia,'') = ? AND ISNULL(TheLoai,'') = ?";

        String sqlInsertSach =
                "INSERT INTO dbo.SACH (TenSach, TacGia, TheLoai, SoLuong) VALUES (?,?,?,?)";

        String sqlUpdateSoLuong =
                "UPDATE dbo.SACH SET SoLuong = SoLuong + ? WHERE MaSach=?";

        String sqlInsertBanSao =
                "INSERT INTO dbo.BANSAO (MaSach, TrangThai) VALUES (?, N'SAN_SANG')";

        Connection c = null;
        try {
            c = ConnectionHelper.open();
            c.setAutoCommit(false);

            // Chuẩn hoá chuỗi so khớp
            String tenN = ten.trim();
            String tgN  = (tacGia   == null ? "" : tacGia.trim());
            String tlN  = (theLoai  == null ? "" : theLoai.trim());

            Integer maSach = null;
            int soLuongHienTai = 0;

            // Tìm sách trùng
            try (PreparedStatement ps = c.prepareStatement(sqlFind)) {
                ps.setString(1, tenN);
                ps.setString(2, tgN);
                ps.setString(3, tlN);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        maSach = rs.getInt("MaSach");
                        soLuongHienTai = rs.getInt("SoLuong");
                    }
                }
            }

            if (maSach == null) {
                // Chưa có -> INSERT SACH
                try (PreparedStatement ps = c.prepareStatement(sqlInsertSach, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, tenN);

                    if (tgN.isEmpty()) ps.setNull(2, Types.NVARCHAR); else ps.setString(2, tgN);
                    if (tlN.isEmpty()) ps.setNull(3, Types.NVARCHAR); else ps.setString(3, tlN);

                    ps.setInt(4, soLuong);
                    int aff = ps.executeUpdate();
                    if (aff == 0) throw new SQLException("INSERT SACH không ảnh hưởng dòng nào");

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) maSach = keys.getInt(1);
                    }
                    if (maSach == null || maSach <= 0) {
                        try (Statement st = c.createStatement();
                             ResultSet rs = st.executeQuery("SELECT CAST(SCOPE_IDENTITY() AS INT)")) {
                            if (rs.next()) maSach = rs.getInt(1);
                        }
                    }
                    if (maSach == null || maSach <= 0) throw new SQLException("Không lấy được MaSach mới");
                }
            } else if (soLuong > 0) {
                // Đã có -> cộng dồn số lượng
                try (PreparedStatement ps = c.prepareStatement(sqlUpdateSoLuong)) {
                    ps.setInt(1, soLuong);
                    ps.setInt(2, maSach);
                    ps.executeUpdate();
                }
            }

            // Tạo bản sao tương ứng số lượng thêm (nếu có)
            if (soLuong > 0) {
                try (PreparedStatement ps = c.prepareStatement(sqlInsertBanSao)) {
                    for (int i = 0; i < soLuong; i++) {
                        ps.setInt(1, maSach);
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
            }

            c.commit();
            return maSach;

        } catch (SQLException ex) {
            if (c != null) try { c.rollback(); } catch (Exception ignore) {}
            String msg = "SQL lỗi (" + ex.getErrorCode() + "/" + ex.getSQLState() + "): " + ex.getMessage();
            Log.e(TAG, msg, ex);
            throw new SQLException(msg, ex);
        } finally {
            if (c != null) try { c.setAutoCommit(true); c.close(); } catch (Exception ignore) {}
        }
    }

    // ===== HÀNG LOẠT =====
    public static class BookInput {
        public final String ten, tacGia, theLoai;
        public final int soLuong, lineNo;
        public BookInput(String ten, String tg, String tl, int sl, int lineNo){
            this.ten=ten; this.tacGia=tg; this.theLoai=tl; this.soLuong=sl; this.lineNo=lineNo;
        }
    }
    public static class BulkResult {
        public int successCount, failCount;
        public List<String> failMessages = new ArrayList<>();
    }

    public BulkResult addMany(List<BookInput> books) throws Exception {
        BulkResult out = new BulkResult();
        if (books == null || books.isEmpty()) return out;
        for (BookInput b : books) {
            try {
                upsertSach(b.ten, b.tacGia, b.theLoai, Math.max(0, b.soLuong));
                out.successCount++;
            } catch (Exception ex) {
                out.failCount++;
                out.failMessages.add("Dòng " + b.lineNo + ": " + ex.getMessage());
                Log.e(TAG, "Bulk add error dòng " + b.lineNo, ex);
            }
        }
        return out;
    }
}
