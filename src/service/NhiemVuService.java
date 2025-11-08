package service;

import dao.NhiemVuDAO;
import model.NhiemVu;
import java.util.List;

public class NhiemVuService {
    private NhiemVuDAO dao = new NhiemVuDAO();

    public boolean addNhiemVu(NhiemVu nv) {
        return dao.insert(nv);
    }

    public boolean updateNhiemVu(NhiemVu nv) {
        return dao.update(nv);
    }

    public boolean deleteNhiemVu(String id) {
        return dao.delete(id);
    }

    public NhiemVu getById(String id) {
        return dao.findById(id);
    }

    public List<NhiemVu> getAll() {
        return dao.getAll();
    }
}
