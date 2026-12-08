package com.TaskManagement.TaskManager.Repository;


import com.TaskManagement.TaskManager.Model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Integer> {

    List<Task> findByStatus(String status);

    List<Task> findByPriority(String priority);

    List<Task> findByUser_UserId(Integer userId);

    // Overdue = dueDate is before the given date AND status is not the given status
    List<Task> findByDueDateBeforeAndStatusNot(LocalDate date, String status);

    List<Task> findByTitleContainingIgnoreCase(String title);
}