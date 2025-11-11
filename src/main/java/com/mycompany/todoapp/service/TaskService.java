package com.mycompany.todoapp.service;

import com.mycompany.todoapp.model.Task;
import com.mycompany.todoapp.model.TaskPriority;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Handles all business logic related to tasks (CRUD operations, filtering).
 * UPDATED to sort tasks by priority (Highest to Lowest).
 */
public class TaskService {
    
    private final List<Task> tasks; // In-memory data store
    private static TaskService instance;

    private TaskService() {
        this.tasks = new ArrayList<>();
        TaskInitializer.initialize(tasks); 
    }

    public static TaskService getInstance() {
        if (instance == null) {
            instance = new TaskService();
        }
        return instance;
    }

    // --- Task Sorting Logic ---
    
    /**
     * Defines the sorting order: Highest Priority (0) to Lowest Priority (2).
     * Uses Enum's ordinal value (HIGH=0, MEDIUM=1, LOW=2) in natural order.
     */
    private static final Comparator<Task> PRIORITY_COMPARATOR = Comparator
            .comparing(task -> task.getPriority().ordinal());


    // --- CRUD Operations (Unchanged) ---

    public void addTask(Task task) {
        tasks.add(task);
    }

    public void deleteTask(String taskId) {
        tasks.removeIf(task -> task.getId().equals(taskId));
    }

    public void updateTask(Task updatedTask) {
        for (int i = 0; i < tasks.size(); i++) {
            if (tasks.get(i).getId().equals(updatedTask.getId())) {
                tasks.set(i, updatedTask);
                return;
            }
        }
    }

    // --- Retrieval Operations (Updated for Sorting) ---

    /**
     * Retrieves all tasks, sorted by priority (Highest to Lowest).
     */
    public List<Task> getAllTasks() {
        return tasks.stream()
                .sorted(PRIORITY_COMPARATOR)
                .collect(Collectors.toCollection(ArrayList::new));
    }
    
    /**
     * Filters tasks due today and sorts them.
     */
    public List<Task> getTasksDueToday() {
        LocalDate today = LocalDate.now();
        return tasks.stream()
                .filter(task -> !task.isCompleted() && task.getDueDate().equals(today))
                .sorted(PRIORITY_COMPARATOR) // Apply sorting to the filtered list
                .collect(Collectors.toList());
    }

    /**
     * Filters upcoming tasks and sorts them.
     */
    public List<Task> getUpcomingTasks() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        return tasks.stream()
                .filter(task -> !task.isCompleted() && task.getDueDate().isAfter(tomorrow.minusDays(1)))
                .sorted(PRIORITY_COMPARATOR) // Apply sorting to the filtered list
                .collect(Collectors.toList());
    }

    /**
     * Filters completed tasks. Completed tasks are not sorted by priority in the UI, 
     * but we apply the sort here for consistency.
     */
    public List<Task> getCompletedTasks() {
        return tasks.stream()
                .filter(Task::isCompleted)
                .sorted(PRIORITY_COMPARATOR) // Apply sorting
                .collect(Collectors.toList());
    }
}