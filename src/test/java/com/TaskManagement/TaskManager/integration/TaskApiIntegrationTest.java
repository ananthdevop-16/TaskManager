package com.TaskManagement.TaskManager.integration;

import com.TaskManagement.TaskManager.DTO.TaskRequestDTO;
import com.TaskManagement.TaskManager.DTO.TaskStatusUpdateDTO;
import com.TaskManagement.TaskManager.DTO.TaskUpdateDTO;
import com.TaskManagement.TaskManager.Model.Task;
import com.TaskManagement.TaskManager.Model.TaskPriority;
import com.TaskManagement.TaskManager.Model.TaskStatus;
import com.TaskManagement.TaskManager.Model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
        import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class TaskApiIntegrationTest extends BaseIntegrationTest {

    private static final LocalDate FUTURE = LocalDate.now().plusDays(7);
    private User alice;
    private User bob;

    @BeforeEach
    void createUsers() {
        alice = saveUser("alice", "alice@x.com");
        bob = saveUser("bob", "bob@x.com");
    }

    private String json(Object o) throws Exception {
        return objectMapper.writeValueAsString(o);
    }

    // ---------------- create ----------------
    @Test
    void createTask_persistsAndReturnsOwnerInfo() throws Exception {
        TaskRequestDTO request = new TaskRequestDTO("  Write report ", "desc", "pending", "high", FUTURE, alice.getUserId());

        mockMvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON).content(json(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.taskId").isNumber())
                .andExpect(jsonPath("$.title").value("Write report"))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.priority").value("HIGH"))
                .andExpect(jsonPath("$.dueDate").value(fmt(FUTURE)))
                .andExpect(jsonPath("$.userId").value(alice.getUserId()))
                .andExpect(jsonPath("$.username").value("alice"));

        assertEquals(1, taskRepository.count());
    }

    @Test
    void createTask_unknownUser_returns404() throws Exception {
        TaskRequestDTO request = new TaskRequestDTO("Title", "d", "PENDING", "LOW", FUTURE, 99999);

        mockMvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON).content(json(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    void createTask_invalidBody_returns400() throws Exception {
        mockMvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.title").exists())
                .andExpect(jsonPath("$.validationErrors.status").exists())
                .andExpect(jsonPath("$.validationErrors.priority").exists())
                .andExpect(jsonPath("$.validationErrors.dueDate").exists())
                .andExpect(jsonPath("$.validationErrors.userId").exists());
    }

    @Test
    void createTask_pastDueDate_returns400() throws Exception {
        TaskRequestDTO request = new TaskRequestDTO("Title", "d", "PENDING", "LOW",
                LocalDate.now().minusDays(1), alice.getUserId());

        mockMvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON).content(json(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.dueDate").exists());
    }

    @Test
    void createTask_wrongDateFormat_returns400() throws Exception {
        String body = """
                {"title":"Title","status":"PENDING","priority":"LOW","dueDate":"2030-01-01","userId":%d}"""
                .formatted(alice.getUserId());

        mockMvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    // ---------------- read ----------------
    @Test
    void getAllTasks_andGetById() throws Exception {
        Task t1 = saveTask(alice, "One", TaskStatus.PENDING, TaskPriority.LOW, FUTURE);
        saveTask(bob, "Two", TaskStatus.COMPLETED, TaskPriority.HIGH, FUTURE);

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        mockMvc.perform(get("/api/tasks/{id}", t1.getTaskId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("One"));
    }

    @Test
    void getTaskById_notFound_returns404() throws Exception {
        mockMvc.perform(get("/api/tasks/{id}", 99999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not Found"));
    }

    // ---------------- update ----------------
    @Test
    void updateTask_changesFieldsAndOwner() throws Exception {
        Task task = saveTask(alice, "Old", TaskStatus.PENDING, TaskPriority.LOW, FUTURE);
        TaskUpdateDTO update = new TaskUpdateDTO("New title", "new desc", "in_progress", "high",
                FUTURE.plusDays(2), bob.getUserId());

        mockMvc.perform(put("/api/tasks/{id}", task.getTaskId()).contentType(MediaType.APPLICATION_JSON).content(json(update)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("New title"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.priority").value("HIGH"))
                .andExpect(jsonPath("$.dueDate").value(fmt(FUTURE.plusDays(2))))
                .andExpect(jsonPath("$.username").value("bob"));
    }

    @Test
    void updateTask_titleOnly_keepsOtherFields() throws Exception {
        Task task = saveTask(alice, "Old", TaskStatus.PENDING, TaskPriority.LOW, FUTURE);

        mockMvc.perform(put("/api/tasks/{id}", task.getTaskId()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Renamed\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Renamed"))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.username").value("alice"));
    }

    @Test
    void updateTask_reopeningCompleted_returns400() throws Exception {
        Task task = saveTask(alice, "Done", TaskStatus.COMPLETED, TaskPriority.LOW, FUTURE);

        mockMvc.perform(put("/api/tasks/{id}", task.getTaskId()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Done\",\"status\":\"PENDING\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateTask_unknownTaskOrUser_returns404() throws Exception {
        mockMvc.perform(put("/api/tasks/{id}", 99999).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Whatever\"}"))
                .andExpect(status().isNotFound());

        Task task = saveTask(alice, "Old", TaskStatus.PENDING, TaskPriority.LOW, FUTURE);
        mockMvc.perform(put("/api/tasks/{id}", task.getTaskId()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Old task\",\"userId\":99999}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateTask_blankTitle_returns400() throws Exception {
        Task task = saveTask(alice, "Old", TaskStatus.PENDING, TaskPriority.LOW, FUTURE);

        mockMvc.perform(put("/api/tasks/{id}", task.getTaskId()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\" \"}"))
                .andExpect(status().isBadRequest());
    }

    // ---------------- status patch ----------------
    @Test
    void updateTaskStatus_success() throws Exception {
        Task task = saveTask(alice, "Task", TaskStatus.PENDING, TaskPriority.LOW, FUTURE);

        mockMvc.perform(patch("/api/tasks/{id}/status", task.getTaskId()).contentType(MediaType.APPLICATION_JSON)
                        .content(json(new TaskStatusUpdateDTO("completed"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));
    }

    @Test
    void updateTaskStatus_completedCannotBeReopened() throws Exception {
        Task task = saveTask(alice, "Task", TaskStatus.COMPLETED, TaskPriority.LOW, FUTURE);

        mockMvc.perform(patch("/api/tasks/{id}/status", task.getTaskId()).contentType(MediaType.APPLICATION_JSON)
                        .content(json(new TaskStatusUpdateDTO("PENDING"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateTaskStatus_invalidValue_returns400() throws Exception {
        Task task = saveTask(alice, "Task", TaskStatus.PENDING, TaskPriority.LOW, FUTURE);

        mockMvc.perform(patch("/api/tasks/{id}/status", task.getTaskId()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"DONE\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.status").exists());
    }

    @Test
    void updateTaskStatus_notFound_returns404() throws Exception {
        mockMvc.perform(patch("/api/tasks/{id}/status", 99999).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"PENDING\"}"))
                .andExpect(status().isNotFound());
    }

    // ---------------- delete ----------------
    @Test
    void deleteTask_thenGetReturns404() throws Exception {
        Task task = saveTask(alice, "Task", TaskStatus.PENDING, TaskPriority.LOW, FUTURE);

        mockMvc.perform(delete("/api/tasks/{id}", task.getTaskId())).andExpect(status().isNoContent());
        mockMvc.perform(get("/api/tasks/{id}", task.getTaskId())).andExpect(status().isNotFound());
        assertEquals(0, taskRepository.count());
    }

    @Test
    void deleteTask_notFound_returns404() throws Exception {
        mockMvc.perform(delete("/api/tasks/{id}", 99999)).andExpect(status().isNotFound());
    }

    // ---------------- filters ----------------
    @Test
    void getTasksByStatus() throws Exception {
        saveTask(alice, "A", TaskStatus.PENDING, TaskPriority.LOW, FUTURE);
        saveTask(alice, "B", TaskStatus.COMPLETED, TaskPriority.LOW, FUTURE);

        mockMvc.perform(get("/api/tasks/status").param("status", "pending"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("A"));
    }

    @Test
    void getTasksByStatus_invalid_returns400() throws Exception {
        mockMvc.perform(get("/api/tasks/status").param("status", "bogus"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getOverdueTasks_onlyPastDueAndNotCompleted() throws Exception {
        LocalDate past = LocalDate.now().minusDays(3);
        saveTask(alice, "Overdue", TaskStatus.PENDING, TaskPriority.LOW, past);
        saveTask(alice, "Done late", TaskStatus.COMPLETED, TaskPriority.LOW, past);
        saveTask(alice, "Not due yet", TaskStatus.PENDING, TaskPriority.LOW, FUTURE);

        mockMvc.perform(get("/api/tasks/overdue"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Overdue"));
    }

    @Test
    void getTasksByUserId() throws Exception {
        saveTask(alice, "Alice task", TaskStatus.PENDING, TaskPriority.LOW, FUTURE);
        saveTask(bob, "Bob task", TaskStatus.PENDING, TaskPriority.LOW, FUTURE);

        mockMvc.perform(get("/api/tasks/user/{id}", alice.getUserId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Alice task"));
    }

    @Test
    void getTasksByUserId_unknownUser_returns404() throws Exception {
        mockMvc.perform(get("/api/tasks/user/{id}", 99999)).andExpect(status().isNotFound());
    }

    @Test
    void getTasksByPriority() throws Exception {
        saveTask(alice, "Urgent", TaskStatus.PENDING, TaskPriority.HIGH, FUTURE);
        saveTask(alice, "Chill", TaskStatus.PENDING, TaskPriority.LOW, FUTURE);

        mockMvc.perform(get("/api/tasks/priority").param("priority", "high"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Urgent"));
    }

    @Test
    void getTasksByPriority_invalid_returns400() throws Exception {
        mockMvc.perform(get("/api/tasks/priority").param("priority", "urgent"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void searchTasksByTitle_isCaseInsensitiveAndTrimmed() throws Exception {
        saveTask(alice, "Weekly Report", TaskStatus.PENDING, TaskPriority.LOW, FUTURE);
        saveTask(alice, "Buy milk", TaskStatus.PENDING, TaskPriority.LOW, FUTURE);

        mockMvc.perform(get("/api/tasks/search").param("title", "  report "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Weekly Report"));
    }

    // ---------------- misc ----------------
    @Test
    void unknownEndpoint_returns404Json() throws Exception {
        mockMvc.perform(get("/api/does-not-exist"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("The requested endpoint does not exist"));
    }
}