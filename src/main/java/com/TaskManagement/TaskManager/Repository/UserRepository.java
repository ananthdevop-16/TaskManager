package com.TaskManagement.TaskManager.Repository;

import com.TaskManagement.TaskManager.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

    // true if a user with this email already exists
    boolean existsByEmail(String email);
}