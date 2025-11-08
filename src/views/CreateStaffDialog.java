package views;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableModel;

import dao.NhanVienDAO;
import model.NhanVien;

import java.awt.*;

public class CreateStaffDialog extends JDialog {

    private JTextField nameField;
    private JTextField emailField;
    private JTextField phoneField;
    private JTextField positionField;
    private JComboBox<String> statusCombo;

    private DefaultTableModel tableModel;

    public CreateStaffDialog(Frame owner, DefaultTableModel model) {
        super(owner, "Thêm nhân viên mới", true);
        this.tableModel = model;
        initUI();
    }

    private void initUI() {
        // --- PANEL CHÍNH ---
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));

        // --- PANEL TIÊU ĐỀ (NORTH) ---
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        JLabel dialogTitle = new JLabel("Thêm nhân viên mới");
        dialogTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        JButton closeButton = new JButton("X");
        closeButton.setForeground(Color.RED);
        closeButton.setFocusPainted(false);
        closeButton.setContentAreaFilled(false);
        closeButton.setBorderPainted(false);
        closeButton.addActionListener(e -> dispose());
        titlePanel.add(dialogTitle, BorderLayout.CENTER);
        titlePanel.add(closeButton, BorderLayout.EAST);

        // Viền "stroke"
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
        statusCombo = new JComboBox<>(new String[]{"Đang làm", "Cần làm","Hoàn thành", "Quá hạn"});
        formPanel.add(statusCombo, gbc);

        // --- PANEL NÚT BẤM (SOUTH) ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);
        JButton cancelButton = new JButton("HUỶ");
        cancelButton.addActionListener(e -> dispose());
        JButton createButton = new JButton("Thêm nhân viên");
        createButton.setBackground(new Color(70, 130, 250));
        createButton.setForeground(Color.WHITE);
        createButton.setOpaque(true);
        createButton.setBorderPainted(false);
        createButton.addActionListener(e -> createStaff());

        buttonPanel.add(cancelButton);
        buttonPanel.add(createButton);

        // --- GHÉP VÀO JDIALOG ---
        mainPanel.add(titlePanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
        setUndecorated(true);
        pack();
        setLocationRelativeTo(getOwner());
    }

    // Hàm xử lý khi ấn nút "Thêm nhân viên"
    private void createStaff() {
        String name = nameField.getText();
        if (name.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Họ và tên không được để trống!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
// lien ket voi DAO
        NhanVien newStaff = new NhanVien(
            "",
        nameField.getText(),
        emailField.getText(),
        phoneField.getText(),
        positionField.getText(),
        (String) statusCombo.getSelectedItem(),
        ""
    );
        NhanVienDAO dao = new NhanVienDAO();
        dao.insert(newStaff);

        // Thêm hàng mới vào JTable
        // Thứ tự: "Họ và tên", "Email", "Số điện thoại", "Vị trí", "Trạng thái", "Số nhiệm vụ", "Hành động"
        tableModel.addRow(new Object[]{
            name,
            emailField.getText(),
            phoneField.getText(),
            positionField.getText(),
            (String) statusCombo.getSelectedItem(),
            0, // Nhiệm vụ mặc định là 0
            "" // Cột hành động
        });

        dispose();
    }
}