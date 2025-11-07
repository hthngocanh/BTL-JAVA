package views;

import javax.swing.*;
import javax.swing.table.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.*;
import java.io.FileWriter;

// Demo class Task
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
class CreateTaskDialog extends JDialog {
    public enum Mode { CREATE, EDIT }

    private Mode mode;
    private Task task;
    private Task createdTask = null;

    private JTextField titleField;
    private JTextArea descriptionArea;
    private JComboBox<String> assignedUserCombo;
    private JComboBox<String> statusCombo;
    private JComboBox<String> priorityCombo;
    private JTextField deadlineField;

    public CreateTaskDialog(Frame owner) {
        super(owner, true);
        this.mode = Mode.CREATE;
        initUI();
    }

    public CreateTaskDialog(Frame owner, Task task) {
        super(owner, true);
        this.mode = Mode.EDIT;
        this.task = task;
        initUI();
        loadTaskData(task);
    }

    private void loadTaskData(Task task) {
        titleField.setText(task.getTitle());
        descriptionArea.setText(task.getDescription());
        assignedUserCombo.setSelectedItem(task.getAssignedUser());
        statusCombo.setSelectedItem(task.getStatus());
        priorityCombo.setSelectedItem(task.getPriority());
        deadlineField.setText(task.getDeadline());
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
        formPanel.add(new JLabel("Mô tả"), gbc);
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
        statusCombo = new JComboBox<>(new String[]{"Mới","Đang làm","Hoàn thành"});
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
        deadlineField = new JTextField();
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

        saveButton.addActionListener(e -> {
            String title = titleField.getText().trim();
            String description = descriptionArea.getText().trim();
            String assignedUser = (String) assignedUserCombo.getSelectedItem();
            String status = (String) statusCombo.getSelectedItem();
            String priority = (String) priorityCombo.getSelectedItem();
            String deadline = deadlineField.getText().trim();

            if(mode==Mode.CREATE){
                createdTask = new Task((int)(Math.random()*10000), title, description, assignedUser, status, priority, deadline);
            } else if(mode==Mode.EDIT){
                task.setTitle(title);
                task.setDescription(description);
                task.setAssignedUser(assignedUser);
                task.setStatus(status);
                task.setPriority(priority);
                task.setDeadline(deadline);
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
}

// Panel Đánh giá tạm
class DanhGiaPanel extends JPanel {
    public DanhGiaPanel() {
        setBackground(Color.LIGHT_GRAY);
        add(new JLabel("Panel Đánh giá"));
    }
}

// TaskManagerLayout chính
public class TaskManagerLayout {

    private static java.util.List<Task> taskList = new ArrayList<>();

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Task Manager");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1200,800);
            frame.setLocationRelativeTo(null);
            frame.setLayout(new BorderLayout());

            CardLayout cardLayout = new CardLayout();
            JPanel mainPanel = new JPanel(cardLayout);

            String[] taskColumns = {"ID","Tiêu đề","Người phụ trách","Trạng thái","Độ ưu tiên","Hành động"};
            DefaultTableModel taskModel = new DefaultTableModel(taskColumns,0);

            JPanel panelQuanLy = createQuanLyPanel(frame, taskModel);
            DanhGiaPanel panelDanhGia = new DanhGiaPanel();
            ReportPanel panelReport = new ReportPanel();

            mainPanel.add(panelQuanLy,"QUANLY");
            mainPanel.add(panelDanhGia,"DANHGIA");
            mainPanel.add(panelReport, "REPORT");


            // NAV PANEL
            JPanel navPanel = new JPanel(new BorderLayout());
            navPanel.setPreferredSize(new Dimension(230,800));
            navPanel.setBackground(new Color(33,45,68));

            JLabel userInfo = new JLabel("Admin",SwingConstants.CENTER);
            userInfo.setForeground(Color.WHITE);
            userInfo.setFont(new Font("Segoe UI", Font.BOLD,16));
            userInfo.setBorder(new EmptyBorder(20,0,20,0));
            navPanel.add(userInfo,BorderLayout.NORTH);

            JPanel menuPanel = new JPanel();
            menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
            menuPanel.setBackground(new Color(33,45,68));
            menuPanel.setBorder(new EmptyBorder(10,15,20,15));

            java.util.function.Function<String,JLabel> createGroupLabel = text -> {
                JLabel label = new JLabel(text);
                label.setFont(new Font("Segoe UI", Font.BOLD,14));
                label.setForeground(new Color(200,200,200));
                label.setAlignmentX(Component.LEFT_ALIGNMENT);
                label.setBorder(new EmptyBorder(15,0,5,0));
                return label;
            };

            java.util.function.Function<String,JButton> createMenuButton = text -> {
                JButton btn = new JButton(text);
                btn.setFont(new Font("Segoe UI", Font.PLAIN,13));
                btn.setFocusPainted(false);
                btn.setBackground(new Color(45,60,90));
                btn.setForeground(new Color(230,230,230));
                btn.setHorizontalAlignment(SwingConstants.LEFT);
                btn.setBorder(BorderFactory.createEmptyBorder(8,15,8,10));
                btn.setAlignmentX(Component.LEFT_ALIGNMENT);
                btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
                btn.setMaximumSize(new Dimension(Integer.MAX_VALUE,40));
                return btn;
            };

            menuPanel.add(createGroupLabel.apply("MENU CHÍNH"));
            JButton taskBtn = createMenuButton.apply("Nhiệm vụ");
            JButton staffBtn = createMenuButton.apply("Nhân viên");
            menuPanel.add(taskBtn);
            menuPanel.add(staffBtn);
            menuPanel.add(Box.createVerticalStrut(10));
            menuPanel.add(createGroupLabel.apply("THỐNG KÊ"));
            JButton reviewBtn = createMenuButton.apply("Đánh giá");
            JButton reportBtn = createMenuButton.apply("Báo cáo");
            menuPanel.add(reviewBtn);
            menuPanel.add(reportBtn);
            navPanel.add(menuPanel,BorderLayout.CENTER);

            // Logout button
            JButton logoutBtn = new JButton("Đăng xuất");
            logoutBtn.setFocusPainted(false);
            logoutBtn.setForeground(Color.WHITE);
            logoutBtn.setBackground(new Color(200,60,60));
            logoutBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
            logoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE,40));
            logoutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            logoutBtn.setBorder(BorderFactory.createEmptyBorder(8,10,8,10));

            JPanel menuBottom = new JPanel();
            menuBottom.setOpaque(false);
            menuBottom.setLayout(new BoxLayout(menuBottom, BoxLayout.Y_AXIS));
            menuBottom.setBorder(new EmptyBorder(10,15,20,15));
            menuBottom.add(Box.createVerticalGlue());
            menuBottom.add(logoutBtn);
            navPanel.add(menuBottom,BorderLayout.SOUTH);

            // Menu action
            taskBtn.addActionListener(e -> cardLayout.show(mainPanel,"QUANLY"));
            reviewBtn.addActionListener(e -> cardLayout.show(mainPanel,"DANHGIA"));
            reportBtn.addActionListener(e -> cardLayout.show(mainPanel, "REPORT"));
            taskBtn.setBackground(new Color(80,110,160));

            frame.add(navPanel,BorderLayout.WEST);
            frame.add(mainPanel,BorderLayout.CENTER);
            frame.setVisible(true);
        });
    }

    private static JPanel createQuanLyPanel(JFrame frame, DefaultTableModel model){
        JPanel panel = new JPanel(new BorderLayout(0,10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(10,10,10,10));

        JLabel mainTitle = new JLabel("Quản lý nhiệm vụ");
        mainTitle.setFont(new Font("Segoe UI", Font.BOLD,24));
        mainTitle.setBorder(new EmptyBorder(0,0,10,0));

        JPanel summaryPanel = new JPanel(new GridBagLayout());
        summaryPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0,10,0,10);
        gbc.gridy=0;

        JPanel[] boxes = {
                createSummaryBox("Quá hạn: 2", new Color(255,220,220)),
                createSummaryBox("Đang thực hiện: 1", new Color(220,230,255)),
                createSummaryBox("Hoàn thành: 2", new Color(220,255,220)),
                createSummaryBox("Cần làm: 1", new Color(230,230,230))
        };
        for(int i=0;i<boxes.length;i++){
            gbc.gridx=i;
            summaryPanel.add(boxes[i],gbc);
        }

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.add(mainTitle,BorderLayout.NORTH);
        headerPanel.add(summaryPanel,BorderLayout.CENTER);

        panel.add(headerPanel,BorderLayout.NORTH);

        JTable table = new JTable(model);
        table.setRowHeight(30);

        TableColumn actionColumn = table.getColumnModel().getColumn(5);
        actionColumn.setCellRenderer(new ButtonRenderer());
        actionColumn.setCellEditor(new ButtonEditor(table));
        actionColumn.setPreferredWidth(160);

        JScrollPane scrollPane = new JScrollPane(table);

        // Toolbar
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        toolbar.setBorder(new EmptyBorder(10,10,10,10));

        JLabel tableTitle = new JLabel("Danh sách nhiệm vụ");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD,16));
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT,0,0));
        leftPanel.setOpaque(false);
        leftPanel.add(tableTitle);

        JButton addBtn = new JButton("+ Tạo nhiệm vụ");
        addBtn.setBackground(new Color(70,130,250));
        addBtn.setForeground(Color.WHITE);
        addBtn.setFocusPainted(false);
        addBtn.setOpaque(true);
        addBtn.setBorder(BorderFactory.createEmptyBorder(5,15,5,15));

        JButton exportBtn = new JButton("Xuất CSV");
        exportBtn.setBackground(new Color(50,200,50));
        exportBtn.setForeground(Color.WHITE);
        exportBtn.setFocusPainted(false);
        exportBtn.setOpaque(true);
        exportBtn.setBorder(BorderFactory.createEmptyBorder(5,15,5,15));
        exportBtn.addActionListener(e->{
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setSelectedFile(new java.io.File("task_report.csv"));
            if(fileChooser.showSaveDialog(frame)==JFileChooser.APPROVE_OPTION){
                exportTableToCSV(table, fileChooser.getSelectedFile().getAbsolutePath());
            }
        });

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT,10,0));
        rightPanel.setOpaque(false);
        rightPanel.add(addBtn);
        rightPanel.add(exportBtn);

        toolbar.add(leftPanel,BorderLayout.WEST);
        toolbar.add(rightPanel,BorderLayout.EAST);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(new EmptyBorder(0,0,10,0));
        wrapper.add(toolbar,BorderLayout.CENTER);

        JPanel content = new JPanel(new BorderLayout());
        content.setOpaque(false);
        content.add(wrapper,BorderLayout.NORTH);
        content.add(scrollPane,BorderLayout.CENTER);
        panel.add(content, BorderLayout.CENTER);


        // ===== Add task action =====
        addBtn.addActionListener(e -> {
            CreateOrUpdateTaskDialog dialog = new CreateOrUpdateTaskDialog(frame, CreateOrUpdateTaskDialog.Mode.CREATE);
            dialog.setVisible(true);
            Task newTask = dialog.getCreatedTask();
            if(newTask != null){
                taskList.add(newTask);
                model.addRow(new Object[]{
                        newTask.getId(),
                        newTask.getTitle(),
                        newTask.getAssignedUser(),
                        newTask.getStatus(),
                        newTask.getPriority(),
                        "" // action column
                });
            }
        });

        return panel;
    }

    private static JPanel createSummaryBox(String text, Color color){
        JPanel box = new JPanel();
        box.setBackground(color);
        box.setBorder(BorderFactory.createEtchedBorder());
        box.setPreferredSize(new Dimension(150,60));
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN,13));
        box.add(label);
        return box;
    }

    private static void exportTableToCSV(JTable table, String path){
        try(FileWriter csv = new FileWriter(path)){
            DefaultTableModel model = (DefaultTableModel) table.getModel();
            for(int i=0;i<model.getColumnCount();i++){
                csv.write(model.getColumnName(i));
                if(i<model.getColumnCount()-1) csv.write(",");
            }
            csv.write("\n");
            for(int r=0;r<model.getRowCount();r++){
                for(int c=0;c<model.getColumnCount();c++){
                    Object val = model.getValueAt(r,c);
                    csv.write(val!=null?val.toString():"");
                    if(c<model.getColumnCount()-1) csv.write(",");
                }
                csv.write("\n");
            }
            JOptionPane.showMessageDialog(table,"Xuất CSV thành công: "+path);
        } catch(Exception ex){
            ex.printStackTrace();
            JOptionPane.showMessageDialog(table,"Lỗi khi xuất CSV!");
        }
    }

    // Button Renderer/Editor
    static class ActionPanel extends JPanel{
        private final JButton editButton = new JButton("Sửa");
        private final JButton deleteButton = new JButton("Xóa");

        public ActionPanel(){
            setLayout(new FlowLayout(FlowLayout.CENTER,5,0));
            setBackground(Color.WHITE);
            Insets margin = new Insets(2,5,2,5);
            editButton.setMargin(margin);
            deleteButton.setMargin(margin);
            add(editButton);
            add(deleteButton);
        }

        public JButton getEditButton(){ return editButton; }
        public JButton getDeleteButton(){ return deleteButton; }
    }

    static class ButtonRenderer implements TableCellRenderer{
        private final ActionPanel panel = new ActionPanel();
        @Override
        public Component getTableCellRendererComponent(JTable table,Object value,
                                                       boolean isSelected,boolean hasFocus,
                                                       int row,int column){
            panel.setBackground(isSelected?table.getSelectionBackground():Color.WHITE);
            return panel;
        }
    }

    static class ButtonEditor extends AbstractCellEditor implements TableCellEditor{
        private final ActionPanel panel;
        private final JTable table;
        private int row;

        public ButtonEditor(JTable table){
            this.table = table;
            this.panel = new ActionPanel();

            panel.getEditButton().addActionListener(e -> {
                int taskId = (int)table.getValueAt(row,0);
                String title = (String)table.getValueAt(row,1);
                String assignedUser = (String)table.getValueAt(row,2);
                String status = (String)table.getValueAt(row,3);
                String priority = (String)table.getValueAt(row,4);
                Task editTask = new Task(taskId,title,"",assignedUser,status,priority,"");
                CreateTaskDialog dialog = new CreateTaskDialog(null, editTask);
                dialog.setVisible(true);
                table.setValueAt(editTask.getTitle(), row, 1);
                table.setValueAt(editTask.getAssignedUser(), row, 2);
                table.setValueAt(editTask.getStatus(), row, 3);
                table.setValueAt(editTask.getPriority(), row, 4);
                fireEditingStopped();
            });

            panel.getDeleteButton().addActionListener(e -> {
                int confirm = JOptionPane.showConfirmDialog(table,"Xóa task này?","Xác nhận",JOptionPane.YES_NO_OPTION);
                if(confirm == JOptionPane.YES_OPTION){
                    int modelRow = table.convertRowIndexToModel(row);
                    ((DefaultTableModel)table.getModel()).removeRow(modelRow);
                }
                fireEditingStopped();
            });
        }

        @Override
        public Component getTableCellEditorComponent(JTable table,Object value,boolean isSelected,int row,int column){
            this.row = row;
            panel.setBackground(isSelected?table.getSelectionBackground():Color.WHITE);
            return panel;
        }

        @Override
        public Object getCellEditorValue(){ return null; }
    }
}
