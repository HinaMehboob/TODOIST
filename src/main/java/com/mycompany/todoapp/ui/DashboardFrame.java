package com.mycompany.todoapp.ui;

import com.mycompany.todoapp.model.Task;
import com.mycompany.todoapp.service.TaskService;
import com.mycompany.todoapp.util.ColorPalette;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class DashboardFrame extends BaseFrame {

    private final TaskService taskService;
    private JPanel sidebarPanel;
    private JPanel mainContentPanel;
    private JTable taskTable;
    private TaskTableModel tableModel;

    private JButton allTasksButton, todayButton, upcomingButton, completedButton;
    private String currentFilterName = "All Tasks";

    public DashboardFrame() {
        super("TODOIST");
        this.taskService = TaskService.getInstance();
        setupLayout();
        this.setVisible(true);
        this.setMinimumSize(new Dimension(900, 600)); 
        filterTasks("All Tasks");
    }

    // Helper to get simple font for UI elements (not retro)
    private Font getSimpleFont(int style, int size) {
        return new Font("Segoe UI", style, size); 
    }
    
    // Helper to get the bold font for the title (only needed for the title's retro look)
    private Font getTitleFont(int style, int size) {
        return new Font(ColorPalette.CUSTOM_FONT_NAME, style, size);
    }

    @Override
    protected void setupLayout() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(ColorPalette.MAIN_BACKGROUND);

        createSidebar();
        add(sidebarPanel, BorderLayout.WEST);

        createMainContent();
        add(mainContentPanel, BorderLayout.CENTER);
        
        pack();
    }

    private void createSidebar() {
        sidebarPanel = new JPanel();
        sidebarPanel.setBackground(ColorPalette.SIDEBAR_DARK);
        sidebarPanel.setPreferredSize(new Dimension(200, getHeight()));
        sidebarPanel.setLayout(new BoxLayout(sidebarPanel, BoxLayout.Y_AXIS));

        // --- 1. Title Container ---
        JPanel titleContainer = new JPanel();
        titleContainer.setBackground(ColorPalette.SIDEBAR_DARK);
        titleContainer.setBorder(new EmptyBorder(15, 0, 0, 0)); 
        
        JLabel title = new JLabel("<html><span style='color:rgb(175, 205, 220);'>TODO</span><span style='color:white;'>IST</span></html>");
        title.setFont(getTitleFont(Font.BOLD, 20));
        titleContainer.add(title);
        sidebarPanel.add(titleContainer);
        
        sidebarPanel.add(Box.createVerticalStrut(20));

        // --- 2. Button Group Wrapper ---
        JPanel buttonWrapper = new JPanel();
        buttonWrapper.setLayout(new BoxLayout(buttonWrapper, BoxLayout.Y_AXIS));
        buttonWrapper.setBackground(ColorPalette.SIDEBAR_DARK);
        
        allTasksButton = addSidebarButton(buttonWrapper, "All Tasks");
        todayButton = addSidebarButton(buttonWrapper, "Today");
        upcomingButton = addSidebarButton(buttonWrapper, "Upcoming");
        completedButton = addSidebarButton(buttonWrapper, "Completed");
        
        sidebarPanel.add(buttonWrapper);

        sidebarPanel.add(Box.createVerticalGlue()); 
        sidebarPanel.add(Box.createVerticalStrut(20));

        setActiveButton(allTasksButton);

        allTasksButton.addActionListener(e -> filterTasks("All Tasks"));
        todayButton.addActionListener(e -> filterTasks("Today"));
        upcomingButton.addActionListener(e -> filterTasks("Upcoming"));
        completedButton.addActionListener(e -> filterTasks("Completed"));
    }

    private JButton addSidebarButton(JPanel parentPanel, String text) {
        JButton button = new JButton(text);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(160, 45));
        button.setFont(getTitleFont(Font.BOLD, 15)); // Use Title font for sidebar
        
        button.setBackground(ColorPalette.SIDEBAR_DARK);
        button.setForeground(ColorPalette.TEXT_LIGHT);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false); 
        button.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        parentPanel.add(button);
        parentPanel.add(Box.createVerticalStrut(15));
        return button;
    }

    private void setActiveButton(JButton activeButton) {
        JButton[] buttons = {allTasksButton, todayButton, upcomingButton, completedButton};
        for (JButton btn : buttons) {
            btn.setForeground(ColorPalette.TEXT_LIGHT);
            btn.setFont(getTitleFont(Font.BOLD, 15));
            btn.setContentAreaFilled(false);
        }
        activeButton.setForeground(ColorPalette.ACCENT_LIGHT);
        activeButton.setFont(getTitleFont(Font.BOLD, 16));
    }

    private void createMainContent() {
        mainContentPanel = new JPanel(new GridBagLayout());
        mainContentPanel.setBackground(ColorPalette.MAIN_BACKGROUND);

        JPanel contentCard = new JPanel(new BorderLayout(0, 20));
        contentCard.setPreferredSize(new Dimension(550, 400)); 
        contentCard.setBackground(ColorPalette.PANEL_LIGHT);
        contentCard.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // --- 1. Table Setup ---
        taskTable = new JTable();
        taskTable.setRowHeight(35); // Slightly increased row height for visibility
        taskTable.setShowGrid(false);
        taskTable.setIntercellSpacing(new Dimension(0, 0));
        
        updateTableModel(taskService.getAllTasks());

        JScrollPane scrollPane = new JScrollPane(taskTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder()); 
        scrollPane.getViewport().setBackground(ColorPalette.PANEL_LIGHT);
        contentCard.add(scrollPane, BorderLayout.CENTER);
        
        taskTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int col = taskTable.getSelectedColumn();
                    if (col != 4) { 
                        int row = taskTable.getSelectedRow();
                        if (row != -1) {
                            Task task = tableModel.getTaskAt(taskTable.convertRowIndexToModel(row));
                            new TaskDetailFrame(DashboardFrame.this, task);
                        }
                    }
                }
            }
        });

        // --- 2. Add Button Setup ---
        JButton addButton = new JButton("Add New Task");
        addButton.setBackground(ColorPalette.BUTTON_DARK);
        addButton.setForeground(ColorPalette.TEXT_LIGHT);
        addButton.setFont(getSimpleFont(Font.BOLD, 14));
        addButton.setFocusPainted(false);
        addButton.setBorderPainted(false);
        addButton.setPreferredSize(new Dimension(200, 45));
        addButton.addActionListener(e -> new TaskDetailFrame(DashboardFrame.this, null));

        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.add(addButton);
        contentCard.add(buttonPanel, BorderLayout.SOUTH);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        mainContentPanel.add(contentCard, gbc);
    }

    private void updateTableModel(List<Task> tasks) {
        tableModel = new TaskTableModel(tasks);
        taskTable.setModel(tableModel);
        
        // Styling the table header (must be customized)
        taskTable.getTableHeader().setDefaultRenderer(new CustomHeaderRenderer());
        taskTable.getTableHeader().setReorderingAllowed(false);
        taskTable.getTableHeader().setResizingAllowed(true);
        // INCREASED HEADER HEIGHT
        taskTable.getTableHeader().setPreferredSize(new Dimension(taskTable.getWidth(), 35)); 
        
        taskTable.setDefaultRenderer(Object.class, new CustomRowRenderer());
        taskTable.getColumnModel().getColumn(4).setCellRenderer(new ButtonRenderer(this));
        taskTable.getColumnModel().getColumn(4).setCellEditor(new ButtonEditor(this));
        taskTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        taskTable.getColumnModel().getColumn(4).setPreferredWidth(130); // Increased width for button text
    }
    
    public void refreshTaskList() {
        filterTasks(currentFilterName);
    }

    public void filterTasks(String name) {
        currentFilterName = name;
        List<Task> filtered;

        switch (name) {
            case "Today":
                filtered = taskService.getTasksDueToday();
                break;
            case "Upcoming":
                filtered = taskService.getUpcomingTasks();
                break;
            case "Completed":
                filtered = taskService.getCompletedTasks();
                break;
            default:
                filtered = taskService.getAllTasks();
                break;
        }

        updateTableModel(filtered);

        if (name.equals("Today")) {
            setActiveButton(todayButton);
        } else if (name.equals("Upcoming")) {
            setActiveButton(upcomingButton);
        } else if (name.equals("Completed")) {
            setActiveButton(completedButton);
        } else {
            setActiveButton(allTasksButton);
        }
    }

   // INSIDE DashboardFrame.java (Look for the CustomHeaderRenderer class)

    private class CustomHeaderRenderer extends DefaultTableCellRenderer {
        public CustomHeaderRenderer() {
            setOpaque(true);
            setBackground(ColorPalette.BUTTON_DARK);
            setForeground(ColorPalette.TEXT_LIGHT);
            
            // --- FIX: Using the Title Font for Header Text ---
            // This retrieves the font based on ColorPalette.CUSTOM_FONT_NAME
            setFont(getTitleFont(Font.BOLD, 12)); 

            setHorizontalAlignment(JLabel.CENTER);
            setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5)); 
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (column == 1) { 
                 setHorizontalAlignment(JLabel.LEFT);
            } else {
                 setHorizontalAlignment(JLabel.CENTER);
            }
            return this;
        }
    }
    private class CustomRowRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                      boolean isSelected, boolean hasFocus, int row, int col) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
            
            c.setBackground(ColorPalette.PANEL_LIGHT);
            c.setForeground(ColorPalette.BUTTON_DARK);
            // APPLIED SIMPLE FONT
            c.setFont(getSimpleFont(Font.PLAIN, 14));
            
            if (isSelected) c.setBackground(ColorPalette.ACCENT_LIGHT);
            
            if (col == 0 || col == 2 || col == 3) {
                setHorizontalAlignment(SwingConstants.CENTER);
            } else {
                setHorizontalAlignment(SwingConstants.LEFT);
            }
            
            if (value instanceof Boolean) {
                JCheckBox check = new JCheckBox("", (Boolean) value);
                check.setHorizontalAlignment(SwingConstants.CENTER);
                check.setBackground(c.getBackground());
                return check;
            }
            
            return c;
        }
    }

    private class ButtonRenderer extends JPanel implements TableCellRenderer {
        private final JButton edit, delete;

        public ButtonRenderer(DashboardFrame parent) {
            setLayout(new FlowLayout(FlowLayout.CENTER, 5, 0));
            setOpaque(true);
            setBackground(ColorPalette.PANEL_LIGHT);
            
            // INCREASED BUTTON SIZE and font to ensure text is visible
            edit = createButton("Edit", ColorPalette.ACCENT_LIGHT, ColorPalette.BUTTON_DARK, 12); 
            delete = createButton("Delete", ColorPalette.DELETE_RED, ColorPalette.TEXT_LIGHT, 12); 
            
            add(edit);
            add(delete);
        }

        private JButton createButton(String text, Color bgColor, Color fgColor, int fontSize) {
            JButton b = new JButton(text);
            b.setFont(getSimpleFont(Font.BOLD, fontSize)); // Simple bold font
            b.setBackground(bgColor);
            b.setForeground(fgColor);
            b.setFocusPainted(false);
            b.setBorderPainted(false);
            // Increased button size
            b.setPreferredSize(new Dimension(70, 25)); 
            return b;
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            setBackground(s ? ColorPalette.ACCENT_LIGHT : ColorPalette.PANEL_LIGHT);
            return this;
        }
    }

    private class ButtonEditor extends AbstractCellEditor implements TableCellEditor, ActionListener {
        private final JPanel panel;
        private final JButton edit, delete;
        private int selectedRow;

        public ButtonEditor(DashboardFrame parent) {
            panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
            panel.setOpaque(true);
            panel.setBackground(ColorPalette.PANEL_LIGHT);
            
            // INCREASED BUTTON SIZE and font to ensure text is visible
            edit = createButton("Edit", ColorPalette.ACCENT_LIGHT, ColorPalette.BUTTON_DARK, 12);
            delete = createButton("Delete", ColorPalette.DELETE_RED, ColorPalette.TEXT_LIGHT, 12);
            
            edit.addActionListener(this);
            delete.addActionListener(this);
            
            panel.add(edit);
            panel.add(delete);
        }
        
        private JButton createButton(String text, Color bgColor, Color fgColor, int fontSize) {
            JButton b = new JButton(text);
            b.setFont(getSimpleFont(Font.BOLD, fontSize)); // Simple bold font
            b.setBackground(bgColor);
            b.setForeground(fgColor);
            b.setFocusPainted(false);
            b.setBorderPainted(false);
            // Increased button size
            b.setPreferredSize(new Dimension(60, 25)); 
            return b;
        }

        @Override
        public Component getTableCellEditorComponent(JTable t, Object v, boolean s, int r, int c) {
            selectedRow = t.convertRowIndexToModel(r);
            panel.setBackground(ColorPalette.PANEL_LIGHT);
            return panel;
        }

        @Override
        public Object getCellEditorValue() {
            return null;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            fireEditingStopped();
            Task task = tableModel.getTaskAt(selectedRow);
            
            if (e.getSource() == edit) {
                new TaskDetailFrame(DashboardFrame.this, task);
            } else if (e.getSource() == delete) {
                int confirm = JOptionPane.showConfirmDialog(DashboardFrame.this,
                        "Delete '" + task.getTitle() + "'?", "Confirm Deletion", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    taskService.deleteTask(task.getId());
                    filterTasks(currentFilterName);
                }
            }
        }
    }
}