package main.java.com.taskmanager.repository;


import com.taskmanager.model.Task;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryTaskRepository implements TaskRepository {
    private final Map<Long, Task> store = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong(1);

    @Override
    public Task save(Task task) {
        if (task.getId() == null) {
            task.setId(idCounter.getAndIncrement());
        }
        store.put(task.getId(), copy(task));
        return copy(task);
    }

    @Override
    public Optional<Task> findById(Long id) {
        return Optional.ofNullable(store.get(id)).map(this::copy);
    }

    @Override
    public List<Task> findAll() {
        List<Task> list = new ArrayList<>();
        for (Task t : store.values()) list.add(copy(t));
        return list;
    }

    @Override
    public void deleteById(Long id) {
        store.remove(id);
    }

    @Override
    public void clear() {
        store.clear();
        idCounter.set(1);
    }

    // defensive copy to avoid exposing internal mutable objects
    private Task copy(Task t) {
        return new Task(t.getId(), t.getTitle(), t.getDescription(), t.getDueDate(), t.getPriority(), t.getStatus());
    }
}

