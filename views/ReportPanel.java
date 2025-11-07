package views; // (Giữ nguyên package của bạn)

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ReportPanel extends JPanel {

    public ReportPanel() {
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
        JLabel mainTitle = new JLabel("Báo cáo & Thống kê");
        mainTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        mainTitle.setBorder(new EmptyBorder(0, 0, 10, 0));
        headerPanel.add(mainTitle, BorderLayout.NORTH); // Tiêu đề ở trên cùng

        // 3. Panel 4 ô tóm tắt chung
        // (Gọi hàm helper và thêm vào GIỮA headerPanel)
        JPanel commonSummaryPanel = createCommonSummaryPanel();
        headerPanel.add(commonSummaryPanel, BorderLayout.CENTER);

        // 4. Thêm headerPanel (chứa cả tiêu đề và 4 ô) vào panel chính
        add(headerPanel, BorderLayout.NORTH);

        // =========================================================

        // 5. JTabbedPane (Thanh tab chính)
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tabbedPane.setBackground(Color.WHITE);

        // 6. Thêm 4 tab vào
        // (Các hàm helper bên dưới đã được sửa để KHÔNG tạo 4 ô chung nữa)
        tabbedPane.addTab("Theo trạng thái", createTrangThaiTab());
        tabbedPane.addTab("Theo độ ưu tiên", createDoUuTienTab());
        tabbedPane.addTab("Theo deadline", createDeadlineTab());
        tabbedPane.addTab("Theo nhân viên", createNhanVienTab());

        add(tabbedPane, BorderLayout.CENTER); // Thêm thanh tab vào giữa
    }

    // --- Helper 1: Panel 4 ô tóm tắt chung ---
    private JPanel createCommonSummaryPanel() {
        JPanel summaryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        summaryPanel.setOpaque(false);
        summaryPanel.add(createSummaryBox("Quá hạn: 2", new Color(255, 220, 220)));
        summaryPanel.add(createSummaryBox("Đang thực hiện: 1", new Color(220, 230, 255)));
        summaryPanel.add(createSummaryBox("Hoàn thành: 2", new Color(220, 255, 220)));
        summaryPanel.add(createSummaryBox("Cần làm: 1", new Color(230, 230, 230)));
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
        // <<< ĐÃ XÓA 4 Ô TÓM TẮT CHUNG KHỎI ĐÂY

        // Bảng Deadline
        String[] cols = {"Tiêu đề", "Người phụ trách", "Độ ưu tiên", "Deadline", "Còn lại"};
        Object[][] data = {
            {"Task 1", "Anh", "Cao", "2025-11-10", "3 ngày"},
            {"Task 2", "Bình", "Trung bình", "2025-11-01", "Quá hạn"}
        };
        JTable table = new JTable(new DefaultTableModel(data, cols));
        table.setRowHeight(30);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    // --- Helper 5: Giao diện Tab 4 "Theo nhân viên" ---
    private JPanel createNhanVienTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        // <<< ĐÃ XÓA 4 Ô TÓM TẮT CHUNG KHỎI ĐÂY

        // Bảng Nhân viên
        String[] cols = {"Nhân viên", "Tổng task", "Quá hạn", "Đang thực hiện", "Hoàn thành", "Cần làm"};
        Object[][] data = {
            {"Anh", 3, 1, 1, 1, 0},
            {"Bình", 2, 1, 0, 1, 0}
        };
        JTable table = new JTable(new DefaultTableModel(data, cols));
        table.setRowHeight(30);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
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