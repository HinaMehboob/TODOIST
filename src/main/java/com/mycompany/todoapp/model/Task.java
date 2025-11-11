package com.mycompany.todoapp.model;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Represents a single ToDo Task.
 * Demonstrates Encapsulation (private fields, public getters/setters).
 */
public class Task {
    private final String id;
    private String title;
    private String description;
    private LocalDate dueDate;
    private TaskPriority priority;
    private boolean isCompleted;

    // Constructor
    public Task(String title, String description, LocalDate dueDate, TaskPriority priority) {
        this.id = UUID.randomUUID().toString(); // Use a unique ID
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.priority = priority;
        this.isCompleted = false; // Default state
    }

    // Getters (Accessors)
    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public LocalDate getDueDate() { return dueDate; }
    public TaskPriority getPriority() { return priority; }
    public boolean isCompleted() { return isCompleted; }

    // Setters (Mutators)
    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public void setPriority(TaskPriority priority) { this.priority = priority; }
    public void setCompleted(boolean completed) { isCompleted = completed; }

    /**
     * Helper method to toggle completion status.
     */
    public void toggleCompletion() {
        this.isCompleted = !this.isCompleted;
    }

    @Override
    public String toString() {
        return title + " (Due: " + dueDate + ", Priority: " + priority + ")";
    }
}