package main.java.com.taskmanager.service;

import com.taskmanager.dto.CreateTaskRequest;
import com.taskmanager.dto.TaskResponse;
import com.taskmanager.dto.UpdateTaskRequest;
import com.taskmanager.model.Task;
import com.taskmanager.repository.TaskRepository;
import com.taskmanager.util.SortOption;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class TaskServiceImpl implements TaskService {
    private final TaskRepository repository;

    public TaskServiceImpl(TaskRepository repository) {
        this.repository = repository;
    }

    @Override
    public TaskResponse createTask(CreateTaskRequest req) {
        if (req.getTitle() == null || req.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("title is required");
        }
        Task.Priority p = req.getPriority() == null ? Task.Priority.MEDIUM : req.getPriority();
        Task t = new Task(null, req.getTitle().trim(), req.getDescription(), req.getDueDate(), p, Task.Status.PENDING);
        Task saved = repository.save(t);
        return toResponse(saved);
    }

    @Override
    public TaskResponse getTask(Long id) {
        Task t = repository.findById(id).orElseThrow(() -> new com.taskmanager.exception.NotFoundException("Task not found: " + id));
        return toResponse(t);
    }

    @Override
    public TaskResponse updateTask(Long id, UpdateTaskRequest req) {
        Task existing = repository.findById(id).orElseThrow(() -> new com.taskmanager.exception.NotFoundException("Task not found: " + id));
        if (req.getTitle() != null && !req.getTitle().trim().isEmpty()) existing.setTitle(req.getTitle().trim());
        if (req.getDescription() != null) existing.setDescription(req.getDescription());
        if (req.getDueDate() != null) existing.setDueDate(req.getDueDate());
        if (req.getPriority() != null) existing.setPriority(req.getPriority());
        if (req.getStatus() != null) existing.setStatus(req.getStatus());
        Task saved = repository.save(existing);
        return toResponse(saved);
    }

    @Override
    public void deleteTask(Long id) {
        repository.findById(id).orElseThrow(() -> new com.taskmanager.exception.NotFoundException("Task not found: " + id));
        repository.deleteById(id);
    }

    @Override
    public List<TaskResponse> listTasks(TaskFilter filter, SortOption sortOption) {
        Stream<Task> stream = repository.findAll().stream();

        // filters
        if (filter.getStatus().isPresent()) {
            Task.Status s = filter.getStatus().get();
            stream = stream.filter(t -> t.getStatus() == s);
        }
        if (filter.getPriority().isPresent()) {
            Task.Priority p = filter.getPriority().get();
            stream = stream.filter(t -> t.getPriority() == p);
        }
        if (filter.getDueFrom().isPresent()) {
            LocalDate from = filter.getDueFrom().get();
            stream = stream.filter(t -> t.getDueDate() != null && !t.getDueDate().isBefore(from));
        }
        if (filter.getDueTo().isPresent()) {
            LocalDate to = filter.getDueTo().get();
            stream = stream.filter(t -> t.getDueDate() != null && !t.getDueDate().isAfter(to));
        }

        // sorting
        if (sortOption != null && sortOption.getSortBy() != null) {
            Comparator<Task> comparator = getComparator(sortOption.getSortBy());
            if (comparator != null) {
                if (sortOption.getOrder() == SortOption.Order.DESC) comparator = comparator.reversed();
                stream = stream.sorted(comparator);
            }
        }

        return stream.map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public void clearAll() { repository.clear(); }

    // helpers
    private TaskResponse toResponse(Task t) {
        return new TaskResponse(t.getId(), t.getTitle(), t.getDescription(), t.getDueDate(), t.getPriority(), t.getStatus());
    }

    private Comparator<Task> getComparator(SortOption.SortBy sortBy) {
        switch (sortBy) {
            case DUE_DATE:
                return Comparator.comparing((Task t) -> Optional.ofNullable(t.getDueDate()).orElse(LocalDate.MAX));
            case PRIORITY:
                // define order HIGH > MEDIUM > LOW (so use ordinal reversed)
                Map<Task.Priority, Integer> order = new HashMap<>();
                order.put(Task.Priority.HIGH, 3);
                order.put(Task.Priority.MEDIUM, 2);
                order.put(Task.Priority.LOW, 1);
                return Comparator.comparing((Task t) -> order.getOrDefault(t.getPriority(), 0));
            case ID:
                return Comparator.comparing(Task::getId);
            default:
                return null;
        }
    }
}
