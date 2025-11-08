package model;

public class NhanVien {
    private String id;
    private String hoVaTen;
    private String email;
    private String SDT;
    private String viTri;
    private String trangThai;
    private String nhiemVu;
    


    // Constructor không tham số
    public NhanVien() {}

    // Constructor đầy đủ tham số
    public NhanVien(String id, String hoVaTen, String email, String SDT, String viTri, String trangThai, String nhiemVu) {
        this.id = id;
        this.hoVaTen = hoVaTen;
        this.email = email;
        this.SDT = SDT;
        this.viTri = viTri;
        this.trangThai = trangThai;
        this.nhiemVu = nhiemVu;
    }

    // Getter & Setter
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getHoVaTen() {
        return hoVaTen;
    }

    public void setHoVaTen(String hoVaTen) {
        this.hoVaTen = hoVaTen;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSDT() {
        return SDT;
    }

    public void setSDT(String SDT) {
        this.SDT = SDT;
    }

    public String getViTri() {
        return viTri;
    }

    public void setViTri(String viTri) {
        this.viTri = viTri;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public String getNhiemVu() {
        return nhiemVu;
    }

    public void setNhiemVu(String nhiemVu) {
        this.nhiemVu = nhiemVu;
    }
}
