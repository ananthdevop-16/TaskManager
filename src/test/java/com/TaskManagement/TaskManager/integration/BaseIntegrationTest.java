package com.TaskManagement.TaskManager.integration;

import com.TaskManagement.TaskManager.Model.Task;
import com.TaskManagement.TaskManager.Model.TaskPriority;
import com.TaskManagement.TaskManager.Model.TaskStatus;
import com.TaskManagement.TaskManager.Model.User;
import com.TaskManagement.TaskManager.Repository.TaskRepository;
import com.TaskManagement.TaskManager.Repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Boots the full application (controllers, services, JPA, H2) and gives every
 * test an empty database.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
abstract class BaseIntegrationTest {

    @Autowired
    protected MockMvc mockMvc;
    @Autowired
    protected ObjectMapper objectMapper;
    @Autowired
    protected UserRepository userRepository;
    @Autowired
    protected TaskRepository taskRepository;

    @BeforeEach
    void cleanDatabase() {
        taskRepository.deleteAll();
        userRepository.deleteAll();
    }

    protected User saveUser(String username, String email) {
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword("secret1");
        return userRepository.save(user);
    }

    protected Task saveTask(User owner, String title, TaskStatus status, TaskPriority priority, LocalDate due) {
        Task task = new Task();
        task.setTitle(title);
        task.setDescription("desc");
        task.setStatus(status);
        task.setPriority(priority);
        task.setDueDate(due);
        task.setUser(owner);
        return taskRepository.save(task);
    }

    protected static String fmt(LocalDate date) {
        return date.format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
    }
}