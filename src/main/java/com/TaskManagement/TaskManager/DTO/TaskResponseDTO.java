package com.TaskManagement.TaskManager.DTO;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

// Data sent back to the client for a task.
// Only userId and username of the owner are included (not the whole User, no password).
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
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


}
