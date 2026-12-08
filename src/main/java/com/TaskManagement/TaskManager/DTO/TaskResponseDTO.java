package com.TaskManagement.TaskManager.DTO;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;

// Data sent back to the client for a task.
// Only userId and username of the owner are included (not the whole User, no password).
public class TaskResponseDTO {

    private Integer taskId;
    private String title;
    private String description;
    private String status;
    private String priority;

    @JsonFormat(pattern = "dd-MM-yyyy")
    private LocalDate dueDate;
    private Integer userId;
    private String username;

    public TaskResponseDTO() {
    }

    public TaskResponseDTO(Integer taskId, String title, String description, String status,
                           String priority, LocalDate dueDate, Integer userId, String username) {
        this.taskId = taskId;
        this.title = title;
        this.description = description;
        this.status = status;
        this.priority = priority;
        this.dueDate = dueDate;
        this.userId = userId;
        this.username = username;
    }

    public Integer getTaskId() {
        return taskId;
    }

    public void setTaskId(Integer taskId) {
        this.taskId = taskId;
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

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}
