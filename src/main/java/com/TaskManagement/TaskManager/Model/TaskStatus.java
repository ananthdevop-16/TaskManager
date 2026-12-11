package com.TaskManagement.TaskManager.Model;

import com.TaskManagement.TaskManager.Exceptions.InvalidTaskStatusException;

import java.util.Locale;

public enum TaskStatus {
    PENDING,
    IN_PROGRESS,
    COMPLETED;

    // Converts text like "pending" or "IN_PROGRESS" into the enum value.
    // Throws our custom exception if the text is not a valid status.
    public static TaskStatus fromString(String value) {
        if (value == null || value.isBlank()) {
            throw new InvalidTaskStatusException(
                    "Status must not be empty. Allowed values: PENDING, IN_PROGRESS, COMPLETED");
        }
        try {
            return TaskStatus.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new InvalidTaskStatusException(
                    "Invalid status '" + value + "'. Allowed values: PENDING, IN_PROGRESS, COMPLETED");
        }
    }
}
