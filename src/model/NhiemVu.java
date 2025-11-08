package model;

import java.time.LocalDate;

public class NhiemVu {
    private String id;
    private String ten;
    private String moTa;
    private String trangThai;
    private Integer nguoiPhuTrachId;  // Foreign key to NhanVien.id
    private String nguoiPhuTrachTen;   // Tên người phụ trách (để hiển thị)
    private String doUuTien;
    private LocalDate ngayTao;
    private LocalDate hanChot;
    private String mucDoHoanThanh;
    private String nhanXet;

    public enum TrangThai {
        HOAN_THANH, DANG_THUC_HIEN, CAN_LAM, QUA_HAN
    }
    public enum DoUuTien {
        CAO, TRUNG_BINH, THAP
    }

   public NhiemVu(String id, String ten, String moTa, String trangThai,
               Integer nguoiPhuTrachId, String doUuTien,
               LocalDate hanChot, LocalDate ngayTao,
               String mucDoHoanThanh, String nhanXet) {
    this.id = id;
    this.ten = ten;
    this.moTa = moTa;
    this.trangThai = trangThai;
    this.nguoiPhuTrachId = nguoiPhuTrachId;
    this.doUuTien = doUuTien;
    this.hanChot = hanChot;
    this.ngayTao = ngayTao;
    this.mucDoHoanThanh = mucDoHoanThanh;
    this.nhanXet = nhanXet;
}


    // Getter & Setter
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTen() {
        return ten;
    }

    public void setTen(String ten) {
        this.ten = ten;
    }
    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public Integer getNguoiPhuTrachId() {
        return nguoiPhuTrachId;
    }

    public void setNguoiPhuTrachId(Integer nguoiPhuTrachId) {
        this.nguoiPhuTrachId = nguoiPhuTrachId;
    }

    public String getNguoiPhuTrachTen() {
        return nguoiPhuTrachTen;
    }

    public void setNguoiPhuTrachTen(String nguoiPhuTrachTen) {
        this.nguoiPhuTrachTen = nguoiPhuTrachTen;
    }

    // Deprecated: Kept for backward compatibility, use getNguoiPhuTrachTen() instead
    @Deprecated
    public String getNguoiPhuTrach() {
        return nguoiPhuTrachTen;
    }

    // Deprecated: Kept for backward compatibility, use setNguoiPhuTrachId() instead
    @Deprecated
    public void setNguoiPhuTrach(String nguoiPhuTrach) {
        this.nguoiPhuTrachTen = nguoiPhuTrach;
    }

    public String getDoUuTien() {
        return doUuTien;
    }

    public void setDoUuTien(String doUuTien) {
        this.doUuTien = doUuTien;
    }

    public LocalDate getHanChot() {
        return hanChot;
    }

    public void setHanChot(LocalDate hanChot) {
        this.hanChot = hanChot;
    }

    public LocalDate getNgayTao() {
        return ngayTao;
    }

    public void setNgayTao(LocalDate ngayTao) {
        this.ngayTao = ngayTao;
    }

    public String getMucDoHoanThanh() {
        return mucDoHoanThanh;
    }
    public void setMucDoHoanThanh(String mucDoHoanThanh) {
        this.mucDoHoanThanh = mucDoHoanThanh;
    }
    public String getNhanXet() {
        return nhanXet;
    }
    public void setNhanXet(String nhanXet) {
        this.nhanXet = nhanXet;
    }
}

