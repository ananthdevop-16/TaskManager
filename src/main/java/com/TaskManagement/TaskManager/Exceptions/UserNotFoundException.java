package com.TaskManagement.TaskManager.Exceptions;


public class UserNotFoundException extends RuntimeException {

    public UserNotFoundException(Integer userId) {
        super("User not found with id: " + userId);
    }
}
