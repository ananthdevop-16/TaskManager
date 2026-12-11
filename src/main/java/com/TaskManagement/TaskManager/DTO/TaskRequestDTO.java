package com.TaskManagement.TaskManager.DTO;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

// Data the client sends when CREATING a task
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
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


}