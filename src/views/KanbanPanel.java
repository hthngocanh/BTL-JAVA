package views;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.dnd.*;
import java.awt.datatransfer.*;
import java.util.List;
import dao.NhiemVuDAO;
import model.NhiemVu;

/**
 * Kanban Panel - Simplified drag-and-drop board view
 * Allows dragging tasks between status columns
 */
public class KanbanPanel extends JPanel {
    
    private NhiemVuDAO nhiemVuDAO;
    private JPanel todoColumn;
    private JPanel inProgressColumn;
    private JPanel doneColumn;
    private JPanel overdueColumn;
    
    public KanbanPanel() {
        nhiemVuDAO = new NhiemVuDAO();
        
        setLayout(new BorderLayout(0, 10));
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(10, 10, 10, 10));
        
        // Header
        JLabel titleLabel = new JLabel("Kanban Board - Kéo thả để thay đổi trạng thái");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setBorder(new EmptyBorder(0, 0, 10, 0));
        
        JButton refreshBtn = new JButton("🔄 Làm mới");
        refreshBtn.addActionListener(e -> loadTasks());
        
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(refreshBtn, BorderLayout.EAST);
        
        add(headerPanel, BorderLayout.NORTH);
        
        // Kanban columns
        JPanel kanbanBoard = new JPanel(new GridLayout(1, 4, 10, 0));
        kanbanBoard.setOpaque(false);
        
        todoColumn = createColumn("Cần làm", new Color(230, 230, 230));
        inProgressColumn = createColumn("Đang thực hiện", new Color(220, 230, 255));
        doneColumn = createColumn("Hoàn thành", new Color(220, 255, 220));
        overdueColumn = createColumn("Quá hạn", new Color(255, 220, 220));
        
        kanbanBoard.add(todoColumn);
        kanbanBoard.add(inProgressColumn);
        kanbanBoard.add(doneColumn);
        kanbanBoard.add(overdueColumn);
        
        add(kanbanBoard, BorderLayout.CENTER);
        
        // Load tasks
        loadTasks();
    }
    
    private JPanel createColumn(String title, Color bgColor) {
        JPanel column = new JPanel();
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        column.setBackground(bgColor);
        column.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(bgColor.darker(), 2),
            title,
            TitledBorder.CENTER,
            TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 14)
        ));
        
        // Enable drop
        new DropTarget(column, new ColumnDropTarget(title));
        
        return column;
    }
    
    private void loadTasks() {
        // Clear all columns
        todoColumn.removeAll();
        inProgressColumn.removeAll();
        doneColumn.removeAll();
        overdueColumn.removeAll();
        
        try {
            List<NhiemVu> allTasks = nhiemVuDAO.getAll();
            
            for (NhiemVu task : allTasks) {
                JPanel taskCard = createTaskCard(task);
                
                String status = task.getTrangThai();
                if ("Cần làm".equals(status)) {
                    todoColumn.add(taskCard);
                    todoColumn.add(Box.createVerticalStrut(5));
                } else if ("Đang làm".equals(status) || "Đang thực hiện".equals(status)) {
                    inProgressColumn.add(taskCard);
                    inProgressColumn.add(Box.createVerticalStrut(5));
                } else if ("Hoàn thành".equals(status)) {
                    doneColumn.add(taskCard);
                    doneColumn.add(Box.createVerticalStrut(5));
                } else if ("Quá hạn".equals(status)) {
                    overdueColumn.add(taskCard);
                    overdueColumn.add(Box.createVerticalStrut(5));
                }
            }
            
            // Add glue to push cards to top
            todoColumn.add(Box.createVerticalGlue());
            inProgressColumn.add(Box.createVerticalGlue());
            doneColumn.add(Box.createVerticalGlue());
            overdueColumn.add(Box.createVerticalGlue());
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Refresh UI
        todoColumn.revalidate();
        todoColumn.repaint();
        inProgressColumn.revalidate();
        inProgressColumn.repaint();
        doneColumn.revalidate();
        doneColumn.repaint();
        overdueColumn.revalidate();
        overdueColumn.repaint();
    }
    
    private JPanel createTaskCard(NhiemVu task) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout(5, 5));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.GRAY, 1),
            new EmptyBorder(8, 8, 8, 8)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        
        // Task title
        JLabel titleLabel = new JLabel("<html><b>" + task.getTen() + "</b></html>");
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        // Task info
        String info = "<html><small>";
        if (task.getDoUuTien() != null) {
            info += "Ưu tiên: " + task.getDoUuTien() + "<br>";
        }
        if (task.getHanChot() != null) {
            info += "Deadline: " + task.getHanChot();
        }
        info += "</small></html>";
        JLabel infoLabel = new JLabel(info);
        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(infoLabel, BorderLayout.CENTER);
        
        // Make card draggable
        card.setTransferHandler(new TaskCardTransferHandler(task));
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                JComponent comp = (JComponent) e.getSource();
                TransferHandler handler = comp.getTransferHandler();
                handler.exportAsDrag(comp, e, TransferHandler.MOVE);
            }
        });
        
        return card;
    }
    
    // Transfer Handler for drag and drop
    private class TaskCardTransferHandler extends TransferHandler {
        private NhiemVu task;
        
        public TaskCardTransferHandler(NhiemVu task) {
            this.task = task;
        }
        
        @Override
        protected Transferable createTransferable(JComponent c) {
            return new StringSelection(task.getId());
        }
        
        @Override
        public int getSourceActions(JComponent c) {
            return MOVE;
        }
    }
    
    // Drop target for columns
    private class ColumnDropTarget extends DropTargetAdapter {
        private String targetStatus;
        
        public ColumnDropTarget(String targetStatus) {
            this.targetStatus = targetStatus;
        }
        
        @Override
        public void drop(DropTargetDropEvent dtde) {
            try {
                dtde.acceptDrop(DnDConstants.ACTION_MOVE);
                Transferable transferable = dtde.getTransferable();
                String taskId = (String) transferable.getTransferData(DataFlavor.stringFlavor);
                
                // Update task status in database
                NhiemVu task = nhiemVuDAO.findById(taskId);
                if (task != null) {
                    // Map column title to database status
                    String newStatus = targetStatus;
                    if ("Đang thực hiện".equals(targetStatus)) {
                        newStatus = "Đang làm";
                    }
                    
                    task.setTrangThai(newStatus);
                    boolean success = nhiemVuDAO.update(task);
                    
                    if (success) {
                        // Reload tasks
                        loadTasks();
                        JOptionPane.showMessageDialog(KanbanPanel.this,
                            "Đã cập nhật trạng thái: " + newStatus,
                            "Thành công",
                            JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(KanbanPanel.this,
                            "Lỗi khi cập nhật trạng thái!",
                            "Lỗi",
                            JOptionPane.ERROR_MESSAGE);
                    }
                }
                
                dtde.dropComplete(true);
            } catch (Exception e) {
                e.printStackTrace();
                dtde.dropComplete(false);
            }
        }
    }
}
