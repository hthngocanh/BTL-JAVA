package views;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;
import java.awt.*;

public class ButtonEditor extends AbstractCellEditor implements TableCellEditor {

    private final JPanel panel;
    private final JButton btnEdit;
    private final JButton btnDelete;
    private final JTable table;
    private final DefaultTableModel model;
    private final TaskController controller;
    private int row;

    public ButtonEditor(JTable table, DefaultTableModel model, JLabel lblOverdue, JLabel lblInProgress, JLabel lblCompleted, JLabel lblTodo) {
        this.table = table;
        this.model = model;
        this.controller = new TaskController(model, lblOverdue, lblInProgress, lblCompleted, lblTodo);

        panel = new JPanel(new FlowLayout());
        btnEdit = new JButton("Sửa");
        btnDelete = new JButton("Xóa");
        panel.add(btnEdit);
        panel.add(btnDelete);

        btnEdit.addActionListener(e -> {
            Object taskId = table.getValueAt(row, 0);
            JOptionPane.showMessageDialog(table, "Sửa task ID: " + taskId);
            // controller.editTask(row, newData);
            fireEditingStopped();
        });

        btnDelete.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(table, "Xóa task?", "Xác nhận", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                controller.deleteTask(row);
            }
            fireEditingStopped();
        });
    }

    @Override
    public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
        this.row = row;
        return panel;
    }

    @Override
    public Object getCellEditorValue() {
        return null;
    }
}
