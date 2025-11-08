package dao;

import model.NhiemVu;
import model.NhanVien;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class NhiemVuDAO {

    // Thêm nhiệm vụ mới (CREATE)
    public boolean insert(NhiemVu nv) {
        // Câu lệnh SQL INSERT - ID tự động tăng trong database
        String sql = "INSERT INTO NhiemVu (ten, moTa, trangThai, nguoiPhuTrach, doUuTien, hanChot, mucDoHoanThanh, nhanXet, ngayTao) VALUES (?,?,?,?,?,?,?,?,?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // Gán giá trị cho các tham số trong câu lệnh SQL
            ps.setString(1, nv.getTen());              // Tiêu đề nhiệm vụ
            ps.setString(2, nv.getMoTa() != null ? nv.getMoTa() : "");  // Mô tả nhiệm vụ
            ps.setString(3, nv.getTrangThai());        // Trạng thái (Đang làm, Cần làm...)
            
            // nguoiPhuTrach là INT (foreign key), có thể NULL
            if (nv.getNguoiPhuTrachId() != null) {
                ps.setInt(4, nv.getNguoiPhuTrachId());
            } else {
                ps.setNull(4, java.sql.Types.INTEGER);
            }
            
            ps.setString(5, nv.getDoUuTien());         // Độ ưu tiên (Thấp, Trung bình, Cao)
            ps.setDate(6, nv.getHanChot() != null ? Date.valueOf(nv.getHanChot()) : null);  // Hạn chót
            ps.setString(7, nv.getMucDoHoanThanh());   // Mức độ hoàn thành (0-100%)
            ps.setString(8, nv.getNhanXet());          // Nhận xét
            ps.setDate(9, nv.getNgayTao() != null ? Date.valueOf(nv.getNgayTao()) : Date.valueOf(LocalDate.now()));  // Ngày tạo

            // Thực thi câu lệnh và trả về true nếu thêm thành công
            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // Cập nhật nhiệm vụ (UPDATE)
    public boolean update(NhiemVu nv) {
        // Câu lệnh SQL cập nhật - Sửa WHERE clause để dùng ID làm điều kiện
        String sql = "UPDATE NhiemVu SET ten=?, moTa=?, trangThai=?, nguoiPhuTrach=?, doUuTien=?, hanChot=?, mucDoHoanThanh=?, nhanXet=? WHERE id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // Gán giá trị cho các tham số trong câu lệnh SQL
            ps.setString(1, nv.getTen());              // Tiêu đề nhiệm vụ
            ps.setString(2, nv.getMoTa() != null ? nv.getMoTa() : "");  // Mô tả nhiệm vụ
            ps.setString(3, nv.getTrangThai());        // Trạng thái (Đang làm, Hoàn thành...)
            
            // nguoiPhuTrach là INT (foreign key), có thể NULL
            if (nv.getNguoiPhuTrachId() != null) {
                ps.setInt(4, nv.getNguoiPhuTrachId());
            } else {
                ps.setNull(4, java.sql.Types.INTEGER);
            }
            
            ps.setString(5, nv.getDoUuTien());         // Độ ưu tiên (Thấp, Cao...)
            ps.setDate(6, nv.getHanChot() != null ? Date.valueOf(nv.getHanChot()) : null);  // Hạn chót
            ps.setString(7, nv.getMucDoHoanThanh());   // Mức độ hoàn thành
            ps.setString(8, nv.getNhanXet());          // Nhận xét
            ps.setString(9, nv.getId());               // ID - điều kiện WHERE

            // Thực thi câu lệnh và trả về true nếu cập nhật thành công
            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // Xóa nhiệm vụ (DELETE)
    public boolean delete(String id) {
        // Câu lệnh SQL xóa dựa vào ID
        String sql = "DELETE FROM NhiemVu WHERE id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, id);  // Gán ID cần xóa

            // Thực thi câu lệnh và trả về true nếu xóa thành công
            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // Tìm nhiệm vụ theo ID (READ ONE)
    public NhiemVu findById(String id) {
        String sql = "SELECT * FROM NhiemVu WHERE id=?";  // Tìm theo ID

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, id);  // Gán ID cần tìm
            ResultSet rs = ps.executeQuery();

            // Nếu tìm thấy, trả về đối tượng NhiemVu
            if (rs.next()) {
                return mapResultSet(rs);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;  // Không tìm thấy
    }

    // Lấy tất cả nhiệm vụ (READ ALL)
    public List<NhiemVu> getAll() {
        List<NhiemVu> list = new ArrayList<>();
        String sql = "SELECT * FROM NhiemVu";  // Lấy toàn bộ dữ liệu

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            // Duyệt qua tất cả các bản ghi và thêm vào list
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // Chuyển đổi ResultSet thành đối tượng NhiemVu
    private NhiemVu mapResultSet(ResultSet rs) throws SQLException {
        
        // Khởi tạo các giá trị mặc định cho các cột có thể không tồn tại
        String moTa = "";
        LocalDate ngayTao = LocalDate.now();
        String mucDoHoanThanh = "";
        String nhanXet = "";
        LocalDate hanChot = null;

        // Thử lấy dữ liệu từ các cột, nếu không có thì dùng giá trị mặc định
        try { moTa = rs.getString("moTa"); } catch (SQLException e) { }
        try { ngayTao = rs.getDate("ngayTao") != null ? rs.getDate("ngayTao").toLocalDate() : LocalDate.now(); } catch (SQLException e) { }
        try { mucDoHoanThanh = rs.getString("mucDoHoanThanh"); } catch (SQLException e) { }
        try { nhanXet = rs.getString("nhanXet"); } catch (SQLException e) { }
        try { hanChot = rs.getDate("hanChot") != null ? rs.getDate("hanChot").toLocalDate() : null; } catch (SQLException e) { }

        // Tạo và trả về đối tượng NhiemVu
        // nguoiPhuTrach giờ là INT (foreign key to NhanVien.id)
        Integer nguoiPhuTrachId = null;
        try {
            int id = rs.getInt("nguoiPhuTrach");
            if (!rs.wasNull()) {
                nguoiPhuTrachId = id;
            }
        } catch (SQLException e) { }

        return new NhiemVu(
            rs.getString("id"),
            rs.getString("ten"),
            moTa,  // Mô tả nhiệm vụ
            rs.getString("trangThai"),
            nguoiPhuTrachId,  // ID của người phụ trách
            rs.getString("doUuTien"),
            hanChot,
            ngayTao,
            mucDoHoanThanh,
            nhanXet
        );
    }

    /**
     * Tìm kiếm nhiệm vụ theo từ khoá (tên, mô tả)
     * @param keyword Từ khoá tìm kiếm
     * @return Danh sách nhiệm vụ phù hợp
     */
    public List<NhiemVu> search(String keyword) {
        List<NhiemVu> list = new ArrayList<>();
        String sql = "SELECT * FROM NhiemVu WHERE ten LIKE ? OR moTa LIKE ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String searchPattern = "%" + keyword + "%";
            ps.setString(1, searchPattern);
            ps.setString(2, searchPattern);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Lọc nhiệm vụ theo trạng thái
     * @param trangThai Trạng thái cần lọc
     * @return Danh sách nhiệm vụ
     */
    public List<NhiemVu> filterByStatus(String trangThai) {
        List<NhiemVu> list = new ArrayList<>();
        String sql = "SELECT * FROM NhiemVu WHERE trangThai=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, trangThai);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Lọc nhiệm vụ theo độ ưu tiên
     * @param doUuTien Độ ưu tiên cần lọc
     * @return Danh sách nhiệm vụ
     */
    public List<NhiemVu> filterByPriority(String doUuTien) {
        List<NhiemVu> list = new ArrayList<>();
        String sql = "SELECT * FROM NhiemVu WHERE doUuTien=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, doUuTien);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Lấy nhiệm vụ sắp xếp theo deadline (gần hạn nhất lên đầu)
     * @return Danh sách nhiệm vụ đã sắp xếp
     */
    public List<NhiemVu> getAllSortedByDeadline() {
        List<NhiemVu> list = new ArrayList<>();
        String sql = "SELECT * FROM NhiemVu ORDER BY hanChot ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Đếm số lượng nhiệm vụ quá hạn
     * @return Số nhiệm vụ quá hạn
     */
    public int countOverdueTasks() {
        String sql = "SELECT COUNT(*) as total FROM NhiemVu WHERE hanChot < ? AND trangThai != N'Hoàn thành'";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(LocalDate.now()));
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt("total");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Lấy nhiệm vụ quá hạn
     * @return Danh sách nhiệm vụ quá hạn
     */
    public List<NhiemVu> getOverdueTasks() {
        List<NhiemVu> list = new ArrayList<>();
        String sql = "SELECT * FROM NhiemVu WHERE hanChot < ? AND trangThai != N'Hoàn thành' ORDER BY hanChot ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(LocalDate.now()));
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Lấy nhiệm vụ theo khoảng thời gian (cho báo cáo tuần)
     * @param startDate Ngày bắt đầu
     * @param endDate Ngày kết thúc
     * @return Danh sách nhiệm vụ trong khoảng thời gian
     */
    public List<NhiemVu> getTasksByDateRange(LocalDate startDate, LocalDate endDate) {
        List<NhiemVu> list = new ArrayList<>();
        String sql = "SELECT * FROM NhiemVu WHERE ngayTao >= ? AND ngayTao <= ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(startDate));
            ps.setDate(2, Date.valueOf(endDate));
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Inner class để chứa thông tin nhiệm vụ kèm thông tin người phụ trách
     * Sử dụng cho LEFT JOIN giữa NhiemVu và NhanVien
     */
    public static class TaskWithAssigneeInfo {
        private final NhiemVu task;
        private final String assigneeEmail;
        private final String assigneePhone;
        private final String assigneePosition;

        public TaskWithAssigneeInfo(NhiemVu task, String assigneeEmail, String assigneePhone, String assigneePosition) {
            this.task = task;
            this.assigneeEmail = assigneeEmail;
            this.assigneePhone = assigneePhone;
            this.assigneePosition = assigneePosition;
        }

        public NhiemVu getTask() { return task; }
        public String getAssigneeEmail() { return assigneeEmail; }
        public String getAssigneePhone() { return assigneePhone; }
        public String getAssigneePosition() { return assigneePosition; }
    }

    /**
     * Lấy danh sách nhiệm vụ kèm thông tin chi tiết người phụ trách (READ với LEFT JOIN)
     * Sử dụng LEFT JOIN để kết hợp bảng NhiemVu với bảng NhanVien
     * Điều này cho phép hiển thị đầy đủ thông tin người phụ trách (email, SDT, vị trí)
     * @return Danh sách TaskWithAssigneeInfo chứa nhiệm vụ và thông tin người phụ trách
     */
    public List<TaskWithAssigneeInfo> getAllWithAssigneeDetails() {
        List<TaskWithAssigneeInfo> list = new ArrayList<>();

        // Câu lệnh SQL LEFT JOIN: Lấy tất cả nhiệm vụ và thông tin nhân viên (nếu có)
        // LEFT JOIN đảm bảo vẫn lấy được nhiệm vụ ngay cả khi không có người phụ trách
        // GIờ JOIN trên nguoiPhuTrach (INT) = NhanVien.id (INT)
        String sql = "SELECT nv.id, nv.ten, nv.moTa, nv.trangThai, nv.nguoiPhuTrach, nv.doUuTien, " +
                     "       nv.hanChot, nv.ngayTao, nv.mucDoHoanThanh, nv.nhanXet, " +
                     "       emp.hoVaTen AS assigneeName, emp.email AS assigneeEmail, emp.SDT AS assigneePhone, emp.viTri AS assigneePosition " +
                     "FROM NhiemVu nv " +
                     "LEFT JOIN NhanVien emp ON nv.nguoiPhuTrach = emp.id";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            // Duyệt qua kết quả và tạo đối tượng TaskWithAssigneeInfo
            while (rs.next()) {
                // Xử lý các giá trị có thể null
                String moTa = rs.getString("moTa") != null ? rs.getString("moTa") : "";
                LocalDate ngayTao = rs.getDate("ngayTao") != null ?
                    rs.getDate("ngayTao").toLocalDate() : LocalDate.now();
                String mucDoHoanThanh = rs.getString("mucDoHoanThanh") != null ?
                    rs.getString("mucDoHoanThanh") : "0";
                String nhanXet = rs.getString("nhanXet") != null ? rs.getString("nhanXet") : "";
                LocalDate hanChot = rs.getDate("hanChot") != null ?
                    rs.getDate("hanChot").toLocalDate() : null;

                // Lấy nguoiPhuTrach là INT
                Integer nguoiPhuTrachId = null;
                try {
                    int id = rs.getInt("nguoiPhuTrach");
                    if (!rs.wasNull()) {
                        nguoiPhuTrachId = id;
                    }
                } catch (SQLException e) { }

                // Tạo đối tượng NhiemVu
                NhiemVu nhiemVu = new NhiemVu(
                    rs.getString("id"),
                    rs.getString("ten"),
                    moTa,  // Mô tả nhiệm vụ
                    rs.getString("trangThai"),
                    nguoiPhuTrachId,  // ID của người phụ trách
                    rs.getString("doUuTien"),
                    hanChot,
                    ngayTao,
                    mucDoHoanThanh,
                    nhanXet
                );

                // Set tên người phụ trách nếu có
                String assigneeName = rs.getString("assigneeName");
                if (assigneeName != null) {
                    nhiemVu.setNguoiPhuTrachTen(assigneeName);
                }

                // Lấy thông tin người phụ trách từ LEFT JOIN (có thể null)
                String assigneeEmail = rs.getString("assigneeEmail");
                String assigneePhone = rs.getString("assigneePhone");
                String assigneePosition = rs.getString("assigneePosition");

                // Thêm vào danh sách
                list.add(new TaskWithAssigneeInfo(nhiemVu, assigneeEmail, assigneePhone, assigneePosition));
            }

            System.out.println("✅ Đã load " + list.size() + " nhiệm vụ với thông tin người phụ trách (LEFT JOIN)");

        } catch (Exception e) {
            System.err.println("❌ Lỗi khi lấy danh sách nhiệm vụ với LEFT JOIN: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

}
