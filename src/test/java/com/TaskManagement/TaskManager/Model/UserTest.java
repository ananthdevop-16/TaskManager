package com.TaskManagement.TaskManager.Model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

//    @Test
//    void userGettersAndSetters_shouldWorkCorrectly() {
//
//        User user = new User();
//
//        LocalDateTime createdAt = LocalDateTime.now();
//        LocalDateTime updatedAt = LocalDateTime.now();
//
//        user.setUserId(1);
//        user.setUsername("Ananth");
//        user.setEmail("ananth@test.com");
//        user.setPassword("Password@123");
//        user.setCreatedAt(createdAt);
//        user.setUpdatedAt(updatedAt);
//
//        assertEquals(1, user.getUserId());
//        assertEquals("Ananth", user.getUsername());
//        assertEquals("ananth@test.com", user.getEmail());
//        assertEquals("Password@123", user.getPassword());
//        assertEquals(createdAt, user.getCreatedAt());
//        assertEquals(updatedAt, user.getUpdatedAt());
//    }

    @Test
    void newUser_shouldInitializeEmptyTaskList() {

        User user = new User();

        assertNotNull(user.getTasks());
        assertTrue(user.getTasks().isEmpty());
    }

    @Test
    void setTasks_shouldAssignTaskList() {

        User user = new User();

        Task task1 = new Task();
        task1.setTaskId(1);
        task1.setTitle("Learn Java");

        Task task2 = new Task();
        task2.setTaskId(2);
        task2.setTitle("Learn Spring Boot");

        List<Task> tasks = new ArrayList<>();
        tasks.add(task1);
        tasks.add(task2);

        user.setTasks(tasks);

        assertEquals(2, user.getTasks().size());
        assertEquals("Learn Java", user.getTasks().get(0).getTitle());
        assertEquals("Learn Spring Boot", user.getTasks().get(1).getTitle());
        assertSame(tasks, user.getTasks());
    }

    @Test
    void userCanHaveMultipleTasks() {

        User user = new User();
        user.setUserId(1);
        user.setUsername("Ananth");

        Task task1 = new Task();
        task1.setTitle("Complete Java");

        Task task2 = new Task();
        task2.setTitle("Complete Spring Boot");

        user.getTasks().add(task1);
        user.getTasks().add(task2);

        assertEquals(2, user.getTasks().size());
    }
}
