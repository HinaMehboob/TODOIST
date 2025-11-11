package com.mycompany.todoapp.ui;

import com.mycompany.todoapp.model.Task;
import javax.swing.table.AbstractTableModel;
import java.util.List;

/**
 * Custom table model to display Task objects in a JTable.
 */
public class TaskTableModel extends AbstractTableModel {

    private final List<Task> tasks;
    // Added "Actions" column
    private final String[] columnNames = {"Status", "Title", "Due Date", "Priority", "Actions"};

    public TaskTableModel(List<Task> tasks) {
        this.tasks = tasks;
    }

    @Override
    public int getRowCount() {
        return tasks.size();
    }

    @Override
    public int getColumnCount() {
        return columnNames.length;
    }

    @Override
    public String getColumnName(int column) {
        return columnNames[column];
    }

    @Override
    public boolean isCellEditable(int row, int col) {
        // Status (col 0) and Actions (col 4) are editable
        return col == 0 || col == 4; 
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        if (columnIndex == 0) {
            return Boolean.class; // Status is a checkbox
        }
        // Actions column returns Object.class, as it holds components (buttons)
        if (columnIndex == 4) {
            return Object.class;
        }
        return String.class;
    }

    @Override
    public Object getValueAt(int row, int col) {
        Task task = tasks.get(row);
        switch (col) {
            case 0: return task.isCompleted();
            case 1: return task.getTitle();
            case 2: return task.getDueDate().toString();
            case 3: return task.getPriority().name();
            case 4: return "Actions"; // Placeholder text for the button cell
            default: return null;
        }
    }

    @Override
    public void setValueAt(Object aValue, int row, int col) {
        if (col == 0 && aValue instanceof Boolean) {
            Task task = tasks.get(row);
            task.setCompleted((Boolean) aValue);
            fireTableCellUpdated(row, col);
            // The TaskDetailFrame handles TaskService persistence
        }
        // Note: col 4 (Actions) changes the component, not the data model here.
    }
    
    public Task getTaskAt(int rowIndex) {
        return tasks.get(rowIndex);
    }
}