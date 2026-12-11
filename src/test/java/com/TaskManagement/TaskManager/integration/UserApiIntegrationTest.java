package com.TaskManagement.TaskManager.integration;

import com.TaskManagement.TaskManager.DTO.UserRequestDTO;
import com.TaskManagement.TaskManager.DTO.UserUpdateDTO;
import com.TaskManagement.TaskManager.Model.TaskPriority;
import com.TaskManagement.TaskManager.Model.TaskStatus;
import com.TaskManagement.TaskManager.Model.User;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class UserApiIntegrationTest extends BaseIntegrationTest {

    private String json(Object o) throws Exception {
        return objectMapper.writeValueAsString(o);
    }

    @Test
    void createUser_persistsAndNormalisesEmail() throws Exception {
        UserRequestDTO request = new UserRequestDTO("  Alice ", "Alice@Example.com", "secret1");

        mockMvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content(json(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").isNumber())
                .andExpect(jsonPath("$.username").value("Alice"))
                .andExpect(jsonPath("$.email").value("alice@example.com"))
                .andExpect(jsonPath("$.password").doesNotExist());

        assertEquals(1, userRepository.count());
    }

    @Test
    void createUser_duplicateEmail_returns409() throws Exception {
        saveUser("alice", "alice@example.com");
        UserRequestDTO request = new UserRequestDTO("other", "ALICE@example.com", "secret1");

        mockMvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content(json(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        assertEquals(1, userRepository.count());
    }

    @Test
    void createUser_invalidBody_returns400() throws Exception {
        mockMvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON)
                        .content(json(new UserRequestDTO("ab", "bad", "1"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.validationErrors.username").exists())
                .andExpect(jsonPath("$.validationErrors.email").exists())
                .andExpect(jsonPath("$.validationErrors.password").exists());
    }

    @Test
    void createUser_malformedJson_returns400() throws Exception {
        mockMvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content("{oops"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllUsers_returnsAll() throws Exception {
        saveUser("alice", "a@x.com");
        saveUser("bob", "b@x.com");

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].password").doesNotExist());
    }

    @Test
    void getUserById_foundAndNotFound() throws Exception {
        User saved = saveUser("alice", "a@x.com");

        mockMvc.perform(get("/api/users/{id}", saved.getUserId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("alice"));

        mockMvc.perform(get("/api/users/{id}", 99999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void updateUser_allFields() throws Exception {
        User saved = saveUser("alice", "a@x.com");

        mockMvc.perform(put("/api/users/{id}", saved.getUserId()).contentType(MediaType.APPLICATION_JSON)
                        .content(json(new UserUpdateDTO("alice2", "New@X.com", "newpass1"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("alice2"))
                .andExpect(jsonPath("$.email").value("new@x.com"));

        User reloaded = userRepository.findById(saved.getUserId()).orElseThrow();
        assertEquals("newpass1", reloaded.getPassword());
    }

    @Test
    void updateUser_onlyUsername_keepsOtherFields() throws Exception {
        User saved = saveUser("alice", "a@x.com");

        mockMvc.perform(put("/api/users/{id}", saved.getUserId()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"renamed\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("renamed"))
                .andExpect(jsonPath("$.email").value("a@x.com"));
    }

    @Test
    void updateUser_keepingOwnEmail_isAllowed() throws Exception {
        User saved = saveUser("alice", "a@x.com");

        mockMvc.perform(put("/api/users/{id}", saved.getUserId()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"alice\",\"email\":\"A@X.com\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("a@x.com"));
    }

    @Test
    void updateUser_emailOwnedByAnother_returns409() throws Exception {
        User alice = saveUser("alice", "a@x.com");
        saveUser("bob", "b@x.com");

        mockMvc.perform(put("/api/users/{id}", alice.getUserId()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"alice\",\"email\":\"b@x.com\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void updateUser_blankUsername_returns400() throws Exception {
        User saved = saveUser("alice", "a@x.com");

        mockMvc.perform(put("/api/users/{id}", saved.getUserId()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\" \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.username").exists());
    }

    @Test
    void updateUser_notFound_returns404() throws Exception {
        mockMvc.perform(put("/api/users/{id}", 99999).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"ghost\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteUser_removesUserAndTheirTasks() throws Exception {
        User alice = saveUser("alice", "a@x.com");
        saveTask(alice, "Task A", TaskStatus.PENDING, TaskPriority.LOW, LocalDate.now().plusDays(1));

        mockMvc.perform(delete("/api/users/{id}", alice.getUserId()))
                .andExpect(status().isNoContent());

        assertEquals(0, userRepository.count());
        assertEquals(0, taskRepository.count());
    }

    @Test
    void deleteUser_notFound_returns404() throws Exception {
        mockMvc.perform(delete("/api/users/{id}", 99999))
                .andExpect(status().isNotFound());
    }
}
