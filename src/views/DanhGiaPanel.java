package views;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.FileWriter;
import java.util.List;
import dao.NhiemVuDAO;
import dao.NhanVienDAO;
import model.NhiemVu;
import model.NhanVien;

public class DanhGiaPanel extends JPanel {

    private JTable assessTable;
    private JTextArea commentArea;
    private NhiemVuDAO nhiemVuDAO;
    private NhanVienDAO nhanVienDAO;
    private JComboBox<String> statusFilterCombo;
    private JComboBox<String> priorityFilterCombo;
    private JTextField searchField;

    public DanhGiaPanel() {
        nhiemVuDAO = new NhiemVuDAO();
        nhanVienDAO = new NhanVienDAO();
        
        setLayout(new BorderLayout(0, 10));
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(10, 10, 10, 10));

        // ===================== HEADER =====================
        JLabel mainTitle = new JLabel("Đánh giá mức độ hoàn thành");
        mainTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        mainTitle.setBorder(new EmptyBorder(0, 0, 10, 0));

        // 4 ô tóm tắt
        JPanel summaryBoxesPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        summaryBoxesPanel.setOpaque(false);
        summaryBoxesPanel.add(createSummaryBox("Quá hạn: 0", new Color(255, 220, 220)));
        summaryBoxesPanel.add(createSummaryBox("Đang thực hiện: 0", new Color(220, 230, 255)));
        summaryBoxesPanel.add(createSummaryBox("Hoàn thành: 0", new Color(220, 255, 220)));
        summaryBoxesPanel.add(createSummaryBox("Cần làm: 0", new Color(230, 230, 230)));

        // Nút CSV
        JButton exportButton = new JButton("Xuất CSV");
        exportButton.addActionListener(e -> exportTableToCSV(assessTable, "danhgia.csv"));
        JPanel csvPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        csvPanel.setOpaque(false);
        csvPanel.add(exportButton);

        // Panel trung tâm header
        JPanel headerCenterPanel = new JPanel(new BorderLayout());
        headerCenterPanel.setOpaque(false);
        headerCenterPanel.add(summaryBoxesPanel, BorderLayout.CENTER);
        headerCenterPanel.add(csvPanel, BorderLayout.SOUTH);

        // Panel Header chính
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.add(mainTitle, BorderLayout.NORTH);
        headerPanel.add(headerCenterPanel, BorderLayout.CENTER);

        add(headerPanel, BorderLayout.NORTH);

        // ===================== CONTENT =====================
        JPanel contentPanel = new JPanel(new BorderLayout(0, 10));
        contentPanel.setOpaque(false);
        contentPanel.setBorder(BorderFactory.createEtchedBorder());

        // Bộ lọc và tìm kiếm
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.setOpaque(false);
        filterPanel.setBorder(new EmptyBorder(5, 5, 5, 5));
        
        // Tìm kiếm
        filterPanel.add(new JLabel("Tìm kiếm:"));
        searchField = new JTextField(15);
        filterPanel.add(searchField);
        
        JButton searchBtn = new JButton("🔍");
        searchBtn.addActionListener(e -> performSearch());
        filterPanel.add(searchBtn);
        
        // Lọc theo trạng thái
        filterPanel.add(new JLabel("Trạng thái:"));
        statusFilterCombo = new JComboBox<>(new String[]{
            "Tất cả", "Cần làm", "Đang làm", "Hoàn thành", "Quá hạn"
        });
        statusFilterCombo.addActionListener(e -> applyFilters());
        filterPanel.add(statusFilterCombo);
        
        // Lọc theo độ ưu tiên
        filterPanel.add(new JLabel("Độ ưu tiên:"));
        priorityFilterCombo = new JComboBox<>(new String[]{
            "Tất cả", "Cao", "Trung bình", "Thấp"
        });
        priorityFilterCombo.addActionListener(e -> applyFilters());
        filterPanel.add(priorityFilterCombo);
        
        // Nút sắp xếp deadline
        JButton sortByDeadlineBtn = new JButton("⏰ Sắp xếp theo deadline");
        sortByDeadlineBtn.addActionListener(e -> sortByDeadline());
        filterPanel.add(sortByDeadlineBtn);
        
        contentPanel.add(filterPanel, BorderLayout.NORTH);

        // Bảng đánh giá
        String[] columns = {"ID", "Tiêu đề", "Người phụ trách", "Trạng thái", "Độ ưu tiên",
                "Hạn chót", "Mức độ hoàn thành", "Nhận xét"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        assessTable = new JTable(model);
        assessTable.setRowHeight(30);

        contentPanel.add(new JScrollPane(assessTable), BorderLayout.CENTER);
        add(contentPanel, BorderLayout.CENTER);

        // ===================== BOTTOM PANEL =====================
        JPanel bottomPanel = new JPanel(new BorderLayout(0, 10));
        bottomPanel.setOpaque(false);

        commentArea = new JTextArea(3, 10);
        JPanel commentPanel = new JPanel(new BorderLayout(0, 5));
        commentPanel.setOpaque(false);
        commentPanel.add(new JLabel("Nhận xét tổng thể"), BorderLayout.NORTH);
        commentPanel.add(new JScrollPane(commentArea), BorderLayout.CENTER);

        JButton saveButton = new JButton("LƯU ĐÁNH GIÁ");
        saveButton.setBackground(new Color(70, 130, 250));
        saveButton.setForeground(Color.WHITE);
        saveButton.setOpaque(true);
        saveButton.setBorderPainted(false);
        saveButton.addActionListener(e -> JOptionPane.showMessageDialog(this, "Đánh giá đã được lưu!"));

        JPanel savePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        savePanel.setOpaque(false);
        savePanel.add(saveButton);

        bottomPanel.add(commentPanel, BorderLayout.CENTER);
        bottomPanel.add(savePanel, BorderLayout.SOUTH);

        add(bottomPanel, BorderLayout.SOUTH);
        
        // Load dữ liệu ban đầu
        loadAllTasks();
    }
    
    /**
     * Load tất cả nhiệm vụ vào bảng
     */
    private void loadAllTasks() {
        try {
            List<NhiemVu> tasks = nhiemVuDAO.getAll();
            updateTable(tasks);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Thực hiện tìm kiếm
     */
    private void performSearch() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            loadAllTasks();
            return;
        }
        
        try {
            List<NhiemVu> tasks = nhiemVuDAO.search(keyword);
            updateTable(tasks);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Áp dụng bộ lọc
     */
    private void applyFilters() {
        String statusFilter = (String) statusFilterCombo.getSelectedItem();
        String priorityFilter = (String) priorityFilterCombo.getSelectedItem();
        
        try {
            List<NhiemVu> tasks;
            
            // Lọc theo trạng thái
            if (!"Tất cả".equals(statusFilter)) {
                tasks = nhiemVuDAO.filterByStatus(statusFilter);
            } else {
                tasks = nhiemVuDAO.getAll();
            }
            
            // Lọc thêm theo độ ưu tiên
            if (!"Tất cả".equals(priorityFilter)) {
                tasks = tasks.stream()
                    .filter(t -> priorityFilter.equals(t.getDoUuTien()))
                    .collect(java.util.stream.Collectors.toList());
            }
            
            updateTable(tasks);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Sắp xếp theo deadline
     */
    private void sortByDeadline() {
        try {
            List<NhiemVu> tasks = nhiemVuDAO.getAllSortedByDeadline();
            updateTable(tasks);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Cập nhật bảng với danh sách nhiệm vụ
     */
    private void updateTable(List<NhiemVu> tasks) {
        DefaultTableModel model = (DefaultTableModel) assessTable.getModel();
        model.setRowCount(0);
        
        for (NhiemVu task : tasks) {
            model.addRow(new Object[]{
                task.getId(),
                task.getTen(),
                task.getNguoiPhuTrach() != null ? task.getNguoiPhuTrach() : "",
                task.getTrangThai(),
                task.getDoUuTien(),
                task.getHanChot() != null ? task.getHanChot().toString() : "",
                task.getMucDoHoanThanh() != null ? task.getMucDoHoanThanh() : "0",
                task.getNhanXet() != null ? task.getNhanXet() : ""
            });
        }
    }

    // ===================== HỖ TRỢ =====================
    private JPanel createSummaryBox(String text, Color color) {
        JPanel box = new JPanel();
        box.setBackground(color);
        box.setBorder(BorderFactory.createEtchedBorder());
        box.setPreferredSize(new Dimension(150, 60));
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        box.add(label);
        return box;
    }

    private static void exportTableToCSV(JTable table, String path) {
        try (FileWriter csv = new FileWriter(path)) {
            DefaultTableModel model = (DefaultTableModel) table.getModel();
            // Header
            for (int i = 0; i < model.getColumnCount(); i++) {
                csv.write(model.getColumnName(i));
                if (i < model.getColumnCount() - 1) csv.write(",");
            }
            csv.write("\n");
            // Data
            for (int r = 0; r < model.getRowCount(); r++) {
                for (int c = 0; c < model.getColumnCount(); c++) {
                    Object val = model.getValueAt(r, c);
                    csv.write(val != null ? val.toString() : "");
                    if (c < model.getColumnCount() - 1) csv.write(",");
                }
                csv.write("\n");
            }
            JOptionPane.showMessageDialog(table, "Xuất CSV thành công: " + path);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(table, "Lỗi khi xuất CSV!");
        }
    }

    // ===================== MAIN TEST =====================
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Demo Đánh Giá");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1000, 600);
            frame.add(new DanhGiaPanel());
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
