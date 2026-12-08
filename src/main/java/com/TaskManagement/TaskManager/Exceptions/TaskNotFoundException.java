package com.TaskManagement.TaskManager.Exceptions;

public class TaskNotFoundException extends RuntimeException {

    public TaskNotFoundException(Integer taskId) {
        super("Task not found with id: " + taskId);
    }
}