package dao;

import model.NhanVien;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NhanVienDAO {

    /**
     * Thêm nhân viên mới vào database (CREATE)
     * @param nv Đối tượng NhanVien cần thêm
     * @return true nếu thêm thành công, false nếu thất bại
     */
    public boolean insert(NhanVien nv) {
        // Câu lệnh SQL INSERT - ID tự động tăng trong database
        String sql = "INSERT INTO NhanVien (hoVaTen, email, SDT, viTri, trangThai, nhiemVu) VALUES (?,?,?,?,?,?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // Gán giá trị cho các tham số trong câu lệnh SQL
            ps.setString(1, nv.getHoVaTen());      // Họ và tên nhân viên
            ps.setString(2, nv.getEmail());        // Email
            ps.setString(3, nv.getSDT());          // Số điện thoại
            ps.setString(4, nv.getViTri());        // Vị trí công việc
            ps.setString(5, nv.getTrangThai());    // Trạng thái làm việc
            ps.setString(6, nv.getNhiemVu());      // Số nhiệm vụ đang làm

            // Thực thi câu lệnh và trả về true nếu thêm thành công
            int rowsAffected = ps.executeUpdate();
            System.out.println("✅ Đã thêm nhân viên: " + nv.getHoVaTen());
            return rowsAffected > 0;

        } catch (Exception e) {
            System.err.println("❌ Lỗi khi thêm nhân viên: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Cập nhật thông tin nhân viên (UPDATE)
     * @param nv Đối tượng NhanVien chứa thông tin mới cần cập nhật
     * @return true nếu cập nhật thành công, false nếu thất bại
     */
    public boolean update(NhanVien nv) {
        // Câu lệnh SQL UPDATE - Cập nhật theo ID
        String sql = "UPDATE NhanVien SET hoVaTen=?, email=?, SDT=?, viTri=?, trangThai=?, nhiemVu=? WHERE id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // Gán giá trị cho các tham số trong câu lệnh SQL
            ps.setString(1, nv.getHoVaTen());      // Họ và tên mới
            ps.setString(2, nv.getEmail());        // Email mới
            ps.setString(3, nv.getSDT());          // Số điện thoại mới
            ps.setString(4, nv.getViTri());        // Vị trí mới
            ps.setString(5, nv.getTrangThai());    // Trạng thái mới
            ps.setString(6, nv.getNhiemVu());      // Số nhiệm vụ mới
            ps.setString(7, nv.getId());           // ID - điều kiện WHERE

            // Thực thi câu lệnh và trả về true nếu cập nhật thành công
            int rowsAffected = ps.executeUpdate();
            System.out.println("✅ Đã cập nhật nhân viên ID: " + nv.getId());
            return rowsAffected > 0;

        } catch (Exception e) {
            System.err.println("❌ Lỗi khi cập nhật nhân viên: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Xóa nhân viên khỏi database (DELETE)
     * @param id ID của nhân viên cần xóa
     * @return true nếu xóa thành công, false nếu thất bại
     */
    public boolean delete(String id) {
        // Câu lệnh SQL DELETE - Xóa theo ID
        String sql = "DELETE FROM NhanVien WHERE id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, id);  // Gán ID nhân viên cần xóa

            // Thực thi câu lệnh và trả về true nếu xóa thành công
            int rowsAffected = ps.executeUpdate();
            System.out.println("✅ Đã xóa nhân viên ID: " + id);
            return rowsAffected > 0;

        } catch (Exception e) {
            System.err.println("❌ Lỗi khi xóa nhân viên: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Tìm nhân viên theo ID (READ ONE)
     * @param id ID của nhân viên cần tìm
     * @return Đối tượng NhanVien nếu tìm thấy, null nếu không tìm thấy
     */
    public NhanVien findById(String id) {
        // Câu lệnh SQL SELECT - Tìm theo ID
        String sql = "SELECT * FROM NhanVien WHERE id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, id);  // Gán ID cần tìm
            ResultSet rs = ps.executeQuery();

            // Nếu tìm thấy, chuyển đổi ResultSet thành đối tượng NhanVien
            if (rs.next()) {
                NhanVien nv = mapResultSet(rs);
                System.out.println("✅ Tìm thấy nhân viên: " + nv.getHoVaTen());
                return nv;
            }
            System.out.println("⚠️ Không tìm thấy nhân viên với ID: " + id);

        } catch (Exception e) {
            System.err.println("❌ Lỗi khi tìm nhân viên: " + e.getMessage());
            e.printStackTrace();
        }
        return null;  // Không tìm thấy
    }

    /**
     * Lấy tất cả nhân viên từ database (READ ALL)
     * @return Danh sách tất cả nhân viên
     */
    public List<NhanVien> getAll() {
        List<NhanVien> list = new ArrayList<>();
        // Câu lệnh SQL SELECT - Lấy toàn bộ dữ liệu
        String sql = "SELECT * FROM NhanVien";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            // Duyệt qua tất cả các bản ghi và thêm vào danh sách
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
            System.out.println("✅ Đã load " + list.size() + " nhân viên từ database");

        } catch (Exception e) {
            System.err.println("❌ Lỗi khi lấy danh sách nhân viên: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Chuyển đổi ResultSet thành đối tượng NhanVien
     * @param rs ResultSet từ database
     * @return Đối tượng NhanVien
     * @throws SQLException Nếu có lỗi khi đọc dữ liệu
     */
    private NhanVien mapResultSet(ResultSet rs) throws SQLException {
        return new NhanVien(
                rs.getString("id"),          // ID nhân viên
                rs.getString("hoVaTen"),     // Họ và tên
                rs.getString("email"),       // Email
                rs.getString("SDT"),         // Số điện thoại
                rs.getString("viTri"),       // Vị trí công việc
                rs.getString("trangThai"),   // Trạng thái làm việc
                rs.getString("nhiemVu")      // Số nhiệm vụ đang làm
        );
    }

    /**
     * Tìm kiếm nhân viên theo tên (hỗ trợ tìm kiếm gần đúng)
     * @param keyword Từ khóa tìm kiếm
     * @return Danh sách nhân viên phù hợp
     */
    public List<NhanVien> searchByName(String keyword) {
        List<NhanVien> list = new ArrayList<>();
        String sql = "SELECT * FROM NhanVien WHERE hoVaTen LIKE ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword + "%");  // Tìm kiếm gần đúng
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
            System.out.println("✅ Tìm thấy " + list.size() + " nhân viên với từ khóa: " + keyword);

        } catch (Exception e) {
            System.err.println("❌ Lỗi khi tìm kiếm nhân viên: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Lấy tên nhân viên theo ID
     * @param id ID của nhân viên (dạng Integer hoặc String)
     * @return Tên nhân viên, hoặc null nếu không tìm thấy
     */
    public String getNameById(String id) {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }

        String sql = "SELECT hoVaTen FROM NhanVien WHERE id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getString("hoVaTen");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Lấy số lượng nhân viên theo trạng thái
     * @param trangThai Trạng thái cần đếm
     * @return Số lượng nhân viên
     */
    public int countByStatus(String trangThai) {
        String sql = "SELECT COUNT(*) as total FROM NhanVien WHERE trangThai=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, trangThai);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt("total");
            }
        } catch (Exception e) {
            System.err.println("❌ Lỗi khi đếm nhân viên: " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }
}
