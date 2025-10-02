package com.example.demo.TDD;

import com.example.demo.service.TaskService;
import com.example.demo.model.Task;
import com.example.demo.repository.TaskRepository;
import org.mockito.Mockito;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TaskServiceTest {

    @Test
    void testAddTask() {
        TaskRepository repo = Mockito.mock(TaskRepository.class);
        Mockito.when(repo.save(Mockito.any(Task.class)))
                .thenAnswer(invocation -> {
                    Task t = invocation.getArgument(0);
                    // Simulate ID assignment as DB would do
                    t.setId(1L);
                    return t;
                });
        TaskService service = new TaskService(repo);
        Task task = service.addTask("My first task");
        assertNotNull(task.getId());
        assertEquals("My first task", task.getTitle());
        Mockito.verify(repo, Mockito.times(1)).save(Mockito.any(Task.class));
    }

    @Test
    void testAddTaskWithEmptyTitle() {
        TaskRepository repo = Mockito.mock(TaskRepository.class);
        TaskService service = new TaskService(repo);
        Exception exception = assertThrows(IllegalArgumentException.class,
                () -> service.addTask(""));
        assertEquals("Title cannot be empty", exception.getMessage());
        Mockito.verify(repo, Mockito.never()).save(Mockito.any());
    }
}