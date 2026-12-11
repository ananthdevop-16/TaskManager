package com.TaskManagement.TaskManager.Model;

import com.TaskManagement.TaskManager.Exceptions.InvalidTaskPriorityException;

import java.util.Locale;

public enum TaskPriority {
    LOW,
    MEDIUM,
    HIGH;

    public static TaskPriority fromString(String value) {
        if (value == null || value.isBlank()) {
            throw new InvalidTaskPriorityException(
                    "Priority must not be empty. Allowed values: LOW, MEDIUM, HIGH");
        }
        try {
            return TaskPriority.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new InvalidTaskPriorityException(
                    "Invalid priority '" + value + "'. Allowed values: LOW, MEDIUM, HIGH");
        }
    }
}