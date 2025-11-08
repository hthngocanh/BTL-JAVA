package views;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;

import dao.NhanVienDAO;
import model.NhanVien;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class StaffPanel extends JPanel {

    private JTable staffTable;
    private DefaultTableModel tableModel;
    private NhanVienDAO nhanVienDAO;
    private JFrame ownerFrame;
    private JPanel[] summaryBoxes;

    public StaffPanel(JFrame ownerFrame) {
        this.ownerFrame = ownerFrame;
        this.nhanVienDAO = new NhanVienDAO();
        setLayout(new BorderLayout(0, 10));
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(10, 10, 10, 10));

        // 1. HEADER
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

        // Tạo summary boxes với giá trị tạm thời (sẽ cập nhật sau khi load data)
        summaryBoxes = new JPanel[]{
                createSummaryBox("Tổng nhân viên: 0", new Color(255, 220, 220)),
                createSummaryBox("Đang làm việc: 0", new Color(220, 230, 255)),
                createSummaryBox("Nghỉ việc: 0", new Color(230, 230, 230))
        };
        for (int i = 0; i < summaryBoxes.length; i++) {
            gbc.gridx = i;
            summaryPanel.add(summaryBoxes[i], gbc);
        }
        headerPanel.add(summaryPanel, BorderLayout.CENTER);
        add(headerPanel, BorderLayout.NORTH);

        // 2. CONTENT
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
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6; // Chỉ cho phép edit cột "Hành động"
            }
        };

        staffTable = new JTable(tableModel);
        staffTable.setRowHeight(30);

        // Thêm nút Sửa/Xóa
        TableColumn actionColumn = staffTable.getColumnModel().getColumn(6);
        actionColumn.setCellRenderer(new ButtonRenderer());
        actionColumn.setCellEditor(new ButtonEditor(staffTable));
        actionColumn.setPreferredWidth(160);

        contentPanel.add(new JScrollPane(staffTable), BorderLayout.CENTER);
        add(contentPanel, BorderLayout.CENTER);

        // 3. Sự kiện
        addBtn.addActionListener(e -> {
            // Mở dialog thêm nhân viên mới
            CreateStaffDialog dialog = new CreateStaffDialog(ownerFrame, tableModel);
            dialog.setVisible(true);
            // Sau khi đóng dialog, reload lại data từ database
            loadData();
        });

        // 4. Load data từ database
        loadData();
    }

    /**
     * Load dữ liệu nhân viên từ database và hiển thị lên bảng (READ)
     * Đồng thời cập nhật các summary boxes
     */
    private void loadData() {
        tableModel.setRowCount(0);  // Xóa dữ liệu cũ

        // Biến đếm số lượng nhân viên theo trạng thái
        int tongNhanVien = 0;
        int dangLamViec = 0;
        int nghiViec = 0;

        try {
            // Lấy toàn bộ nhân viên từ database
            List<NhanVien> list = nhanVienDAO.getAll();
            tongNhanVien = list.size();

            // Duyệt qua từng nhân viên và thêm vào bảng
            for (NhanVien nv : list) {
                tableModel.addRow(new Object[]{
                        nv.getHoVaTen(),
                        nv.getEmail(),
                        nv.getSDT(),
                        nv.getViTri(),
                        nv.getTrangThai(),
                        nv.getNhiemVu() != null ? nv.getNhiemVu() : "0",  // Số nhiệm vụ
                        ""  // Cột hành động (chứa nút Sửa/Xóa)
                });

                // Đếm số lượng theo trạng thái
                String trangThai = nv.getTrangThai();
                if (trangThai != null) {
                    if (trangThai.equals("Đang làm việc")) {
                        dangLamViec++;
                    } else if (trangThai.equals("Nghỉ việc")) {
                        nghiViec++;
                    }
                }
            }

            // Cập nhật summary boxes
            updateSummaryBoxes(tongNhanVien, dangLamViec, nghiViec);

            System.out.println("✅ Đã load " + list.size() + " nhân viên từ database");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi load dữ liệu: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Cập nhật giá trị cho các summary boxes
     */
    private void updateSummaryBoxes(int tongNhanVien, int dangLamViec, int nghiViec) {
        if (summaryBoxes.length >= 3) {
            updateBoxText(summaryBoxes[0], "Tổng nhân viên: " + tongNhanVien);
            updateBoxText(summaryBoxes[1], "Đang làm việc: " + dangLamViec);
            updateBoxText(summaryBoxes[2], "Nghỉ việc: " + nghiViec);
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

    // Hàm hỗ trợ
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

    // ===== CÁC INNER CLASS CHO BUTTON ACTION =====

    // Button Renderer
    class ButtonRenderer implements TableCellRenderer {
        private final ActionPanel panel = new ActionPanel();

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                     boolean isSelected, boolean hasFocus,
                                                     int row, int column) {
            panel.setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);
            return panel;
        }
    }

    // Button Editor
    class ButtonEditor extends AbstractCellEditor implements TableCellEditor {
        private final ActionPanel panel;
        private final JTable table;
        private int row;

        public ButtonEditor(JTable table) {
            this.table = table;
            this.panel = new ActionPanel();

            // Sự kiện nút Sửa (UPDATE)
            panel.getEditButton().addActionListener(e -> {
                try {
                    // Lấy thông tin từ hàng đang chọn
                    String hoVaTen = (String) table.getValueAt(row, 0);
                    String email = (String) table.getValueAt(row, 1);
                    String sdt = (String) table.getValueAt(row, 2);
                    String viTri = (String) table.getValueAt(row, 3);
                    String trangThai = (String) table.getValueAt(row, 4);
                    String nhiemVu = (String) table.getValueAt(row, 5);

                    // Tìm nhân viên trong database để lấy ID
                    List<NhanVien> allStaff = nhanVienDAO.getAll();
                    NhanVien staffToEdit = null;
                    for (NhanVien nv : allStaff) {
                        if (nv.getHoVaTen().equals(hoVaTen)) {
                            staffToEdit = nv;
                            break;
                        }
                    }

                    if (staffToEdit != null) {
                        // Mở dialog sửa nhân viên
                        EditStaffDialog dialog = new EditStaffDialog(ownerFrame, staffToEdit);
                        dialog.setVisible(true);

                        // Sau khi đóng dialog, reload lại data
                        loadData();
                    } else {
                        JOptionPane.showMessageDialog(table, "Không tìm thấy nhân viên!");
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(table, "Lỗi: " + ex.getMessage());
                    ex.printStackTrace();
                }
                fireEditingStopped();
            });

            // Sự kiện nút Xóa (DELETE)
            panel.getDeleteButton().addActionListener(e -> {
                String hoVaTen = (String) table.getValueAt(row, 0);

                // Hiển thị hộp thoại xác nhận xóa
                int confirm = JOptionPane.showConfirmDialog(table,
                    "Bạn có chắc muốn xóa nhân viên '" + hoVaTen + "'?",
                    "Xác nhận xóa",
                    JOptionPane.YES_NO_OPTION);

                if (confirm == JOptionPane.YES_OPTION) {
                    try {
                        // Tìm nhân viên trong database để lấy ID
                        List<NhanVien> allStaff = nhanVienDAO.getAll();
                        NhanVien staffToDelete = null;
                        for (NhanVien nv : allStaff) {
                            if (nv.getHoVaTen().equals(hoVaTen)) {
                                staffToDelete = nv;
                                break;
                            }
                        }

                        if (staffToDelete != null) {
                            // Xóa từ database
                            boolean success = nhanVienDAO.delete(staffToDelete.getId());

                            if (success) {
                                JOptionPane.showMessageDialog(table, "Đã xóa nhân viên thành công!");
                                // Reload lại data từ database
                                loadData();
                            } else {
                                JOptionPane.showMessageDialog(table, "Lỗi khi xóa nhân viên từ database!");
                            }
                        } else {
                            JOptionPane.showMessageDialog(table, "Không tìm thấy nhân viên!");
                        }
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(table, "Lỗi: " + ex.getMessage());
                        ex.printStackTrace();
                    }
                }
                fireEditingStopped();
            });
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                                                   boolean isSelected, int row, int column) {
            this.row = row;
            panel.setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);
            return panel;
        }

        @Override
        public Object getCellEditorValue() {
            return null;
        }
    }

    // Action Panel chứa 2 nút
    class ActionPanel extends JPanel {
        private final JButton editButton = new JButton("Sửa");
        private final JButton deleteButton = new JButton("Xóa");

        public ActionPanel() {
            setLayout(new FlowLayout(FlowLayout.CENTER, 5, 0));
            setBackground(Color.WHITE);
            Insets margin = new Insets(2, 5, 2, 5);
            editButton.setMargin(margin);
            deleteButton.setMargin(margin);
            add(editButton);
            add(deleteButton);
        }

        public JButton getEditButton() { return editButton; }
        public JButton getDeleteButton() { return deleteButton; }
    }
}