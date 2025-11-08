package views;

import javax.swing.*;
import javax.swing.table.*;

import dao.NhanVienDAO;
import dao.NhiemVuDAO;
import model.NhanVien;
import model.NhiemVu;

import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.io.FileWriter;

// Demo class Task
class LocalTask {
    private int id;
    private String title;
    private String description;
    private String assignedUser;
    private String status;
    private String priority;
    private String deadline;

    public LocalTask(int id, String title, String description, String assignedUser,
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
            StaffPanel panelStaff = new StaffPanel(frame);
            KanbanPanel panelKanban = new KanbanPanel();  // Thêm Kanban panel

            mainPanel.add(panelQuanLy,"QUANLY");
            mainPanel.add(panelDanhGia,"DANHGIA");
            mainPanel.add(panelReport, "REPORT");
            mainPanel.add(panelStaff, "STAFF");
            mainPanel.add(panelKanban, "KANBAN");  // Thêm Kanban vào main panel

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
            JButton kanbanBtn = createMenuButton.apply("📋 Kanban");  // Thêm nút Kanban
            JButton staffBtn = createMenuButton.apply("Nhân viên");
            menuPanel.add(taskBtn);
            menuPanel.add(kanbanBtn);  // Thêm nút Kanban vào menu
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
            kanbanBtn.addActionListener(e -> cardLayout.show(mainPanel,"KANBAN"));  // Action cho Kanban
            reviewBtn.addActionListener(e -> cardLayout.show(mainPanel,"DANHGIA"));
            reportBtn.addActionListener(e -> cardLayout.show(mainPanel, "REPORT"));
            staffBtn.addActionListener(e -> cardLayout.show(mainPanel, "STAFF"));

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

        // Summary panel sẽ được cập nhật sau khi load data
        JPanel summaryPanel = new JPanel(new GridBagLayout());
        summaryPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0,10,0,10);
        gbc.gridy=0;

        // Tạo summary boxes với giá trị tạm thời
        JPanel[] boxes = {
                createSummaryBox("Quá hạn: 0", new Color(255,220,220)),
                createSummaryBox("Đang thực hiện: 0", new Color(220,230,255)),
                createSummaryBox("Hoàn thành: 0", new Color(220,255,220)),
                createSummaryBox("Cần làm: 0", new Color(230,230,230))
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

        // Thêm action column chỉ khi có ít nhất 6 cột
        if (table.getColumnModel().getColumnCount() >= 6) {
            TableColumn actionColumn = table.getColumnModel().getColumn(5);
            actionColumn.setCellRenderer(new ButtonRenderer());
            actionColumn.setCellEditor(new ButtonEditor(table, boxes));
            actionColumn.setPreferredWidth(160);
        }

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

        JButton refreshBtn = new JButton("Làm mới");
        refreshBtn.setBackground(new Color(130, 130, 230));
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.setFocusPainted(false);
        refreshBtn.setOpaque(true);
        refreshBtn.setBorder(BorderFactory.createEmptyBorder(5,15,5,15));
        refreshBtn.addActionListener(e -> {
            loadData(model, boxes);
        });

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT,10,0));
        rightPanel.setOpaque(false);
        rightPanel.add(refreshBtn);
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

        // ===== NÚt thêm nhiệm vụ (CREATE) =====
        addBtn.addActionListener(e -> {
            // Mở dialog tạo nhiệm vụ mới
            CreateTaskDialog dialog = new CreateTaskDialog(frame, model);
            dialog.setVisible(true);

            // Sau khi đóng dialog, reload lại data từ database
            loadData(model, boxes);
        });

        // Load data khi khởi tạo
        loadData(model, boxes);

        return panel;
    }

    // Load dữ liệu từ database và hiển thị lên table (READ)
    // Sử dụng LEFT JOIN để hiển thị thông tin đầy đủ người phụ trách
    private static void loadData(DefaultTableModel tableModel, JPanel[] summaryBoxes) {
        tableModel.setRowCount(0); // Xóa dữ liệu cũ trên table

        // Biến đếm số lượng nhiệm vụ theo trạng thái
        int quaHan = 0, dangThucHien = 0, hoanThanh = 0, canLam = 0;

        try {
            // Tạo DAO và lấy toàn bộ nhiệm vụ từ database với thông tin người phụ trách (LEFT JOIN)
            NhiemVuDAO nhiemVuDAO = new NhiemVuDAO();
            List<NhiemVuDAO.TaskWithAssigneeInfo> list = nhiemVuDAO.getAllWithAssigneeDetails();

            // Duyệt qua từng nhiệm vụ
            for (NhiemVuDAO.TaskWithAssigneeInfo taskInfo : list) {
                NhiemVu nv = taskInfo.getTask();

                // Tạo chuỗi hiển thị người phụ trách với thông tin chi tiết (email, SDT)
                String assigneeDisplay = nv.getNguoiPhuTrach();
                if (taskInfo.getAssigneeEmail() != null || taskInfo.getAssigneePhone() != null) {
                    StringBuilder details = new StringBuilder();
                    if (taskInfo.getAssigneeEmail() != null && !taskInfo.getAssigneeEmail().isEmpty()) {
                        details.append(taskInfo.getAssigneeEmail());
                    }
                    if (taskInfo.getAssigneePhone() != null && !taskInfo.getAssigneePhone().isEmpty()) {
                        if (details.length() > 0) details.append(", ");
                        details.append(taskInfo.getAssigneePhone());
                    }
                    if (details.length() > 0) {
                        assigneeDisplay = assigneeDisplay + " (" + details.toString() + ")";
                    }
                }

                // Thêm vào table với thông tin đầy đủ
                tableModel.addRow(new Object[]{
                    nv.getId(),           // ID
                    nv.getTen(),          // Tiêu đề
                    assigneeDisplay,      // Người phụ trách (tên + email + SDT)
                    nv.getTrangThai(),    // Trạng thái
                    nv.getDoUuTien(),     // Độ ưu tiên
                    ""                    // Cột hành động (chứa nút Sửa/Xóa)
                });

                // Đếm số lượng theo trạng thái
                String trangThai = nv.getTrangThai();
                if (trangThai != null) {
                    switch (trangThai) {
                        case "Quá hạn": quaHan++; break;
                        case "Đang làm": dangThucHien++; break;
                        case "Hoàn thành": hoanThanh++; break;
                        case "Cần làm": canLam++; break;
                        default: canLam++; break;
                    }
                }
            }

            // Cập nhật các summary boxes (thống kê)
            updateSummaryBoxes(summaryBoxes, quaHan, dangThucHien, hoanThanh, canLam);

            System.out.println("✅ Đã load " + list.size() + " nhiệm vụ từ database với thông tin người phụ trách đầy đủ (LEFT JOIN)");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Lỗi load dữ liệu: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void updateSummaryBoxes(JPanel[] boxes, int quaHan, int dangThucHien, int hoanThanh, int canLam) {
        // Cập nhật text cho các summary box
        if (boxes.length >= 4) {
            updateBoxText(boxes[0], "Quá hạn: " + quaHan);
            updateBoxText(boxes[1], "Đang thực hiện: " + dangThucHien);
            updateBoxText(boxes[2], "Hoàn thành: " + hoanThanh);
            updateBoxText(boxes[3], "Cần làm: " + canLam);
        }
    }

    private static void updateBoxText(JPanel box, String newText) {
        // Tìm JLabel trong box và cập nhật text
        for (Component comp : box.getComponents()) {
            if (comp instanceof JLabel) {
                ((JLabel) comp).setText(newText);
                break;
            }
        }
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
        private final JPanel[] summaryBoxes;
        private int row;

        public ButtonEditor(JTable table, JPanel[] summaryBoxes){
            this.table = table;
            this.summaryBoxes = summaryBoxes;
            this.panel = new ActionPanel();

            // Nút Sửa (UPDATE)
            panel.getEditButton().addActionListener(e -> {
                try {
                    // Lấy dữ liệu từ hàng đang chọn
                    String taskId = table.getValueAt(row, 0).toString();

                    // Tìm nhiệm vụ trong database để lấy đầy đủ thông tin
                    NhiemVuDAO dao = new NhiemVuDAO();
                    NhiemVu nv = dao.findById(taskId);

                    if (nv != null) {
                        // Lấy tên người phụ trách từ database nếu có ID
                        String nguoiPhuTrachTen = "";
                        if (nv.getNguoiPhuTrachId() != null) {
                            NhanVienDAO nhanVienDAO = new NhanVienDAO();
                            nguoiPhuTrachTen = nhanVienDAO.getNameById(String.valueOf(nv.getNguoiPhuTrachId()));
                            if (nguoiPhuTrachTen == null) {
                                nguoiPhuTrachTen = "";
                            }
                        }
                        
                        // Tạo Task object để truyền vào dialog
                        Task editTask = new Task(
                            nv.getId(),
                            nv.getTen(),
                            nv.getMoTa() != null ? nv.getMoTa() : "",
                            nv.getTrangThai(),
                            nguoiPhuTrachTen,  // Tên người phụ trách đã lấy từ database
                            nv.getDoUuTien(),
                            nv.getNgayTao() != null ? java.sql.Date.valueOf(nv.getNgayTao()) : null,
                            nv.getHanChot() != null ? java.sql.Date.valueOf(nv.getHanChot()) : null,
                            nv.getMucDoHoanThanh() != null ? nv.getMucDoHoanThanh() : "",
                            nv.getNhanXet() != null ? nv.getNhanXet() : ""
                        );

                        // Mở dialog chỉnh sửa
                        JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(table);
                        CreateTaskDialog dialog = new CreateTaskDialog(parentFrame, editTask, (DefaultTableModel) table.getModel(), row);
                        dialog.setVisible(true);

                        // Sau khi đóng dialog, reload lại data từ database
                        loadData((DefaultTableModel) table.getModel(), summaryBoxes);
                    } else {
                        JOptionPane.showMessageDialog(table, "Không tìm thấy nhiệm vụ!");
                    }

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(table, "Lỗi: " + ex.getMessage());
                    ex.printStackTrace();
                }
                fireEditingStopped();
            });

            // Nút Xóa (DELETE)
            panel.getDeleteButton().addActionListener(e -> {
                // Lấy thông tin nhiệm vụ cần xóa
                String taskId = table.getValueAt(row, 0).toString();
                String taskTitle = (String) table.getValueAt(row, 1);

                // Hiển thị hộp thoại xác nhận xóa
                int confirm = JOptionPane.showConfirmDialog(table,
                    "Bạn có chắc muốn xóa nhiệm vụ '" + taskTitle + "'?",
                    "Xác nhận xóa",
                    JOptionPane.YES_NO_OPTION);

                if (confirm == JOptionPane.YES_OPTION) {
                    try {
                        // Xóa từ database
                        NhiemVuDAO dao = new NhiemVuDAO();
                        boolean success = dao.delete(taskId);

                        if (success) {
                            JOptionPane.showMessageDialog(table, "Đã xóa nhiệm vụ thành công!");
                            // Reload lại data từ database và cập nhật summary
                            loadData((DefaultTableModel) table.getModel(), summaryBoxes);
                        } else {
                            JOptionPane.showMessageDialog(table, "Lỗi khi xóa nhiệm vụ từ database!");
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
        public Component getTableCellEditorComponent(JTable table,Object value,boolean isSelected,int row,int column){
            this.row = row;
            panel.setBackground(isSelected?table.getSelectionBackground():Color.WHITE);
            return panel;
        }

        @Override
        public Object getCellEditorValue(){ return null; }
    }
}