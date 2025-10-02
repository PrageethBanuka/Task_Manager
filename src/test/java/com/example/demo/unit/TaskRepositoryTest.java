package com.example.demo.unit;

import com.example.demo.model.Task;
import com.example.demo.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestPropertySource(properties = {
    // Use a shared in-memory SQLite DB for the scope of the test context
    "spring.datasource.url=jdbc:sqlite:file:memdb1?mode=memory&cache=shared",
    "spring.datasource.driver-class-name=org.sqlite.JDBC",
    "spring.jpa.database-platform=org.hibernate.community.dialect.SQLiteDialect",
    // Ensure a clean schema each test context
    "spring.jpa.hibernate.ddl-auto=create-drop",
    // Keep pool to single connection for SQLite memory stability
    "spring.datasource.hikari.maximum-pool-size=1"
})
class TaskRepositoryTest {

    @Autowired
    private TaskRepository taskRepository;

    @Test
    void testSaveTask() {
        Task task = new Task();
        task.setTitle("Unit Test Task");

        Task saved = taskRepository.save(task);

        assertNotNull(saved.getId());
        assertEquals("Unit Test Task", saved.getTitle());
    }

    @Test
    void testTaskTitleNotNull() {
        Task task = new Task();
        task.setTitle(null); // invalid

        assertThrows(Exception.class, () -> {
            taskRepository.saveAndFlush(task);
        });
    }
}