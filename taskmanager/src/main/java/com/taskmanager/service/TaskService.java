package main.java.com.taskmanager.service;


import com.taskmanager.dto.CreateTaskRequest;
import com.taskmanager.dto.UpdateTaskRequest;
import com.taskmanager.dto.TaskResponse;
import com.taskmanager.util.SortOption;

import java.util.List;

public interface TaskService {
    TaskResponse createTask(CreateTaskRequest req);
    TaskResponse getTask(Long id);
    TaskResponse updateTask(Long id, UpdateTaskRequest req);
    void deleteTask(Long id);
    List<TaskResponse> listTasks(TaskFilter filter, SortOption sortOption);
    void clearAll(); // for tests
}
