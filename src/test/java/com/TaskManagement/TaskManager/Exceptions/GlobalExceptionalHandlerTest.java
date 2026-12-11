package com.TaskManagement.TaskManager.Exceptions;

import com.TaskManagement.TaskManager.Controller.TaskController;
import com.TaskManagement.TaskManager.Controller.UserController;
import com.TaskManagement.TaskManager.Service.TaskService;
import com.TaskManagement.TaskManager.Service.UserService;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest({
        UserController.class,
        TaskController.class
})
class GlobalExceptionalHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private TaskService taskService;


    // 1. UserNotFoundException -> 404
    @Test
    void handleUserNotFound_returns404() throws Exception {

        when(userService.getUserById(99))
                .thenThrow(new UserNotFoundException(99));

        mockMvc.perform(get("/api/users/99"))
                .andExpect(status().isNotFound())
                .andExpect(content().string(
                        containsString("User not found")
                ));
    }


    // 2. TaskNotFoundException -> 404
    @Test
    void handleTaskNotFound_returns404() throws Exception {

        when(taskService.getTaskById(99))
                .thenThrow(new TaskNotFoundException(99));

        mockMvc.perform(get("/api/tasks/99"))
                .andExpect(status().isNotFound())
                .andExpect(content().string(
                        containsString("Task not found")
                ));
    }


    // 3. EmailAlreadyExistsException -> 409
    @Test
    void handleEmailAlreadyExists_returns409() throws Exception {

        when(userService.createUser(any()))
                .thenThrow(new EmailAlreadyExistsException(
                        "Email already exists"));

        String requestJson = """
                {
                    "username": "Ananth",
                    "email": "ananth@test.com",
                    "password": "Password@123"
                }
                """;

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isConflict())
                .andExpect(content().string(
                        containsString("Email already exists")
                ));
    }


    // 4. InvalidTaskStatusException -> 400
    @Test
    void handleInvalidTaskStatus_returns400() throws Exception {

        when(taskService.getTasksByStatus("INVALID"))
                .thenThrow(new InvalidTaskStatusException(
                        "Invalid task status"));

        mockMvc.perform(get("/api/tasks/status")
                        .param("status", "INVALID"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(
                        containsString("Invalid task status")
                ));
    }


    // 5. InvalidTaskPriorityException -> 400
    @Test
    void handleInvalidTaskPriority_returns400() throws Exception {

        when(taskService.getTasksByPriority("INVALID"))
                .thenThrow(new InvalidTaskPriorityException(
                        "Invalid task priority"));

        mockMvc.perform(get("/api/tasks/priority")
                        .param("priority", "INVALID"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(
                        containsString("Invalid task priority")
                ));
    }


    // 6. MethodArgumentNotValidException -> 400
    @Test
    void handleValidation_returns400() throws Exception {

        String invalidRequest = """
                {
                    "username": "",
                    "email": "invalid-email",
                    "password": ""
                }
                """;

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidRequest))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(
                        containsString("Validation failed")
                ));
    }


    // 7. HttpMessageNotReadableException -> 400
    @Test
    void handleUnreadableBody_returns400() throws Exception {

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ invalid json }"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(
                        containsString("Malformed JSON")
                ));
    }


    // 8. NoResourceFoundException -> 404
    @Test
    void handleNoResource_returns404() throws Exception {

        mockMvc.perform(get("/api/unknown-endpoint"))
                .andExpect(status().isNotFound())
                .andExpect(content().string(
                        containsString(
                                "The requested endpoint does not exist")
                ));
    }


    // 9. General Exception -> 500
    @Test
    void handleAnyOtherException_returns500() throws Exception {

        when(userService.getAllUsers())
                .thenThrow(new RuntimeException("Unexpected database error"));

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string(
                        containsString(
                                "Something went wrong on the server")
                ));
    }
}