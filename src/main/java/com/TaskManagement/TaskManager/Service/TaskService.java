package com.TaskManagement.TaskManager.Service;

import com.TaskManagement.TaskManager.DTO.TaskRequestDTO;
import com.TaskManagement.TaskManager.DTO.TaskResponseDTO;
import com.TaskManagement.TaskManager.DTO.TaskUpdateDTO;
import com.TaskManagement.TaskManager.DTO.TaskStatusUpdateDTO;
import com.TaskManagement.TaskManager.Exceptions.InvalidTaskPriorityException;
import com.TaskManagement.TaskManager.Model.Task;
import com.TaskManagement.TaskManager.Exceptions.UserNotFoundException;
import com.TaskManagement.TaskManager.Exceptions.InvalidTaskStatusException;
import com.TaskManagement.TaskManager.Exceptions.TaskNotFoundException;

import com.TaskManagement.TaskManager.Model.User;
import com.TaskManagement.TaskManager.Repository.TaskRepository;
import com.TaskManagement.TaskManager.Repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public TaskService(TaskRepository taskRepository, UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    // To Get All Tasks
    public List<TaskResponseDTO> getAllTasks() {
        return toResponseList(taskRepository.findAll());
    }

    // To Get Task By ID
    public TaskResponseDTO getTaskById(Integer taskId) {
        return toResponseDTO(findTaskById(taskId));
    }

    // To Add a Task
    public TaskResponseDTO createTask(TaskRequestDTO request) {
        // Check the task owner must exist or not
        User user = findUserById(request.getUserId());

        Task task = new Task();
        task.setTitle(request.getTitle().trim());
        task.setDescription(request.getDescription());
        task.setStatus(request.getStatus());
        task.setPriority(request.getPriority());
        task.setDueDate(request.getDueDate());
        task.setUser(user);

        Task savedTask = taskRepository.save(task);
        return toResponseDTO(savedTask);
    }
    // To Update a Task
    public TaskResponseDTO updateTask(Integer taskId, TaskUpdateDTO request) {
        Task task = findTaskById(taskId);

        if (request.getTitle() != null) {
            task.setTitle(request.getTitle().trim());
        }
        // To clear a description, the client can send an empty string ""
        if (request.getDescription() != null) {
            task.setDescription(request.getDescription());
        }
        if (request.getStatus() != null) {
            changeStatus(task, request.getStatus());
        }
        if (request.getPriority() != null) {
            task.setPriority(request.getPriority());
        }
        if (request.getDueDate() != null) {
            task.setDueDate(request.getDueDate());
        }
        if (request.getUserId() != null) {
            task.setUser(findUserById(request.getUserId()));
        }

        Task updatedTask = taskRepository.save(task);
        return toResponseDTO(updatedTask);
    }

    //  Delete Task
    public void deleteTask(Integer taskId) {
        Task task = findTaskById(taskId);
        taskRepository.delete(task);
    }

    //Get Tasks By Status
    public List<TaskResponseDTO> getTasksByStatus(String status) {

        if(!checkValidStatus(status)){
            throw new InvalidTaskStatusException("Invalid status '" + status + "'. Allowed values: PENDING, IN_PROGRESS, COMPLETED");
        }

        return toResponseList(taskRepository.findByStatus(status));
    }

    private boolean checkValidStatus(String status) {
        if(status==null || status.isBlank()){
            throw new InvalidTaskStatusException("Status must not be empty. Allowed values: PENDING, IN_PROGRESS, COMPLETED");
        }

        status=status.trim().toUpperCase();

        return status.equals("PENDING") || status.equals("IN_PROGRESS") || status.equals("COMPLETED");
    }

    // Get Overdue Tasks: dueDate is before today AND status is not COMPLETED
    public List<TaskResponseDTO> getOverdueTasks() {
        List<Task> tasks = taskRepository
                .findByDueDateBeforeAndStatusNot(LocalDate.now(), "COMPLETED");
        return toResponseList(tasks);
    }

    // Update Task Status
    public TaskResponseDTO updateTaskStatus(Integer taskId, TaskStatusUpdateDTO request) {
        Task task = findTaskById(taskId);
        changeStatus(task, request.getStatus());
        Task updatedTask = taskRepository.save(task);
        return toResponseDTO(updatedTask);
    }

    //To Get Tasks By User ID
    public List<TaskResponseDTO> getTasksByUserId(Integer userId) {

        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException(userId);
        }
        return toResponseList(taskRepository.findByUser_UserId(userId));
    }

    // Get Tasks By Priority
    public List<TaskResponseDTO> getTasksByPriority(String priority) {

        if(!checkValidPriority(priority)){
            throw new InvalidTaskPriorityException("Invalid priority '" + priority + "'. Allowed values: LOW, MEDIUM, HIGH");
        }

        return toResponseList(taskRepository.findByPriority(priority));
    }

    private boolean checkValidPriority(String priority) {
        if(priority==null || priority.isBlank()){
            throw new InvalidTaskPriorityException("Priority must not be empty. Allowed values: LOW, MEDIUM, HIGH");
        }

        priority=priority.trim().toUpperCase();

        return priority.equals("LOW") || priority.equals("MEDIUM") || priority.equals("HIGH");
    }

    // To Search Tasks By Title
    public List<TaskResponseDTO> searchTasksByTitle(String title) {
        return toResponseList(taskRepository.findByTitleContainingIgnoreCase(title.trim()));
    }


    private Task findTaskById(Integer taskId) {
        return taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException(taskId));
    }

    private User findUserById(Integer userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
    }


    //A COMPLETED task cannot be re-opened.
    private void changeStatus(Task task, String newStatus) {
        if (task.getStatus().equals("COMPLETED") && !(newStatus.equals("COMPLETED"))) {
            throw new InvalidTaskStatusException(
                    "A COMPLETED task cannot be changed back to " + newStatus);
        }
        task.setStatus(newStatus);
    }

    private List<TaskResponseDTO> toResponseList(List<Task> tasks) {
        return tasks.stream().map(this::toResponseDTO).toList();
    }

    // Entity -> Response DTO.
    // Only userId and username of the owner are copied.
    private TaskResponseDTO toResponseDTO(Task task) {
        return new TaskResponseDTO(
                task.getTaskId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getPriority(),
                task.getDueDate(),
                task.getUser().getUserId(),
                task.getUser().getUsername());
    }
}
