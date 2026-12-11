package com.TaskManagement.TaskManager.Controller;

import com.TaskManagement.TaskManager.DTO.UserRequestDTO;
import com.TaskManagement.TaskManager.DTO.UserResponseDTO;
import com.TaskManagement.TaskManager.DTO.UserUpdateDTO;
import com.TaskManagement.TaskManager.Exceptions.EmailAlreadyExistsException;
import com.TaskManagement.TaskManager.Exceptions.GlobalExceptionHandler;
import com.TaskManagement.TaskManager.Exceptions.UserNotFoundException;
import com.TaskManagement.TaskManager.Service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;
    @InjectMocks
    private UserController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private UserResponseDTO response(int id) {
        return new UserResponseDTO(id, "alice", "alice@x.com");
    }

    @Test
    void getAllUsers_returns200() throws Exception {
        when(userService.getAllUsers()).thenReturn(List.of(response(1), response(2)));

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].username").value("alice"));
    }

    @Test
    void getUserById_returns200() throws Exception {
        when(userService.getUserById(1)).thenReturn(response(1));

        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void getUserById_notFound_returns404() throws Exception {
        when(userService.getUserById(9)).thenThrow(new UserNotFoundException(9));

        mockMvc.perform(get("/api/users/9"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void createUser_valid_returns201() throws Exception {
        when(userService.createUser(any(UserRequestDTO.class))).thenReturn(response(1));

        mockMvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"alice\",\"email\":\"alice@x.com\",\"password\":\"secret1\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("alice@x.com"));
    }

    @Test
    void createUser_invalid_returns400() throws Exception {
        mockMvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"ab\",\"email\":\"not-an-email\",\"password\":\"123\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.username").exists())
                .andExpect(jsonPath("$.validationErrors.email").exists())
                .andExpect(jsonPath("$.validationErrors.password").exists());
        verifyNoInteractions(userService);
    }

    @Test
    void createUser_duplicateEmail_returns409() throws Exception {
        when(userService.createUser(any(UserRequestDTO.class))).thenThrow(new EmailAlreadyExistsException("alice@x.com"));

        mockMvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"alice\",\"email\":\"alice@x.com\",\"password\":\"secret1\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void updateUser_valid_returns200() throws Exception {
        when(userService.updateUser(eq(1), any(UserUpdateDTO.class))).thenReturn(response(1));

        mockMvc.perform(put("/api/users/1").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"alice2\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void updateUser_blankUsername_returns400() throws Exception {
        mockMvc.perform(put("/api/users/1").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\" \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.username").exists());
    }

    @Test
    void deleteUser_returns204() throws Exception {
        mockMvc.perform(delete("/api/users/1")).andExpect(status().isNoContent());
        verify(userService).deleteUser(1);
    }

    @Test
    void deleteUser_notFound_returns404() throws Exception {
        doThrow(new UserNotFoundException(5)).when(userService).deleteUser(5);

        mockMvc.perform(delete("/api/users/5")).andExpect(status().isNotFound());
    }
}