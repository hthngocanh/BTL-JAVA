package views;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.io.FileWriter;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import dao.NhiemVuDAO;
import dao.NhanVienDAO;
import model.NhiemVu;
import model.NhanVien;

/**
 * Panel Báo cáo & Thống kê
 * Hiển thị các thống kê về nhiệm vụ và nhân viên
 * Bao gồm: Theo trạng thái, Theo độ ưu tiên, Theo deadline, Theo nhân viên
 */
public class ReportPanel extends JPanel {

    private NhiemVuDAO nhiemVuDAO;
    private NhanVienDAO nhanVienDAO;
    private JPanel[] summaryBoxes;  // 4 ô tóm tắt chung
    private JLabel overdueCountLabel;  // Label hiển thị số nhiệm vụ quá hạn

    // Các bảng cho từng tab
    private JTable deadlineTable;
    private JTable nhanVienTable;

    public ReportPanel() {
        // Khởi tạo DAO
        nhiemVuDAO = new NhiemVuDAO();
        nhanVienDAO = new NhanVienDAO();
        // Cấu hình panel chính
        setLayout(new BorderLayout(0, 10));
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(10, 10, 10, 10));

        // =========================================================
        // === SỬA LẠI LAYOUT HEADER ===
        // =========================================================

        // 1. Tạo panel header chính (dùng BorderLayout)
        JPanel headerPanel = new JPanel(new BorderLayout(0, 10));
        headerPanel.setOpaque(false);

        // 2. Tiêu đề ("Báo cáo & Thống kê")
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        
        JLabel mainTitle = new JLabel("Báo cáo & Thống kê");
        mainTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        mainTitle.setBorder(new EmptyBorder(0, 0, 10, 0));
        titlePanel.add(mainTitle, BorderLayout.WEST);
        
        // Thêm nút xuất báo cáo tuần
        JButton weeklyReportBtn = new JButton("📊 Xuất báo cáo tuần (CSV)");
        weeklyReportBtn.setBackground(new Color(70, 130, 250));
        weeklyReportBtn.setForeground(Color.WHITE);
        weeklyReportBtn.setFocusPainted(false);
        weeklyReportBtn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        weeklyReportBtn.addActionListener(e -> exportWeeklyReport());
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);
        buttonPanel.add(weeklyReportBtn);
        titlePanel.add(buttonPanel, BorderLayout.EAST);
        
        headerPanel.add(titlePanel, BorderLayout.NORTH);

        // 3. Panel 4 ô tóm tắt chung
        JPanel commonSummaryPanel = createCommonSummaryPanel();
        headerPanel.add(commonSummaryPanel, BorderLayout.CENTER);

        // 4. Thêm headerPanel vào panel chính
        add(headerPanel, BorderLayout.NORTH);

        // =========================================================

        // 5. JTabbedPane (Thanh tab chính)
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tabbedPane.setBackground(Color.WHITE);

        // 6. Thêm 4 tab vào
        tabbedPane.addTab("Theo trạng thái", createTrangThaiTab());
        tabbedPane.addTab("Theo độ ưu tiên", createDoUuTienTab());
        tabbedPane.addTab("Theo deadline", createDeadlineTab());
        tabbedPane.addTab("Theo nhân viên", createNhanVienTab());

        add(tabbedPane, BorderLayout.CENTER); // Thêm thanh tab vào giữa

        // Load dữ liệu từ database
        loadReportData();
    }

    /**
     * Load dữ liệu báo cáo từ database và cập nhật các summary boxes
     */
    private void loadReportData() {
        try {
            // Lấy tất cả nhiệm vụ từ database
            List<NhiemVu> allTasks = nhiemVuDAO.getAll();

            // Đếm số lượng theo trạng thái
            int quaHan = 0, dangThucHien = 0, hoanThanh = 0, canLam = 0;
            
            // Đếm nhiệm vụ quá hạn (sử dụng method mới)
            int overdueCount = nhiemVuDAO.countOverdueTasks();

            for (NhiemVu nv : allTasks) {
                String trangThai = nv.getTrangThai();
                if (trangThai != null) {
                    switch (trangThai) {
                        case "Quá hạn": quaHan++; break;
                        case "Đang làm": dangThucHien++; break;
                        case "Hoàn thành": hoanThanh++; break;
                        case "Cần làm": canLam++; break;
                        default: canLam++; break;
                    }
                }
            }

            // Cập nhật summary boxes
            if (summaryBoxes != null && summaryBoxes.length >= 4) {
                updateBoxText(summaryBoxes[0], "Quá hạn: " + overdueCount);  // Dùng số đếm thực tế
                updateBoxText(summaryBoxes[1], "Đang thực hiện: " + dangThucHien);
                updateBoxText(summaryBoxes[2], "Hoàn thành: " + hoanThanh);
                updateBoxText(summaryBoxes[3], "Cần làm: " + canLam);
            }

            // Load dữ liệu cho bảng deadline
            loadDeadlineData();

            // Load dữ liệu cho bảng nhân viên
            loadNhanVienData();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Xuất báo cáo tuần ra file CSV
     */
    private void exportWeeklyReport() {
        try {
            // Tính ngày bắt đầu và kết thúc tuần
            LocalDate today = LocalDate.now();
            LocalDate startOfWeek = today.with(TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY));
            LocalDate endOfWeek = today.with(TemporalAdjusters.nextOrSame(java.time.DayOfWeek.SUNDAY));
            
            // Lấy dữ liệu nhiệm vụ trong tuần
            List<NhiemVu> weeklyTasks = nhiemVuDAO.getTasksByDateRange(startOfWeek, endOfWeek);
            
            // Tạo tên file với ngày tháng
            String fileName = "BaoCaoTuan_" + startOfWeek + "_to_" + endOfWeek + ".csv";
            
            // Mở dialog lưu file
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setSelectedFile(new java.io.File(fileName));
            
            if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                String filePath = fileChooser.getSelectedFile().getAbsolutePath();
                
                // Ghi dữ liệu vào CSV
                try (FileWriter csv = new FileWriter(filePath)) {
                    // Header
                    csv.write("BÁO CÁO TUẦN: " + startOfWeek + " đến " + endOfWeek + "\n\n");
                    csv.write("ID,Tiêu đề,Mô tả,Trạng thái,Người phụ trách,Độ ưu tiên,Hạn chót,Ngày tạo,Hoàn thành,Nhận xét\n");
                    
                    // Dữ liệu nhiệm vụ
                    for (NhiemVu task : weeklyTasks) {
                        csv.write(String.format("%s,\"%s\",\"%s\",%s,%s,%s,%s,%s,%s,\"%s\"\n",
                            task.getId(),
                            task.getTen() != null ? task.getTen().replace("\"", "\"\"") : "",
                            task.getMoTa() != null ? task.getMoTa().replace("\"", "\"\"") : "",
                            task.getTrangThai(),
                            task.getNguoiPhuTrach() != null ? task.getNguoiPhuTrach() : "",
                            task.getDoUuTien(),
                            task.getHanChot() != null ? task.getHanChot().toString() : "",
                            task.getNgayTao() != null ? task.getNgayTao().toString() : "",
                            task.getMucDoHoanThanh() != null ? task.getMucDoHoanThanh() : "",
                            task.getNhanXet() != null ? task.getNhanXet().replace("\"", "\"\"") : ""
                        ));
                    }
                    
                    // Thống kê tổng quan
                    csv.write("\n\nTHỐNG KÊ TỔNG QUAN\n");
                    csv.write("Tổng số nhiệm vụ trong tuần," + weeklyTasks.size() + "\n");
                    
                    int completed = 0, inProgress = 0, todo = 0, overdue = 0;
                    for (NhiemVu task : weeklyTasks) {
                        String status = task.getTrangThai();
                        if ("Hoàn thành".equals(status)) completed++;
                        else if ("Đang làm".equals(status)) inProgress++;
                        else if ("Cần làm".equals(status)) todo++;
                        else if ("Quá hạn".equals(status)) overdue++;
                    }
                    
                    csv.write("Hoàn thành," + completed + "\n");
                    csv.write("Đang thực hiện," + inProgress + "\n");
                    csv.write("Cần làm," + todo + "\n");
                    csv.write("Quá hạn," + overdue + "\n");
                    
                    int overdueTotal = nhiemVuDAO.countOverdueTasks();
                    csv.write("\nTổng số nhiệm vụ quá hạn (toàn bộ)," + overdueTotal + "\n");
                }
                
                JOptionPane.showMessageDialog(this, 
                    "Đã xuất báo cáo tuần thành công!\n" +
                    "Số nhiệm vụ: " + weeklyTasks.size() + "\n" +
                    "File: " + filePath,
                    "Xuất báo cáo thành công",
                    JOptionPane.INFORMATION_MESSAGE);
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Lỗi khi xuất báo cáo: " + e.getMessage(),
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Cập nhật text cho một summary box
     */
    private void updateBoxText(JPanel box, String newText) {
        for (Component comp : box.getComponents()) {
            if (comp instanceof JLabel) {
                ((JLabel) comp).setText(newText);
                break;
            }
        }
    }
    // --- Helper 1: Panel 4 ô tóm tắt chung ---
    private JPanel createCommonSummaryPanel() {
        JPanel summaryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        summaryPanel.setOpaque(false);

        // Tạo 4 summary boxes với giá trị tạm thời (sẽ cập nhật sau khi load data)
        summaryBoxes = new JPanel[]{
            createSummaryBox("Quá hạn: 0", new Color(255, 220, 220)),
            createSummaryBox("Đang thực hiện: 0", new Color(220, 230, 255)),
            createSummaryBox("Hoàn thành: 0", new Color(220, 255, 220)),
            createSummaryBox("Cần làm: 0", new Color(230, 230, 230))
        };

        for (JPanel box : summaryBoxes) {
            summaryPanel.add(box);
        }

        return summaryPanel;
    }

    // --- Helper 2: Giao diện Tab 1 "Theo trạng thái" ---
    private JPanel createTrangThaiTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        // <<< ĐÃ XÓA 4 Ô TÓM TẮT CHUNG KHỎI ĐÂY

        // 3 ô chi tiết
        JPanel statusBoxes = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        statusBoxes.setOpaque(false);
        statusBoxes.add(createSummaryBox("Cần làm: 1", new Color(230, 230, 230)));
        statusBoxes.add(createSummaryBox("Đang thực hiện: 1", new Color(220, 230, 255)));
        statusBoxes.add(createSummaryBox("Hoàn thành: 2", new Color(220, 255, 220)));

        // <<< Sửa: Thêm statusBoxes vào NORTH (hoặc CENTER)
        panel.add(statusBoxes, BorderLayout.NORTH);
        return panel;
    }

    // --- Helper 3: Giao diện Tab 2 "Theo độ ưu tiên" ---
    private JPanel createDoUuTienTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        // <<< ĐÃ XÓA 4 Ô TÓM TẮT CHUNG KHỎI ĐÂY

        // 3 ô chi tiết
        JPanel priorityBoxes = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        priorityBoxes.setOpaque(false);
        priorityBoxes.add(createSummaryBox("Độ ưu tiên Cao: 1", new Color(255, 200, 200)));
        priorityBoxes.add(createSummaryBox("Độ ưu tiên Trung bình: 1", new Color(255, 230, 200)));
        priorityBoxes.add(createSummaryBox("Độ ưu tiên Thấp: 2", new Color(210, 210, 210)));

        panel.add(priorityBoxes, BorderLayout.NORTH); // <<< Sửa
        return panel;
    }

    // --- Helper 4: Giao diện Tab 3 "Theo deadline" ---
    private JPanel createDeadlineTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Bảng Deadline
        String[] cols = {"Tiêu đề", "Người phụ trách", "Độ ưu tiên", "Deadline", "Còn lại"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        deadlineTable = new JTable(model);
        deadlineTable.setRowHeight(30);

        panel.add(new JScrollPane(deadlineTable), BorderLayout.CENTER);
        return panel;
    }

    /**
     * Load dữ liệu cho bảng deadline từ database
     */
    private void loadDeadlineData() {
        if (deadlineTable == null) return;

        DefaultTableModel model = (DefaultTableModel) deadlineTable.getModel();
        model.setRowCount(0);  // Xóa dữ liệu cũ

        try {
            List<NhiemVu> allTasks = nhiemVuDAO.getAll();
            LocalDate today = LocalDate.now();

            for (NhiemVu nv : allTasks) {
                if (nv.getHanChot() != null) {
                    // Tính số ngày còn lại
                    long daysRemaining = ChronoUnit.DAYS.between(today, nv.getHanChot());
                    String conLai;

                    if (daysRemaining < 0) {
                        conLai = "Quá hạn " + Math.abs(daysRemaining) + " ngày";
                    } else if (daysRemaining == 0) {
                        conLai = "Hôm nay";
                    } else {
                        conLai = daysRemaining + " ngày";
                    }

                    model.addRow(new Object[]{
                        nv.getTen(),
                        nv.getNguoiPhuTrach(),
                        nv.getDoUuTien(),
                        nv.getHanChot().toString(),
                        conLai
                    });
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // --- Helper 5: Giao diện Tab 4 "Theo nhân viên" ---
    private JPanel createNhanVienTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Bảng Nhân viên
        String[] cols = {"Nhân viên", "Tổng task", "Quá hạn", "Đang thực hiện", "Hoàn thành", "Cần làm"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        nhanVienTable = new JTable(model);
        nhanVienTable.setRowHeight(30);

        panel.add(new JScrollPane(nhanVienTable), BorderLayout.CENTER);
        return panel;
    }

    /**
     * Load dữ liệu cho bảng nhân viên từ database
     * Thống kê số lượng nhiệm vụ của từng nhân viên theo trạng thái
     */
    private void loadNhanVienData() {
        if (nhanVienTable == null) return;

        DefaultTableModel model = (DefaultTableModel) nhanVienTable.getModel();
        model.setRowCount(0);  // Xóa dữ liệu cũ

        try {
            // Lấy danh sách nhân viên
            List<NhanVien> allStaff = nhanVienDAO.getAll();
            // Lấy danh sách nhiệm vụ
            List<NhiemVu> allTasks = nhiemVuDAO.getAll();

            // Với mỗi nhân viên, đếm số lượng nhiệm vụ theo trạng thái
            for (NhanVien nv : allStaff) {
                String tenNV = nv.getHoVaTen();
                int tongTask = 0;
                int quaHan = 0;
                int dangThucHien = 0;
                int hoanThanh = 0;
                int canLam = 0;

                // Đếm nhiệm vụ của nhân viên này
                for (NhiemVu task : allTasks) {
                    if (task.getNguoiPhuTrach() != null && task.getNguoiPhuTrach().equals(tenNV)) {
                        tongTask++;
                        String trangThai = task.getTrangThai();
                        if (trangThai != null) {
                            switch (trangThai) {
                                case "Quá hạn": quaHan++; break;
                                case "Đang làm": dangThucHien++; break;
                                case "Hoàn thành": hoanThanh++; break;
                                case "Cần làm": canLam++; break;
                            }
                        }
                    }
                }

                // Thêm hàng vào bảng
                model.addRow(new Object[]{
                    tenNV,
                    tongTask,
                    quaHan,
                    dangThucHien,
                    hoanThanh,
                    canLam
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // --- Helper 6: Hàm tạo ô tóm tắt (tái sử dụng) ---
    private JPanel createSummaryBox(String text, Color color) {
        JPanel box = new JPanel(new GridBagLayout());
        box.setBackground(color);
        box.setBorder(BorderFactory.createEtchedBorder());
        box.setPreferredSize(new Dimension(170, 70));

        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        box.add(label);
        return box;
    }
}