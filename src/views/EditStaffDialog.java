package views;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableModel;
import dao.NhanVienDAO;
import model.NhanVien;
import java.awt.*;

/**
 * Dialog để chỉnh sửa thông tin nhân viên (UPDATE)
 * Hiển thị form với dữ liệu hiện tại và cho phép người dùng cập nhật
 */
public class EditStaffDialog extends JDialog {

    private JTextField nameField;
    private JTextField emailField;
    private JTextField phoneField;
    private JTextField positionField;
    private JComboBox<String> statusCombo;
    private NhanVien staff;  // Nhân viên đang được chỉnh sửa

    /**
     * Constructor - Khởi tạo dialog với thông tin nhân viên cần sửa
     * @param owner JFrame cha
     * @param staff Đối tượng NhanVien cần chỉnh sửa
     */
    public EditStaffDialog(Frame owner, NhanVien staff) {
        super(owner, "Chỉnh sửa thông tin nhân viên", true);
        this.staff = staff;
        initUI();
        loadStaffData();  // Load dữ liệu hiện tại vào form
    }

    /**
     * Khởi tạo giao diện dialog
     */
    private void initUI() {
        // --- PANEL CHÍNH ---
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));

        // --- PANEL TIÊU ĐỀ (NORTH) ---
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        JLabel dialogTitle = new JLabel("Chỉnh sửa thông tin nhân viên");
        dialogTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));

        JButton closeButton = new JButton("X");
        closeButton.setForeground(Color.RED);
        closeButton.setFocusPainted(false);
        closeButton.setContentAreaFilled(false);
        closeButton.setBorderPainted(false);
        closeButton.addActionListener(e -> dispose());

        titlePanel.add(dialogTitle, BorderLayout.CENTER);
        titlePanel.add(closeButton, BorderLayout.EAST);

        // Viền cho text field
        Border fieldBorder = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(170, 170, 170)),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        );

        // --- PANEL FORM (CENTER) ---
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Hàng 1: Họ và tên
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Họ và tên"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1.0;
        nameField = new JTextField();
        nameField.setBorder(fieldBorder);
        formPanel.add(nameField, gbc);

        // Hàng 2: Email
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0;
        formPanel.add(new JLabel("Email"), gbc);
        gbc.gridx = 1; gbc.gridy = 1;
        emailField = new JTextField();
        emailField.setBorder(fieldBorder);
        formPanel.add(emailField, gbc);

        // Hàng 3: Số điện thoại
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Số điện thoại"), gbc);
        gbc.gridx = 1; gbc.gridy = 2;
        phoneField = new JTextField();
        phoneField.setBorder(fieldBorder);
        formPanel.add(phoneField, gbc);

        // Hàng 4: Vị trí
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Vị trí"), gbc);
        gbc.gridx = 1; gbc.gridy = 3;
        positionField = new JTextField();
        positionField.setBorder(fieldBorder);
        formPanel.add(positionField, gbc);

        // Hàng 5: Trạng thái làm việc
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("Trạng thái làm việc"), gbc);
        gbc.gridx = 1; gbc.gridy = 4;
        statusCombo = new JComboBox<>(new String[]{"Đang làm việc", "Nghỉ việc", "Nghỉ phép"});
        formPanel.add(statusCombo, gbc);

        // --- PANEL NÚT BẤM (SOUTH) ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);

        JButton cancelButton = new JButton("HUỶ");
        cancelButton.addActionListener(e -> dispose());

        JButton updateButton = new JButton("Cập nhật");
        updateButton.setBackground(new Color(70, 130, 250));
        updateButton.setForeground(Color.WHITE);
        updateButton.setOpaque(true);
        updateButton.setBorderPainted(false);
        updateButton.addActionListener(e -> updateStaff());  // Gọi hàm cập nhật

        buttonPanel.add(cancelButton);
        buttonPanel.add(updateButton);

        // --- GHÉP VÀO JDIALOG ---
        mainPanel.add(titlePanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
        setUndecorated(true);
        pack();
        setLocationRelativeTo(getOwner());
    }

    /**
     * Load dữ liệu nhân viên hiện tại vào form
     * Điền các trường với thông tin đang có trong database
     */
    private void loadStaffData() {
        nameField.setText(staff.getHoVaTen());
        emailField.setText(staff.getEmail());
        phoneField.setText(staff.getSDT());
        positionField.setText(staff.getViTri());
        statusCombo.setSelectedItem(staff.getTrangThai());
    }

    /**
     * Cập nhật thông tin nhân viên (UPDATE)
     * Lấy dữ liệu từ form, gọi DAO để cập nhật database
     */
    private void updateStaff() {
        // Kiểm tra họ và tên không được để trống
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Họ và tên không được để trống!",
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            // Cập nhật thông tin vào đối tượng staff
            staff.setHoVaTen(nameField.getText().trim());
            staff.setEmail(emailField.getText().trim());
            staff.setSDT(phoneField.getText().trim());
            staff.setViTri(positionField.getText().trim());
            staff.setTrangThai((String) statusCombo.getSelectedItem());

            // Gọi DAO để cập nhật vào database
            NhanVienDAO dao = new NhanVienDAO();
            boolean success = dao.update(staff);

            if (success) {
                JOptionPane.showMessageDialog(this,
                    "Cập nhật thông tin nhân viên thành công!",
                    "Thành công",
                    JOptionPane.INFORMATION_MESSAGE);
                dispose();  // Đóng dialog
            } else {
                JOptionPane.showMessageDialog(this,
                    "Lỗi khi cập nhật thông tin nhân viên!",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Lỗi: " + e.getMessage(),
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}
