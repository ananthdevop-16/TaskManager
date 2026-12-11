package com.TaskManagement.TaskManager.Repository;

import com.TaskManagement.TaskManager.Model.Task;
import com.TaskManagement.TaskManager.Model.TaskPriority;
import com.TaskManagement.TaskManager.Model.TaskStatus;
import com.TaskManagement.TaskManager.Model.User;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class TaskRepositoryTest {

    private static final LocalDate TODAY = LocalDate.now();

    @Autowired
    private TaskRepository taskRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private EntityManager entityManager;

    private User alice;
    private User bob;

    @BeforeEach
    void setUp() {
        alice = saveUser("alice", "alice@x.com");
        bob = saveUser("bob", "bob@x.com");
    }

    private User saveUser(String username, String email) {
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword("secret1");
        return userRepository.saveAndFlush(user);
    }

    private Task saveTask(User owner, String title, TaskStatus status, TaskPriority priority, LocalDate due) {
        Task task = new Task();
        task.setTitle(title);
        task.setDescription("desc");
        task.setStatus(status);
        task.setPriority(priority);
        task.setDueDate(due);
        task.setUser(owner);
        return taskRepository.saveAndFlush(task);
    }

    @Test
    void save_assignsIdAndTimestamps() {
        Task saved = saveTask(alice, "Task", TaskStatus.PENDING, TaskPriority.LOW, TODAY);

        assertNotNull(saved.getTaskId());
        assertNotNull(saved.getCreatedAt());
        assertEquals("alice", saved.getUser().getUsername());
    }

    @Test
    void findByStatus_returnsOnlyMatching() {
        saveTask(alice, "A", TaskStatus.PENDING, TaskPriority.LOW, TODAY);
        saveTask(alice, "B", TaskStatus.COMPLETED, TaskPriority.LOW, TODAY);
        saveTask(bob, "C", TaskStatus.PENDING, TaskPriority.HIGH, TODAY);

        List<Task> result = taskRepository.findByStatus(TaskStatus.PENDING);

        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(t -> t.getStatus() == TaskStatus.PENDING));
        assertTrue(taskRepository.findByStatus(TaskStatus.IN_PROGRESS).isEmpty());
    }

    @Test
    void findByPriority_returnsOnlyMatching() {
        saveTask(alice, "A", TaskStatus.PENDING, TaskPriority.HIGH, TODAY);
        saveTask(alice, "B", TaskStatus.PENDING, TaskPriority.LOW, TODAY);

        List<Task> result = taskRepository.findByPriority(TaskPriority.HIGH);

        assertEquals(1, result.size());
        assertEquals("A", result.get(0).getTitle());
        assertTrue(taskRepository.findByPriority(TaskPriority.MEDIUM).isEmpty());
    }

    @Test
    void findByUser_UserId_returnsOnlyThatUsersTasks() {
        saveTask(alice, "Alice 1", TaskStatus.PENDING, TaskPriority.LOW, TODAY);
        saveTask(alice, "Alice 2", TaskStatus.PENDING, TaskPriority.LOW, TODAY);
        saveTask(bob, "Bob 1", TaskStatus.PENDING, TaskPriority.LOW, TODAY);

        assertEquals(2, taskRepository.findByUser_UserId(alice.getUserId()).size());
        assertEquals(1, taskRepository.findByUser_UserId(bob.getUserId()).size());
        assertTrue(taskRepository.findByUser_UserId(99999).isEmpty());
    }

    @Test
    void findByDueDateBeforeAndStatusNot_returnsOverdueAndNotCompleted() {
        saveTask(alice, "Overdue pending", TaskStatus.PENDING, TaskPriority.LOW, TODAY.minusDays(2));
        saveTask(alice, "Overdue in progress", TaskStatus.IN_PROGRESS, TaskPriority.LOW, TODAY.minusDays(1));
        saveTask(alice, "Overdue completed", TaskStatus.COMPLETED, TaskPriority.LOW, TODAY.minusDays(5));
        saveTask(alice, "Due today", TaskStatus.PENDING, TaskPriority.LOW, TODAY);
        saveTask(alice, "Due later", TaskStatus.PENDING, TaskPriority.LOW, TODAY.plusDays(3));

        List<Task> result = taskRepository.findByDueDateBeforeAndStatusNot(TODAY, TaskStatus.COMPLETED);

        assertEquals(2, result.size());
        assertTrue(result.stream().map(Task::getTitle)
                .allMatch(t -> t.equals("Overdue pending") || t.equals("Overdue in progress")));
    }

    @Test
    void findByTitleContainingIgnoreCase_matchesAnyCaseAndPartial() {
        saveTask(alice, "Weekly Report", TaskStatus.PENDING, TaskPriority.LOW, TODAY);
        saveTask(alice, "Prepare REPORT draft", TaskStatus.PENDING, TaskPriority.LOW, TODAY);
        saveTask(alice, "Buy milk", TaskStatus.PENDING, TaskPriority.LOW, TODAY);

        assertEquals(2, taskRepository.findByTitleContainingIgnoreCase("report").size());
        assertEquals(1, taskRepository.findByTitleContainingIgnoreCase("MILK").size());
        assertTrue(taskRepository.findByTitleContainingIgnoreCase("zzz").isEmpty());
    }

    @Test
    void deletingUser_cascadesToTheirTasks() {
        saveTask(alice, "Alice 1", TaskStatus.PENDING, TaskPriority.LOW, TODAY);
        saveTask(alice, "Alice 2", TaskStatus.PENDING, TaskPriority.LOW, TODAY);
        saveTask(bob, "Bob 1", TaskStatus.PENDING, TaskPriority.LOW, TODAY);
        entityManager.flush();
        entityManager.clear();   // reload from DB so alice.getTasks() is populated

        User reloaded = userRepository.findById(alice.getUserId()).orElseThrow();
        userRepository.delete(reloaded);
        entityManager.flush();

        assertEquals(1, taskRepository.count());
        assertEquals("Bob 1", taskRepository.findAll().get(0).getTitle());
    }
}
