package views;

import javax.swing.*;
import javax.swing.table.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.*;
import java.io.FileWriter;
import java.sql.Date;
import java.time.LocalDate;

import dao.NhanVienDAO;
import dao.NhiemVuDAO;
import model.NhiemVu;

// Demo class Task
class Task {
    private String id;
    private String tieuDe;
    private String moTa;
    private String trangThai;
    private String nguoiPhuTrach;
    private String doUuTien;
    private Date ngayTao;
    private Date hanChot;
    private String mucDoHoanThanh;
    private String nhanXet;

    public Task(String id, String tieuDe, String moTa, String trangThai, String nguoiPhuTrach,
                String doUuTien, Date ngayTao, Date hanChot, String mucDoHoanThanh, String nhanXet) {
        this.id = id;
        this.tieuDe = tieuDe;
        this.moTa = moTa;
        this.trangThai = trangThai;
        this.nguoiPhuTrach = nguoiPhuTrach;
        this.doUuTien = doUuTien;
        this.ngayTao = ngayTao;
        this.hanChot = hanChot;
        this.mucDoHoanThanh = mucDoHoanThanh;
        this.nhanXet = nhanXet;
    }

    public String getId() { return id; }
    public String getTitle() { return tieuDe; }
    public String getDescription() { return moTa; }
    public String getAssignedUser() { return nguoiPhuTrach; }
    public String getStatus() { return trangThai; }
    public String getPriority() { return doUuTien; }
    public Date getDeadline() { return hanChot; }
    public Date getNgayTao() { return ngayTao; }
    public String getMucDoHoanThanh() { return mucDoHoanThanh; }
    public String getNhanXet() { return nhanXet; }

    public void setTitle(String tieuDe) { this.tieuDe = tieuDe; }
    public void setDescription(String moTa) { this.moTa = moTa; }
    public void setAssignedUser(String nguoiPhuTrach) { this.nguoiPhuTrach = nguoiPhuTrach; }
    public void setStatus(String trangThai) { this.trangThai = trangThai; }
    public void setPriority(String doUuTien) { this.doUuTien = doUuTien; }
    public void setDeadline(Date hanChot) { this.hanChot = hanChot; }
    public void setMucDoHoanThanh(String mucDoHoanThanh) { this.mucDoHoanThanh = mucDoHoanThanh; }
    public void setNhanXet(String nhanXet) { this.nhanXet = nhanXet; }
}

// Dialog tạo hoặc sửa nhiệm vụ
class CreateTaskDialog extends JDialog {
    public enum Mode { CREATE, EDIT }
    private DefaultTableModel tableModel;
    private Mode mode;
    private Task task;
    private Task createdTask = null;
    private int editingRow = -1;

    private JTextField titleField;
    private JTextArea descriptionArea;
    private JComboBox<String> assignedUserCombo;
    private JComboBox<String> statusCombo;
    private JComboBox<String> priorityCombo;
    private JTextField deadlineField;

    public CreateTaskDialog(Frame owner, DefaultTableModel model) {
        super(owner, true);
        this.mode = Mode.CREATE;
        this.tableModel = model;
        initUI();
    }

    public CreateTaskDialog(Frame owner, Task task, DefaultTableModel model, int editingRow) {
        super(owner, true);
        this.mode = Mode.EDIT;
        this.task = task;
        this.tableModel = model;
        this.editingRow = editingRow; // 👈 NHỚ VỊ TRÍ HÀNG ĐANG EDIT
        initUI();
        loadTaskData(task);
    }
    private void loadTaskData(Task task) {
        titleField.setText(task.getTitle());
        descriptionArea.setText(task.getDescription());
        assignedUserCombo.setSelectedItem(task.getAssignedUser());
        statusCombo.setSelectedItem(task.getStatus());
        priorityCombo.setSelectedItem(task.getPriority());
        deadlineField.setText(task.getDeadline().toString());
    }

    public Task getCreatedTask() { return createdTask; }

    private void initUI() {
        JPanel mainPanel = new JPanel(new BorderLayout(10,10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10,15,10,15));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createLineBorder(Color.GRAY,2));

        // Header
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        JLabel dialogTitle = new JLabel(mode==Mode.CREATE?"Tạo nhiệm vụ mới":"Cập nhật nhiệm vụ");
        dialogTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        JButton closeButton = new JButton("X");
        closeButton.setForeground(Color.RED);
        closeButton.setFocusPainted(false);
        closeButton.setContentAreaFilled(false);
        closeButton.setBorderPainted(false);
        closeButton.addActionListener(e -> dispose());
        titlePanel.add(dialogTitle, BorderLayout.CENTER);
        titlePanel.add(closeButton, BorderLayout.EAST);

        // Form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,5,5,5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx=0; gbc.gridy=0;
        formPanel.add(new JLabel("Tiêu đề"), gbc);
        gbc.gridx=1; gbc.gridy=0; gbc.gridwidth=2; gbc.fill=GridBagConstraints.HORIZONTAL;
        titleField = new JTextField(25);
        formPanel.add(titleField, gbc);

        gbc.gridx=0; gbc.gridy=1;
        formPanel.add(new JLabel("moTa"), gbc);
        gbc.gridx=1; gbc.gridy=1; gbc.gridwidth=2; gbc.fill=GridBagConstraints.HORIZONTAL;
        descriptionArea = new JTextArea(4,25);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        JScrollPane scrollDesc = new JScrollPane(descriptionArea);
        formPanel.add(scrollDesc, gbc);

        gbc.gridx=0; gbc.gridy=2; gbc.gridwidth=1; gbc.fill=GridBagConstraints.NONE;
        formPanel.add(new JLabel("Người phụ trách"), gbc);
        gbc.gridx=1; gbc.gridy=2; gbc.gridwidth=2; gbc.fill=GridBagConstraints.HORIZONTAL;
        assignedUserCombo = new JComboBox<>(new String[]{"Nguyen Van A","Tran Thi B","Le Van C"});
        formPanel.add(assignedUserCombo, gbc);

        gbc.gridwidth=1; gbc.fill=GridBagConstraints.NONE;
        gbc.gridx=0; gbc.gridy=3;
        formPanel.add(new JLabel("Trạng thái"), gbc);
        gbc.gridx=1; gbc.gridy=3;
        statusCombo = new JComboBox<>(new String[]{"Đang làm", "Cần làm","Hoàn thành", "Quá hạn"});
        formPanel.add(statusCombo, gbc);

        gbc.gridx=2; gbc.gridy=3;
        JPanel priorityPanel = new JPanel(new FlowLayout(FlowLayout.LEFT,5,0));
        priorityPanel.setOpaque(false);
        priorityPanel.add(new JLabel("Độ ưu tiên"));
        priorityCombo = new JComboBox<>(new String[]{"Thấp","Trung bình","Cao"});
        priorityPanel.add(priorityCombo);
        formPanel.add(priorityPanel, gbc);

        gbc.gridx=0; gbc.gridy=4; gbc.gridwidth=2; gbc.fill=GridBagConstraints.HORIZONTAL;
        formPanel.add(new JLabel("Deadline"), gbc);
        gbc.gridx=1; gbc.gridy=4; gbc.gridwidth=2; gbc.fill=GridBagConstraints.HORIZONTAL;
        deadlineField = new JTextField(25);
        formPanel.add(deadlineField, gbc);


        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);
        JButton cancelButton = new JButton("HỦY");
        cancelButton.addActionListener(e->dispose());
        JButton saveButton = new JButton(mode==Mode.CREATE?"Tạo nhiệm vụ":"Cập nhật nhiệm vụ");
        saveButton.setBackground(new Color(70,130,250));
        saveButton.setForeground(Color.WHITE);
        saveButton.setOpaque(true);
        saveButton.setBorderPainted(false);

        saveButton.addActionListener(e -> taoHoacCapNhatNhiemVu());
        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);

        mainPanel.add(titlePanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
        setUndecorated(true);
        pack();
        setLocationRelativeTo(getOwner());
    }
// PHƯƠNG THỨC ĐƠN GIẢN HƠN - THỬ TẤT CẢ ĐỊNH DẠNG
private LocalDate parseDate(String dateText) {
    dateText = dateText.trim();

    // Danh sách các định dạng hỗ trợ
    String[] patterns = {
        "yyyy-M-d", "yyyy/MM/dd", "yyyy/M/d", "yyyy-MM-dd",
        "dd/MM/yyyy", "d/M/yyyy", "dd-MM-yyyy", "d-M-yyyy"
    };

    for (String pattern : patterns) {
        try {
            java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern(pattern);
            return LocalDate.parse(dateText, formatter);
        } catch (Exception e) {
            // Thử định dạng tiếp theo
            continue;
        }
    }

    throw new IllegalArgumentException("Không thể parse ngày: " + dateText);
}
    private void taoHoacCapNhatNhiemVu (){
        String title = titleField.getText();
        if (title.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tiêu đề không được để trống!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
    String hanChotText = deadlineField.getText().trim();
    if (hanChotText.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Hạn chót không được để trống!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        return;
    }

    LocalDate hanChot = parseDate(hanChotText);
    java.sql.Date hanChotSQL = java.sql.Date.valueOf(hanChot);
       NhiemVu nhiemVu = new NhiemVu(
            "",  // id
            titleField.getText(),  // ten
            descriptionArea.getText(),  // moTa
            statusCombo.getSelectedItem().toString(),  // trangThai
            assignedUserCombo.getSelectedItem().toString(),  // nguoiPhuTrach
            priorityCombo.getSelectedItem().toString(),  // doUuTien
            hanChot,
            LocalDate.now(),
            ""  ,  // mucDoHoanThanh
            ""// nhanXet
        );

        NhiemVuDAO dao = new NhiemVuDAO();
            if (mode == Mode.CREATE) {
            tableModel.addRow(new Object[]{
                nhiemVu.getId(),
                titleField.getText(),
                descriptionArea.getText(),
                statusCombo.getSelectedItem().toString(),
                assignedUserCombo.getSelectedItem().toString(),
                priorityCombo.getSelectedItem().toString(),
                deadlineField.getText(),
                "0",
                ""
            });

        } else {
            // dao.update(nhiemVu);
            // if(editingRow >= 0) {
            //     tableModel.setValueAt(titleField.getText(), editingRow, 1);
            //     tableModel.setValueAt(descriptionArea.getText(), editingRow, 2);
            //     tableModel.setValueAt(statusCombo.getSelectedItem().toString(), editingRow, 3);
            //     tableModel.setValueAt(assignedUserCombo.getSelectedItem().toString(), editingRow, 4);
            //     tableModel.setValueAt(priorityCombo.getSelectedItem().toString(), editingRow, 5);
            //     tableModel.setValueAt(deadlineField.getText(), editingRow, 6);
            // }
        }
            dispose();
        }
}
