package com.TaskManagement.TaskManager.Model;



import com.TaskManagement.TaskManager.Exceptions.InvalidTaskPriorityException;
import com.TaskManagement.TaskManager.Exceptions.InvalidTaskStatusException;
import com.TaskManagement.TaskManager.Model.Task;
import com.TaskManagement.TaskManager.Model.TaskPriority;
import com.TaskManagement.TaskManager.Model.TaskStatus;
import com.TaskManagement.TaskManager.Model.User;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ModelTest {

    @Test
    void user_gettersAndSetters() {
        User user = new User();
        LocalDateTime now = LocalDateTime.now();
        assertNotNull(user.getTasks());
        assertTrue(user.getTasks().isEmpty());

        user.setUserId(1);
        user.setUsername("alice");
        user.setEmail("a@x.com");
        user.setPassword("secret1");
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        user.setTasks(List.of(new Task()));

        assertEquals(1, user.getUserId());
        assertEquals("alice", user.getUsername());
        assertEquals("a@x.com", user.getEmail());
        assertEquals("secret1", user.getPassword());
        assertEquals(now, user.getCreatedAt());
        assertEquals(now, user.getUpdatedAt());
        assertEquals(1, user.getTasks().size());
    }

    @Test
    void task_gettersAndSetters() {
        Task task = new Task();
        User owner = new User();
        LocalDateTime now = LocalDateTime.now();
        LocalDate due = LocalDate.of(2030, 5, 1);

        task.setTaskId(7);
        task.setTitle("Title");
        task.setDescription("Desc");
        task.setStatus(TaskStatus.IN_PROGRESS);
        task.setPriority(TaskPriority.HIGH);
        task.setDueDate(due);
        task.setUser(owner);
        task.setCreatedAt(now);
        task.setUpdatedAt(now.plusHours(1));

        assertEquals(7, task.getTaskId());
        assertEquals("Title", task.getTitle());
        assertEquals("Desc", task.getDescription());
        assertEquals(TaskStatus.IN_PROGRESS, task.getStatus());
        assertEquals(TaskPriority.HIGH, task.getPriority());
        assertEquals(due, task.getDueDate());
        assertSame(owner, task.getUser());
        assertEquals(now, task.getCreatedAt());
        assertEquals(now.plusHours(1), task.getUpdatedAt());
    }

    // NOTE: these assume fromString() is case-insensitive and throws the custom exceptions
    // on invalid input. Adjust if your enums behave differently.
    @Test
    void taskStatus_fromString() {
        assertEquals(TaskStatus.PENDING, TaskStatus.fromString("PENDING"));
        assertEquals(TaskStatus.IN_PROGRESS, TaskStatus.fromString("in_progress"));
        assertEquals(TaskStatus.COMPLETED, TaskStatus.fromString("  Completed "));
        assertThrows(InvalidTaskStatusException.class, () -> TaskStatus.fromString("DONE"));
        assertThrows(InvalidTaskStatusException.class, () -> TaskStatus.fromString(null));
        assertThrows(InvalidTaskStatusException.class, () -> TaskStatus.fromString("  "));
    }

    @Test
    void taskPriority_fromString() {
        assertEquals(TaskPriority.LOW, TaskPriority.fromString("LOW"));
        assertEquals(TaskPriority.MEDIUM, TaskPriority.fromString("medium"));
        assertEquals(TaskPriority.HIGH, TaskPriority.fromString("  High "));
        assertThrows(InvalidTaskPriorityException.class, () -> TaskPriority.fromString("URGENT"));
        assertThrows(InvalidTaskPriorityException.class, () -> TaskPriority.fromString(null));
        assertThrows(InvalidTaskPriorityException.class, () -> TaskPriority.fromString(" "));
    }
}