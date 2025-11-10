package main.java.com.taskmanager.service;


import com.taskmanager.model.Task;
import java.time.LocalDate;
import java.util.Optional;

public class TaskFilter {
    private Optional<Task.Status> status = Optional.empty();
    private Optional<Task.Priority> priority = Optional.empty();
    private Optional<LocalDate> dueFrom = Optional.empty();
    private Optional<LocalDate> dueTo = Optional.empty();

    public Optional<Task.Status> getStatus() { return status; }
    public void setStatus(Optional<Task.Status> status) { this.status = status; }
    public Optional<Task.Priority> getPriority() { return priority; }
    public void setPriority(Optional<Task.Priority> priority) { this.priority = priority; }
    public Optional<LocalDate> getDueFrom() { return dueFrom; }
    public void setDueFrom(Optional<LocalDate> dueFrom) { this.dueFrom = dueFrom; }
    public Optional<LocalDate> getDueTo() { return dueTo; }
    public void setDueTo(Optional<LocalDate> dueTo) { this.dueTo = dueTo; }
}
