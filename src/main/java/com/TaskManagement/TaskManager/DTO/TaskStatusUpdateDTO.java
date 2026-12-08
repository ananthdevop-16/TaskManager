package com.TaskManagement.TaskManager.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

// Used only by PATCH /api/tasks/{id}/status
public class TaskStatusUpdateDTO {

    @NotBlank(message = "Status is required")
    @Pattern(regexp = "PENDING|IN_PROGRESS|COMPLETED",
            flags = Pattern.Flag.CASE_INSENSITIVE,
            message = "Status must be one of: PENDING, IN_PROGRESS, COMPLETED")
    private String status;

    public TaskStatusUpdateDTO() {
    }

    public TaskStatusUpdateDTO(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}