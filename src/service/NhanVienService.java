package service;

import dao.NhanVienDAO;
import model.NhanVien;
import java.util.List;

public class NhanVienService {
    private NhanVienDAO dao = new NhanVienDAO();

    public boolean addNhanVien(NhanVien nv) {
        return dao.insert(nv);
    }

    public boolean updateNhanVien(NhanVien nv) {
        return dao.update(nv);
    }

    public boolean deleteNhanVien(String maNV) {
        return dao.delete(maNV);
    }

    public NhanVien getById(String id) {
        return dao.findById(id);
    }

    public List<NhanVien> getAll() {
        return dao.getAll();
    }
}
