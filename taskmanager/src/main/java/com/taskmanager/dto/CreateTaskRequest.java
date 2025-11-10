package com.taskmanager.dto;


import com.taskmanager.model.Task.Priority;
import javax.validation.constraints.NotBlank;
import java.time.LocalDate;

public class CreateTaskRequest {
    @NotBlank(message = "title is required")
    private String title;

    private String description;
    private LocalDate dueDate;
    private Priority priority;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }
}

