package com.TaskManagement.TaskManager.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Used only by PATCH /api/tasks/{id}/status
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TaskStatusUpdateDTO {

    @NotBlank(message = "Status is required")
    @Pattern(regexp = "PENDING|IN_PROGRESS|COMPLETED",
            flags = Pattern.Flag.CASE_INSENSITIVE,
            message = "Status must be one of: PENDING, IN_PROGRESS, COMPLETED")
    private String status;

}