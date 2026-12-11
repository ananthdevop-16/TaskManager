package com.TaskManagement.TaskManager.Model;


import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static org.junit.jupiter.api.Assertions.*;

class TaskTest {

//    @Test
//    void taskGettersAndSetters_shouldWorkCorrectly() {
//
//        Task task = new Task();
//
//        LocalDate dueDate = LocalDate.parse("31-12-2027", DateTimeFormatter.ofPattern("dd-MM-yyyy"));
//        LocalDateTime createdAt = LocalDateTime.now();
//        LocalDateTime updatedAt = LocalDateTime.now();
//
//        task.setTaskId(1);
//        task.setTitle("Complete testing");
//        task.setDescription("Write unit tests");
//        task.setStatus(TaskStatus.PENDING);
//        task.setPriority(TaskPriority.HIGH);
//        task.setDueDate(dueDate);
//        task.setCreatedAt(createdAt);
//        task.setUpdatedAt(updatedAt);
//
//        assertEquals(1, task.getTaskId());
//        assertEquals("Complete testing", task.getTitle());
//        assertEquals("Write unit tests", task.getDescription());
//        assertEquals("PENDING", task.getStatus().name());
//        assertEquals("HIGH", task.getPriority().name());
//        assertEquals(dueDate, task.getDueDate());
//        assertEquals(createdAt, task.getCreatedAt());
//        assertEquals(updatedAt, task.getUpdatedAt());
//    }

    @Test
    void setUser_shouldAssignUserToTask() {

        User user = new User();
        user.setUserId(1);
        user.setUsername("Ananth");

        Task task = new Task();
        task.setUser(user);

        assertNotNull(task.getUser());
        assertEquals(1, task.getUser().getUserId());
        assertEquals("Ananth", task.getUser().getUsername());
        assertSame(user, task.getUser());
    }

    @Test
    void newTask_shouldHaveNullDefaultValues() {

        Task task = new Task();

        assertNull(task.getTaskId());
        assertNull(task.getTitle());
        assertNull(task.getDescription());
        assertNull(task.getStatus());
        assertNull(task.getPriority());
        assertNull(task.getDueDate());
        assertNull(task.getUser());
    }
}

