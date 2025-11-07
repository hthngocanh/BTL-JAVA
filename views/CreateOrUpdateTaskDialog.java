package views;
import javax.swing.*;
import java.awt.*;

// Class Task mẫu
class Task {
    private int id;
    private String title;
    private String description;
    private String assignedUser;
    private String status;
    private String priority;
    private String deadline;

    public Task(int id, String title, String description, String assignedUser,
                String status, String priority, String deadline) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.assignedUser = assignedUser;
        this.status = status;
        this.priority = priority;
        this.deadline = deadline;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getAssignedUser() { return assignedUser; }
    public String getStatus() { return status; }
    public String getPriority() { return priority; }
    public String getDeadline() { return deadline; }

    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setAssignedUser(String assignedUser) { this.assignedUser = assignedUser; }
    public void setStatus(String status) { this.status = status; }
    public void setPriority(String priority) { this.priority = priority; }
    public void setDeadline(String deadline) { this.deadline = deadline; }
}

// Dialog tạo hoặc sửa nhiệm vụ
public class CreateOrUpdateTaskDialog extends JDialog {

    public enum Mode { CREATE, EDIT }

    private Mode mode;
    private Task task; // Dùng khi chỉnh sửa

    private JTextField titleField;
    private JTextArea descriptionArea;
    private JComboBox<String> assignedUserCombo;
    private JComboBox<String> statusCombo;
    private JComboBox<String> priorityCombo;
    private JTextField deadlineField;

    // --- Constructor tạo mới ---
    public CreateOrUpdateTaskDialog(Frame owner, Mode mode) {
        super(owner, true);
        this.mode = mode;
        initUI();
    }

    // --- Constructor chỉnh sửa ---
    public CreateOrUpdateTaskDialog(Frame owner, Task task) {
        super(owner, true);
        this.mode = Mode.EDIT;
        this.task = task;
        initUI();
        loadTaskData(task);
    }

    // --- Load dữ liệu task vào form ---
    private void loadTaskData(Task task) {
        titleField.setText(task.getTitle());
        descriptionArea.setText(task.getDescription());
        assignedUserCombo.setSelectedItem(task.getAssignedUser());
        statusCombo.setSelectedItem(task.getStatus());
        priorityCombo.setSelectedItem(task.getPriority());
        deadlineField.setText(task.getDeadline());
    }

    // --- Khởi tạo giao diện ---
    private void initUI() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10,15,10,15));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));

        // Header
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        JLabel dialogTitle = new JLabel(mode == Mode.CREATE ? "Tạo nhiệm vụ mới" : "Cập nhật nhiệm vụ");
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

        // Tiêu đề
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Tiêu đề"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.HORIZONTAL;
        titleField = new JTextField(25);
        formPanel.add(titleField, gbc);

        // Mô tả
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Mô tả"), gbc);
        gbc.gridx = 1; gbc.gridy = 1; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.HORIZONTAL;
        descriptionArea = new JTextArea(4,25);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        JScrollPane scrollDesc = new JScrollPane(descriptionArea);
        formPanel.add(scrollDesc, gbc);

        // Người phụ trách
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 1; gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Người phụ trách"), gbc);
        gbc.gridx = 1; gbc.gridy = 2; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.HORIZONTAL;
        assignedUserCombo = new JComboBox<>(new String[]{"Nguyen Van A", "Tran Thi B", "Le Van C"});
        formPanel.add(assignedUserCombo, gbc);

        // Trạng thái và độ ưu tiên
        gbc.gridwidth = 1; gbc.fill = GridBagConstraints.NONE;
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Trạng thái"), gbc);
        gbc.gridx = 1; gbc.gridy = 3;
        statusCombo = new JComboBox<>(new String[]{"Mới", "Đang làm", "Hoàn thành"});
        formPanel.add(statusCombo, gbc);

        gbc.gridx = 2; gbc.gridy = 3;
        JPanel priorityPanel = new JPanel(new FlowLayout(FlowLayout.LEFT,5,0));
        priorityPanel.setOpaque(false);
        priorityPanel.add(new JLabel("Độ ưu tiên"));
        priorityCombo = new JComboBox<>(new String[]{"Thấp", "Trung bình", "Cao"});
        priorityPanel.add(priorityCombo);
        formPanel.add(priorityPanel, gbc);

        // Deadline
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("Deadline"), gbc);
        gbc.gridx = 1; gbc.gridy = 4; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.HORIZONTAL;
        deadlineField = new JTextField(); // Có thể dùng JDatePicker
        formPanel.add(deadlineField, gbc);

        // Nút
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);

        JButton cancelButton = new JButton("HỦY");
        cancelButton.addActionListener(e -> dispose());

        JButton saveButton = new JButton(mode == Mode.CREATE ? "Tạo nhiệm vụ" : "Cập nhật nhiệm vụ");
        saveButton.setBackground(new Color(70,130,250));
        saveButton.setForeground(Color.WHITE);
        saveButton.setOpaque(true);
        saveButton.setBorderPainted(false);
        saveButton.addActionListener(e -> {
            String title = titleField.getText().trim();
            String description = descriptionArea.getText().trim();
            String assignedUser = (String) assignedUserCombo.getSelectedItem();
            String status = (String) statusCombo.getSelectedItem();
            String priority = (String) priorityCombo.getSelectedItem();
            String deadline = deadlineField.getText().trim();

            if (mode == Mode.CREATE) {
                // TODO: Gọi DAO insert
                System.out.println("INSERT: " + title + " | " + assignedUser + " | " + status);
            } else if (mode == Mode.EDIT) {
                // TODO: Gọi DAO update
                task.setTitle(title);
                task.setDescription(description);
                task.setAssignedUser(assignedUser);
                task.setStatus(status);
                task.setPriority(priority);
                task.setDeadline(deadline);
                System.out.println("UPDATE ID " + task.getId() + ": " + title + " | " + assignedUser + " | " + status);
            }
            dispose();
        });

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

    // Demo chạy dialog
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Demo Task Dialog");
            frame.setSize(400, 300);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);

            // Tạo mới
            JButton btnCreate = new JButton("Tạo mới");
            btnCreate.addActionListener(e -> {
                CreateOrUpdateTaskDialog dialog = new CreateOrUpdateTaskDialog(frame);
                dialog.setVisible(true);
            });

            // Chỉnh sửa
            JButton btnEdit = new JButton("Sửa task mẫu");
            btnEdit.addActionListener(e -> {
                Task task = new Task(1, "Task 1", "Mô tả", "Nguyen Van A", "Mới", "Cao", "2025-12-31");
                CreateOrUpdateTaskDialog dialog = new CreateOrUpdateTaskDialog(frame, task);
                dialog.setVisible(true);
            });

            JPanel panel = new JPanel();
            panel.add(btnCreate);
            panel.add(btnEdit);
            frame.add(panel);
        });
    }
}
