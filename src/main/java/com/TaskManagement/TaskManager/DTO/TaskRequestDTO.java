package com.TaskManagement.TaskManager.DTO;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

// Data the client sends when CREATING a task
public class TaskRequestDTO {

    @NotBlank(message = "Title is required")
    @Size(min = 3, max = 100, message = "Title must be between 3 and 100 characters")
    private String title;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;

    @NotBlank(message = "Status is required")
    @Pattern(regexp = "PENDING|IN_PROGRESS|COMPLETED",
            flags = Pattern.Flag.CASE_INSENSITIVE,
            message = "Status must be one of: PENDING, IN_PROGRESS, COMPLETED")
    private String status;

    @NotBlank(message = "Priority is required")
    @Pattern(regexp = "LOW|MEDIUM|HIGH",
            flags = Pattern.Flag.CASE_INSENSITIVE,
            message = "Priority must be one of: LOW, MEDIUM, HIGH")
    private String priority;

    @NotNull(message = "Due date is required (format: dd-MM-yyyy)")
    @JsonFormat(pattern = "dd-MM-yyyy")
    @FutureOrPresent(message = "Due date must be a today or future date")
    private LocalDate dueDate;

    @NotNull(message = "User id is required")
    @Positive(message = "User id must be a positive number")
    private Integer userId;

    public TaskRequestDTO() {
    }

    public TaskRequestDTO(String title, String description, String status,
                          String priority, LocalDate dueDate, Integer userId) {
        this.title = title;
        this.description = description;
        this.status = status;
        this.priority = priority;
        this.dueDate = dueDate;
        this.userId = userId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }
}