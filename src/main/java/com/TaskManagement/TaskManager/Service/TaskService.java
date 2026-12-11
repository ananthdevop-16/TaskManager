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

import com.TaskManagement.TaskManager.Model.TaskPriority;
import com.TaskManagement.TaskManager.Model.TaskStatus;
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
    /**
     * Creates a new task and assigns it to an existing user.
     *
     * @param request the task details provided for creation
     * @return TaskResponseDTO containing the newly created task details
     * @throws UserNotFoundException if the specified user does not exist
     */
    public TaskResponseDTO createTask(TaskRequestDTO request) {
        // Check the task owner must exist or not
        User user = findUserById(request.getUserId());

        Task task = new Task();
        task.setTitle(request.getTitle().trim());
        task.setDescription(request.getDescription());
        task.setStatus(TaskStatus.fromString(request.getStatus()));
        task.setPriority(TaskPriority.fromString(request.getPriority()));
        task.setDueDate(request.getDueDate());
        task.setUser(user);

        Task savedTask = taskRepository.save(task);
        return toResponseDTO(savedTask);
    }

    // To Update a Task
    /**
     * Updates the details of an existing task.
     *
     * @param taskId the ID of the task to be updated
     * @param request the updated task details
     * @return TaskResponseDTO containing the updated task details
     * @throws TaskNotFoundException if no task exists with the given ID
     */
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
            changeStatus(task, TaskStatus.fromString(request.getStatus()));
        }
        if (request.getPriority() != null) {
            task.setPriority(TaskPriority.fromString(request.getPriority()));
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

        TaskStatus taskStatus = TaskStatus.fromString(status);
        return toResponseList(taskRepository.findByStatus(taskStatus));

    }


    // Get Overdue Tasks: dueDate is before today AND status is not COMPLETED
    public List<TaskResponseDTO> getOverdueTasks() {
        List<Task> tasks = taskRepository
                .findByDueDateBeforeAndStatusNot(LocalDate.now(), TaskStatus.fromString("COMPLETED"));
        return toResponseList(tasks);
    }

    // Update Task Status
    public TaskResponseDTO updateTaskStatus(Integer taskId, TaskStatusUpdateDTO request) {
        Task task = findTaskById(taskId);
        changeStatus(task, TaskStatus.fromString(request.getStatus()));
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

        TaskPriority taskPriority = TaskPriority.fromString(priority);
        return toResponseList(taskRepository.findByPriority(taskPriority));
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
    private void changeStatus(Task task, TaskStatus newStatus) {
        if (task.getStatus() == TaskStatus.COMPLETED && newStatus != TaskStatus.COMPLETED) {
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
                task.getStatus().name(),
                task.getPriority().name(),
                task.getDueDate(),
                task.getUser().getUserId(),
                task.getUser().getUsername());
    }
}
