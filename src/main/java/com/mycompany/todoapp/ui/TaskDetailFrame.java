package com.mycompany.todoapp.ui;

import com.mycompany.todoapp.model.Task;
import com.mycompany.todoapp.model.TaskPriority;
import com.mycompany.todoapp.service.TaskService;
import com.mycompany.todoapp.util.ColorPalette;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Modal dialog for adding or editing task details.
 * Updated to use simple, professional fonts.
 */
public class TaskDetailFrame extends JDialog {

    private final BaseFrame parentFrame; 
    private Task currentTask;
    private JTextField titleField;
    private JTextField dueDateField;
    private JComboBox<TaskPriority> priorityComboBox;
    private JCheckBox completedCheckBox;
    private JButton deleteButton;

    // Use BaseFrame as the parent type (which is a JFrame)
    public TaskDetailFrame(BaseFrame parentFrame, Task task) {
        super(parentFrame, "Task Details", true); 
        this.parentFrame = parentFrame;
        this.currentTask = task;
        
        // Setup appearance
        setSize(400, 250);
        setLocationRelativeTo(parentFrame);
        setLayout(new BorderLayout());
        getContentPane().setBackground(ColorPalette.PANEL_LIGHT); 
        
        initComponents();
        populateFields();
        
        setVisible(true);
    }

    // Modified Font Helper: Use a simple, default sans-serif font (like Segoe UI or Arial)
    private Font getSimpleFont(int style, int size) {
        // Using "Segoe UI" or "Arial" for clean, simple look
        return new Font("Segoe UI", style, size); 
    }

    private void initComponents() {
        // --- Input Panel (GridBagLayout for structure) ---
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        inputPanel.setBackground(ColorPalette.PANEL_LIGHT);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title Row
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST;
        JLabel titleLabel = new JLabel("Title:");
        titleLabel.setFont(getSimpleFont(Font.PLAIN, 12)); // Label is Bold
        inputPanel.add(titleLabel, gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        titleField = new JTextField(20);
        titleField.setFont(getSimpleFont(Font.PLAIN, 12)); // Input is Plain
        inputPanel.add(titleField, gbc);

        // Due Date Row
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        JLabel dueDateLabel = new JLabel("Due Date (YYYY-MM-DD):");
        dueDateLabel.setFont(getSimpleFont(Font.PLAIN,12)); // Label is Bold
        inputPanel.add(dueDateLabel, gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        dueDateField = new JTextField(LocalDate.now().toString(), 20);
        dueDateField.setFont(getSimpleFont(Font.PLAIN, 12)); // Input is Plain
        inputPanel.add(dueDateField, gbc);

        // Priority Row
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        JLabel priorityLabel = new JLabel("Priority:");
        priorityLabel.setFont(getSimpleFont(Font.PLAIN, 12)); // Label is Bold
        inputPanel.add(priorityLabel, gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        priorityComboBox = new JComboBox<>(TaskPriority.values());
        priorityComboBox.setFont(getSimpleFont(Font.PLAIN, 12)); // Input is Plain
        inputPanel.add(priorityComboBox, gbc);

        // Status Row (only shown for existing tasks)
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        JLabel statusLabel = new JLabel("Status:");
        statusLabel.setFont(getSimpleFont(Font.BOLD, 12)); // Label is Bold
        inputPanel.add(statusLabel, gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        completedCheckBox = new JCheckBox("Completed");
        completedCheckBox.setFont(getSimpleFont(Font.PLAIN, 12)); // Checkbox is Plain
        completedCheckBox.setBackground(ColorPalette.PANEL_LIGHT);
        inputPanel.add(completedCheckBox, gbc);
        
        // Hide status if adding a new task
        if (currentTask == null) {
            statusLabel.setVisible(false);
            completedCheckBox.setVisible(false);
        }

        add(inputPanel, BorderLayout.CENTER);
        
        // --- Footer Panel (Buttons) ---
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBackground(ColorPalette.MAIN_BACKGROUND); 
        footerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JPanel actionButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionButtons.setBackground(ColorPalette.MAIN_BACKGROUND);
        
        // Save Button Styling
        JButton saveButton = new JButton("Save");
        saveButton.setBackground(ColorPalette.BUTTON_DARK);
        saveButton.setForeground(ColorPalette.TEXT_LIGHT);
        saveButton.setFont(getSimpleFont(Font.BOLD, 10)); // Button is Bold
        saveButton.setFocusPainted(false);
        saveButton.setBorderPainted(false); 
        saveButton.addActionListener(e -> saveTask());
        
        // Cancel Button Styling
        JButton cancelButton = new JButton("Cancel");
        cancelButton.setBackground(ColorPalette.ACCENT_LIGHT);
        cancelButton.setForeground(ColorPalette.BUTTON_DARK);
        cancelButton.setFont(getSimpleFont(Font.BOLD, 10)); // Button is Bold
        cancelButton.setFocusPainted(false);
        cancelButton.setBorderPainted(false);
        cancelButton.addActionListener(e -> dispose());

        actionButtons.add(saveButton);
        actionButtons.add(cancelButton);
        
        footerPanel.add(actionButtons, BorderLayout.EAST);
        
        // Delete button for existing tasks
        deleteButton = new JButton("Delete");
        deleteButton.setBackground(ColorPalette.DELETE_RED);
        deleteButton.setForeground(ColorPalette.TEXT_LIGHT);
        deleteButton.setFont(getSimpleFont(Font.BOLD, 10)); // Button is Bold
        deleteButton.setFocusPainted(false);
        deleteButton.setBorderPainted(false);
        deleteButton.addActionListener(e -> deleteTask());
        
        if (currentTask != null) {
             footerPanel.add(deleteButton, BorderLayout.WEST);
        }

        add(footerPanel, BorderLayout.SOUTH);
    }

    private void populateFields() {
        if (currentTask != null) {
            titleField.setText(currentTask.getTitle());
            dueDateField.setText(currentTask.getDueDate().toString());
            priorityComboBox.setSelectedItem(currentTask.getPriority());
            completedCheckBox.setSelected(currentTask.isCompleted());
            setTitle("Edit Task: " + currentTask.getTitle());
        }
    }

    private void saveTask() {
        String title = titleField.getText();
        TaskPriority priority = (TaskPriority) priorityComboBox.getSelectedItem();
        LocalDate dueDate;
        
        try {
            dueDate = LocalDate.parse(dueDateField.getText());
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Invalid Date format. Use YYYY-MM-DD.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (title.trim().isEmpty()) {
             JOptionPane.showMessageDialog(this, "Title cannot be empty.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (currentTask == null) {
            Task newTask = new Task(title, "", dueDate, priority);
            TaskService.getInstance().addTask(newTask);
        } else {
            currentTask.setTitle(title);
            currentTask.setDueDate(dueDate);
            currentTask.setPriority(priority);
            currentTask.setCompleted(completedCheckBox.isSelected());
            TaskService.getInstance().updateTask(currentTask);
        }

        ((DashboardFrame) parentFrame).refreshTaskList(); 
        dispose();
    }

    private void deleteTask() {
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete this task?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            
        if (confirm == JOptionPane.YES_OPTION && currentTask != null) {
            TaskService.getInstance().deleteTask(currentTask.getId());
            ((DashboardFrame) parentFrame).refreshTaskList();
            dispose();
        }
    }
}