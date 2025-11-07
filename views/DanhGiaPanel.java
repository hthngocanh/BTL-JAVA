package views;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.FileWriter;

public class DanhGiaPanel extends JPanel {

    private JTable assessTable;
    private JTextArea commentArea;

    public DanhGiaPanel() {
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
        summaryBoxesPanel.add(createSummaryBox("Quá hạn: 2", new Color(255, 220, 220)));
        summaryBoxesPanel.add(createSummaryBox("Đang thực hiện: 1", new Color(220, 230, 255)));
        summaryBoxesPanel.add(createSummaryBox("Hoàn thành: 2", new Color(220, 255, 220)));
        summaryBoxesPanel.add(createSummaryBox("Cần làm: 1", new Color(230, 230, 230)));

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

        // Bộ lọc
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.setOpaque(false);
        filterPanel.setBorder(new EmptyBorder(5, 5, 5, 5));
        filterPanel.add(new JComboBox<>(new String[]{"Tất cả trạng thái"}));
        filterPanel.add(new JComboBox<>(new String[]{"Tất cả độ ưu tiên"}));
        contentPanel.add(filterPanel, BorderLayout.NORTH);

        // Bảng đánh giá
        String[] columns = {"STT", "Người phụ trách", "Tổng task", "Quá hạn", "Đang thực hiện",
                "Hoàn thành", "Cần làm", "Mức độ hoàn thành", "Nhận xét"};
        Object[][] data = {
                {"1", "Anh", 5, 2, 1, 2, 0, "", ""},
                {"2", "Bình", 3, 0, 0, 3, 0, "", ""}
        };
        assessTable = new JTable(new DefaultTableModel(data, columns));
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
