package com.taskmanager.api;


import com.taskmanager.dto.CreateTaskRequest;
import com.taskmanager.dto.TaskResponse;
import com.taskmanager.dto.UpdateTaskRequest;
import com.taskmanager.model.Task;
import com.taskmanager.service.TaskFilter;
import com.taskmanager.service.TaskService;
import com.taskmanager.util.SortOption;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {
    private final TaskService service;

    public TaskController(TaskService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<TaskResponse> create(@Valid @RequestBody CreateTaskRequest req) {
        TaskResponse r = service.createTask(req);
        return ResponseEntity.status(201).body(r);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> get(@PathVariable Long id) {
        return ResponseEntity.ok(service.getTask(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskResponse> update(@PathVariable Long id, @RequestBody UpdateTaskRequest req) {
        return ResponseEntity.ok(service.updateTask(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteTask(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<TaskResponse>> list(
            @RequestParam Optional<Task.Status> status,
            @RequestParam Optional<Task.Priority> priority,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Optional<LocalDate> dueFrom,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Optional<LocalDate> dueTo,
            @RequestParam Optional<String> sortBy,
            @RequestParam Optional<String> order
    ) {
        TaskFilter filter = new TaskFilter();
        filter.setStatus(status);
        filter.setPriority(priority);
        filter.setDueFrom(dueFrom);
        filter.setDueTo(dueTo);

        SortOption sortOption = null;
        if (sortBy.isPresent()) {
            try {
                SortOption.SortBy sb = SortOption.SortBy.valueOf(sortBy.get().toUpperCase());
                SortOption.Order ord = order.map(String::toUpperCase).map(SortOption.Order::valueOf).orElse(SortOption.Order.ASC);
                sortOption = new SortOption(sb, ord);
            } catch (IllegalArgumentException ex) {
                // ignore invalid values -> no sort
            }
        }

        return ResponseEntity.ok(service.listTasks(filter, sortOption));
    }
}
