package test.java.com.taskmanager.service;


import com.taskmanager.dto.CreateTaskRequest;
import com.taskmanager.dto.UpdateTaskRequest;
import com.taskmanager.dto.TaskResponse;
import com.taskmanager.model.Task;
import com.taskmanager.repository.InMemoryTaskRepository;
import com.taskmanager.repository.TaskRepository;
import com.taskmanager.util.SortOption;
import org.junit.jupiter.api.*;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TaskServiceImplTest {

    private TaskServiceImpl service;
    private TaskRepository repo;

    @BeforeEach
    void setUp() {
        repo = new InMemoryTaskRepository();
        service = new TaskServiceImpl(repo);
    }

    @AfterEach
    void tearDown() {
        repo.clear();
    }

    @Test
    void createAndGetTask() {
        CreateTaskRequest r = new CreateTaskRequest();
        r.setTitle("Test task");
        r.setDescription("desc");
        r.setPriority(Task.Priority.HIGH);
        TaskResponse created = service.createTask(r);

        assertNotNull(created.getId());
        assertEquals("Test task", created.getTitle());

        TaskResponse fetched = service.getTask(created.getId());
        assertEquals(created.getId(), fetched.getId());
    }

    @Test
    void createInvalidTitle() {
        CreateTaskRequest r = new CreateTaskRequest();
        r.setTitle("   ");
        Exception ex = assertThrows(IllegalArgumentException.class, () -> service.createTask(r));
        assertTrue(ex.getMessage().contains("title"));
    }

    @Test
    void updateTask() {
        CreateTaskRequest r = new CreateTaskRequest();
        r.setTitle("t1");
        r.setPriority(Task.Priority.MEDIUM);
        TaskResponse created = service.createTask(r);

        UpdateTaskRequest u = new UpdateTaskRequest();
        u.setTitle("t1-updated");
        u.setStatus(Task.Status.IN_PROGRESS);
        TaskResponse updated = service.updateTask(created.getId(), u);

        assertEquals("t1-updated", updated.getTitle());
        assertEquals(Task.Status.IN_PROGRESS, updated.getStatus());
    }

    @Test
    void deleteTask() {
        CreateTaskRequest r = new CreateTaskRequest();
        r.setTitle("t1");
        TaskResponse created = service.createTask(r);
        service.deleteTask(created.getId());
        assertThrows(RuntimeException.class, () -> service.getTask(created.getId()));
    }

    @Test
    void listWithFiltersAndSort() {
        CreateTaskRequest a = new CreateTaskRequest();
        a.setTitle("A");
        a.setPriority(Task.Priority.LOW);
        a.setDueDate(LocalDate.of(2024,1,1));
        service.createTask(a);

        CreateTaskRequest b = new CreateTaskRequest();
        b.setTitle("B");
        b.setPriority(Task.Priority.HIGH);
        b.setDueDate(LocalDate.of(2023,1,1));
        service.createTask(b);

        TaskFilter filter = new TaskFilter();
        filter.setPriority(java.util.Optional.of(Task.Priority.HIGH));
        SortOption sort = new SortOption(SortOption.SortBy.DUE_DATE, SortOption.Order.ASC);

        List<TaskResponse> results = service.listTasks(filter, sort);
        assertEquals(1, results.size());
        assertEquals("B", results.get(0).getTitle());
    }
}
