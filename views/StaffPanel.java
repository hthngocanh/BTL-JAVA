// Đặt file này trong cùng thư mục (hoặc package 'views')
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import java.awt.*;

public class StaffPanel extends JPanel {

    private JTable staffTable;
    private DefaultTableModel tableModel;

    public StaffPanel(JFrame ownerFrame) {
        setLayout(new BorderLayout(0, 10));
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(10, 10, 10, 10));

        // 1. HEADER (Tiêu đề + 3 ô tóm tắt)
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel mainTitle = new JLabel("Quản lý nhân viên");
        mainTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        mainTitle.setBorder(new EmptyBorder(0, 0, 10, 0));
        headerPanel.add(mainTitle, BorderLayout.NORTH);

        JPanel summaryPanel = new JPanel(new GridBagLayout());
        summaryPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 10, 0, 10);
        gbc.gridy = 0;

        // (Hàm createSummaryBox được copy vào cuối file)
        JPanel[] boxes = {
                createSummaryBox("Tổng nhân viên: 2", new Color(255, 220, 220)),
                createSummaryBox("Đang làm việc: 1", new Color(220, 230, 255)),
                createSummaryBox("Tổng nhiệm vụ: 2", new Color(220, 255, 220))
        };
        for (int i = 0; i < boxes.length; i++) {
            gbc.gridx = i;
            summaryPanel.add(boxes[i], gbc);
        }
        headerPanel.add(summaryPanel, BorderLayout.CENTER);
        add(headerPanel, BorderLayout.NORTH);

        // 2. CONTENT (Toolbar + Bảng)
        JPanel contentPanel = new JPanel(new BorderLayout(0, 10));
        contentPanel.setOpaque(false);

        // Toolbar
        JPanel topToolbar = new JPanel(new BorderLayout());
        topToolbar.setOpaque(false);
        JLabel tableTitle = new JLabel("Danh sách nhân viên");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        topToolbar.add(tableTitle, BorderLayout.WEST);

        JButton addBtn = new JButton("+ Thêm nhân viên");
        addBtn.setBackground(new Color(70, 130, 250));
        addBtn.setForeground(Color.WHITE);
        addBtn.setFocusPainted(false);
        addBtn.setOpaque(true);
        addBtn.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));

        topToolbar.add(addBtn, BorderLayout.EAST);
        contentPanel.add(topToolbar, BorderLayout.NORTH);

        // Bảng nhân viên
        String[] columns = {"Họ và tên", "Email", "Số điện thoại", "Vị trí", "Trạng thái", "Số nhiệm vụ", "Hành động"};
        Object[][] data = { // Dữ liệu mẫu
            {"Nguyễn Văn Anh", "anh@gmail.com", "090123456", "Developer", "Đang làm việc", 2, ""},
            {"Trần Thị Bình", "binh@gmail.com", "090789101", "Designer", "Nghỉ phép", 0, ""}
        };
        tableModel = new DefaultTableModel(data, columns);
        staffTable = new JTable(tableModel);
        staffTable.setRowHeight(30);

        // Thêm nút Sửa/Xóa (Cột cuối cùng, index 6)
        // (Yêu cầu các lớp ActionPanel, ButtonRenderer, ButtonEditor từ TaskManagerLayout)
        TableColumn actionColumn = staffTable.getColumnModel().getColumn(6);

        // (Sử dụng các lớp nội tương tự như TaskManagerLayout)
        // Nếu các lớp đó không truy cập được, bạn cần copy chúng vào đây
        // hoặc làm cho chúng public
        actionColumn.setCellRenderer(new TaskManagerLayout.ButtonRenderer());
        actionColumn.setCellEditor(new TaskManagerLayout.ButtonEditor(staffTable));
        actionColumn.setPreferredWidth(160);

        contentPanel.add(new JScrollPane(staffTable), BorderLayout.CENTER);
        add(contentPanel, BorderLayout.CENTER);

        // 3. Thêm sự kiện cho nút "+ Thêm nhân viên"
        addBtn.addActionListener(e -> {
            // (Yêu cầu file CreateStaffDialog.java)
            CreateStaffDialog dialog = new CreateStaffDialog(ownerFrame, tableModel);
            dialog.setVisible(true);
        });
    }

    // Hàm hỗ trợ (copy từ TaskManagerLayout)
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