package com.example.quanlithuvien;

public class TaiKhoan {
    private int maTK;
    private String tenDangNhap;
    private String hoTen;
    private String vaiTro; // ADMIN / THUTHU / DOCGIA

    public TaiKhoan(int maTK, String tenDangNhap, String hoTen, String vaiTro) {
        this.maTK = maTK;
        this.tenDangNhap = tenDangNhap;
        this.hoTen = hoTen;
        this.vaiTro = vaiTro;
    }

    public int getMaTK() { return maTK; }
    public String getTenDangNhap() { return tenDangNhap; }
    public String getHoTen() { return hoTen; }
    public String getVaiTro() { return vaiTro; }
}
