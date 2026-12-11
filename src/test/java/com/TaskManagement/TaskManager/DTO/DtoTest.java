package com.TaskManagement.TaskManager.DTO;

import com.TaskManagement.TaskManager.DTO.*;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class DtoTest {

    private static Validator validator;
    private static final LocalDate FUTURE = LocalDate.now().plusDays(5);

    @BeforeAll
    static void init() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    private static Set<String> invalidFields(Object dto) {
        return validator.validate(dto).stream()
                .map(v -> v.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }

    // ---------------- TaskRequestDTO ----------------
    @Test
    void taskRequest_constructorsAndAccessors() {
        TaskRequestDTO dto = new TaskRequestDTO("Title", "desc", "PENDING", "LOW", FUTURE, 1);
        assertEquals("Title", dto.getTitle());
        assertEquals("desc", dto.getDescription());
        assertEquals("PENDING", dto.getStatus());
        assertEquals("LOW", dto.getPriority());
        assertEquals(FUTURE, dto.getDueDate());
        assertEquals(1, dto.getUserId());

        TaskRequestDTO empty = new TaskRequestDTO();
        empty.setTitle("T2");
        empty.setDescription("d2");
        empty.setStatus("COMPLETED");
        empty.setPriority("HIGH");
        empty.setDueDate(FUTURE.plusDays(1));
        empty.setUserId(2);
        assertEquals("T2", empty.getTitle());
        assertEquals("d2", empty.getDescription());
        assertEquals("COMPLETED", empty.getStatus());
        assertEquals("HIGH", empty.getPriority());
        assertEquals(FUTURE.plusDays(1), empty.getDueDate());
        assertEquals(2, empty.getUserId());
    }

    @Test
    void taskRequest_validationRules() {
        assertTrue(invalidFields(new TaskRequestDTO("Title", null, "pending", "low", FUTURE, 1)).isEmpty());
        assertEquals(Set.of("title", "status", "priority", "dueDate", "userId"),
                invalidFields(new TaskRequestDTO()));
        assertEquals(Set.of("title", "description", "status", "priority", "dueDate", "userId"),
                invalidFields(new TaskRequestDTO("a", "x".repeat(501), "BAD", "BAD",
                        LocalDate.now().minusDays(1), -1)));
    }

    // ---------------- TaskUpdateDTO ----------------
    @Test
    void taskUpdate_constructorsAndAccessors() {
        TaskUpdateDTO dto = new TaskUpdateDTO("Title", "desc", "PENDING", "LOW", FUTURE, 1);
        assertEquals("Title", dto.getTitle());
        assertEquals("desc", dto.getDescription());
        assertEquals("PENDING", dto.getStatus());
        assertEquals("LOW", dto.getPriority());
        assertEquals(FUTURE, dto.getDueDate());
        assertEquals(1, dto.getUserId());

        TaskUpdateDTO empty = new TaskUpdateDTO();
        empty.setTitle("T2");
        empty.setDescription("d2");
        empty.setStatus("COMPLETED");
        empty.setPriority("HIGH");
        empty.setDueDate(FUTURE);
        empty.setUserId(2);
        assertEquals("T2", empty.getTitle());
        assertEquals("d2", empty.getDescription());
        assertEquals("COMPLETED", empty.getStatus());
        assertEquals("HIGH", empty.getPriority());
        assertEquals(FUTURE, empty.getDueDate());
        assertEquals(2, empty.getUserId());
    }

    @Test
    void taskUpdate_validationRules() {
        assertTrue(invalidFields(new TaskUpdateDTO("Title", null, null, null, null, null)).isEmpty());
        assertEquals(Set.of("title"), invalidFields(new TaskUpdateDTO()));
        assertEquals(Set.of("title", "description", "status", "priority", "dueDate", "userId"),
                invalidFields(new TaskUpdateDTO("a", "x".repeat(501), "BAD", "BAD",
                        LocalDate.now().minusDays(1), 0)));
    }

    // ---------------- TaskStatusUpdateDTO ----------------
    @Test
    void taskStatusUpdate_accessorsAndValidation() {
        TaskStatusUpdateDTO dto = new TaskStatusUpdateDTO("PENDING");
        assertEquals("PENDING", dto.getStatus());
        dto.setStatus("completed");
        assertEquals("completed", dto.getStatus());

        assertTrue(invalidFields(dto).isEmpty());
        assertEquals(Set.of("status"), invalidFields(new TaskStatusUpdateDTO()));
        assertEquals(Set.of("status"), invalidFields(new TaskStatusUpdateDTO("DONE")));
    }

    // ---------------- TaskResponseDTO ----------------
    @Test
    void taskResponse_constructorsAndAccessors() {
        TaskResponseDTO dto = new TaskResponseDTO(1, "T", "d", "PENDING", "LOW", FUTURE, 2, "alice");
        assertEquals(1, dto.getTaskId());
        assertEquals("T", dto.getTitle());
        assertEquals("d", dto.getDescription());
        assertEquals("PENDING", dto.getStatus());
        assertEquals("LOW", dto.getPriority());
        assertEquals(FUTURE, dto.getDueDate());
        assertEquals(2, dto.getUserId());
        assertEquals("alice", dto.getUsername());

        TaskResponseDTO empty = new TaskResponseDTO();
        empty.setTaskId(3);
        empty.setTitle("T3");
        empty.setDescription("d3");
        empty.setStatus("COMPLETED");
        empty.setPriority("HIGH");
        empty.setDueDate(FUTURE.plusDays(1));
        empty.setUserId(4);
        empty.setUsername("bob");
        assertEquals(3, empty.getTaskId());
        assertEquals("T3", empty.getTitle());
        assertEquals("d3", empty.getDescription());
        assertEquals("COMPLETED", empty.getStatus());
        assertEquals("HIGH", empty.getPriority());
        assertEquals(FUTURE.plusDays(1), empty.getDueDate());
        assertEquals(4, empty.getUserId());
        assertEquals("bob", empty.getUsername());
    }

    // ---------------- UserRequestDTO ----------------
    @Test
    void userRequest_accessorsAndValidation() {
        UserRequestDTO dto = new UserRequestDTO("alice", "a@x.com", "secret1");
        assertEquals("alice", dto.getUsername());
        assertEquals("a@x.com", dto.getEmail());
        assertEquals("secret1", dto.getPassword());
        assertTrue(invalidFields(dto).isEmpty());

        UserRequestDTO empty = new UserRequestDTO();
        empty.setUsername("bob");
        empty.setEmail("b@x.com");
        empty.setPassword("pass123");
        assertEquals("bob", empty.getUsername());
        assertEquals("b@x.com", empty.getEmail());
        assertEquals("pass123", empty.getPassword());

        assertEquals(Set.of("username", "email", "password"), invalidFields(new UserRequestDTO()));
        assertEquals(Set.of("username", "email", "password"),
                invalidFields(new UserRequestDTO("ab", "nope", "123")));
    }

    // ---------------- UserUpdateDTO ----------------
    @Test
    void userUpdate_accessorsAndValidation() {
        UserUpdateDTO dto = new UserUpdateDTO("alice", "a@x.com", "secret1");
        assertEquals("alice", dto.getUsername());
        assertEquals("a@x.com", dto.getEmail());
        assertEquals("secret1", dto.getPassword());
        assertTrue(invalidFields(dto).isEmpty());

        UserUpdateDTO empty = new UserUpdateDTO();
        empty.setUsername("bob");
        empty.setEmail("b@x.com");
        empty.setPassword("pass123");
        assertEquals("bob", empty.getUsername());
        assertEquals("b@x.com", empty.getEmail());
        assertEquals("pass123", empty.getPassword());

        assertEquals(Set.of("username"), invalidFields(new UserUpdateDTO()));
        assertEquals(Set.of("username", "email", "password"),
                invalidFields(new UserUpdateDTO("ab", "nope", "123")));
    }

    // ---------------- UserResponseDTO ----------------
    @Test
    void userResponse_constructorsAndAccessors() {
        UserResponseDTO dto = new UserResponseDTO(1, "alice", "a@x.com");
        assertEquals(1, dto.getUserId());
        assertEquals("alice", dto.getUsername());
        assertEquals("a@x.com", dto.getEmail());

        UserResponseDTO empty = new UserResponseDTO();
        empty.setUserId(2);
        empty.setUsername("bob");
        empty.setEmail("b@x.com");
        assertEquals(2, empty.getUserId());
        assertEquals("bob", empty.getUsername());
        assertEquals("b@x.com", empty.getEmail());
    }

    // ---------------- ErrorResponse ----------------
    @Test
    void errorResponse_constructorsAndAccessors() {
        ErrorResponse simple = new ErrorResponse(404, "Not Found", "missing");
        assertEquals(404, simple.getStatus());
        assertEquals("Not Found", simple.getError());
        assertEquals("missing", simple.getMessage());
        assertNotNull(simple.getTimestamp());
        assertNull(simple.getValidationErrors());

        ErrorResponse withErrors = new ErrorResponse(400, "Bad Request", "Validation failed", Map.of("f", "bad"));
        assertEquals("bad", withErrors.getValidationErrors().get("f"));

        ErrorResponse empty = new ErrorResponse();
        LocalDateTime now = LocalDateTime.now();
        empty.setTimestamp(now);
        empty.setStatus(500);
        empty.setError("Internal Server Error");
        empty.setMessage("boom");
        empty.setValidationErrors(Map.of("a", "b"));
        assertEquals(now, empty.getTimestamp());
        assertEquals(500, empty.getStatus());
        assertEquals("Internal Server Error", empty.getError());
        assertEquals("boom", empty.getMessage());
        assertEquals(Map.of("a", "b"), empty.getValidationErrors());
    }
}