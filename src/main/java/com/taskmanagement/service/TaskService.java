
package com.taskmanagement.service;

import com.taskmanagement.dto.TaskRequest;
import com.taskmanagement.dto.TaskResponse;
import com.taskmanagement.entity.Task;
import com.taskmanagement.entity.User;
import com.taskmanagement.repository.TaskRepository;
import com.taskmanagement.repository.UserRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    // Constructor injection
    public TaskService(
            TaskRepository taskRepository,
            UserRepository userRepository
    ) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    // Get all tasks of the logged-in user
    public List<TaskResponse> getAllTasks(String email) {

        User user = getUserByEmail(email);

        List<Task> tasks = taskRepository.findByUser_RecordId(
                user.getRecordId()
        );

        return tasks.stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Create a new task
    public TaskResponse createTask(String email, TaskRequest request) {

        User user = getUserByEmail(email);

        Task task = new Task();

        task.setUser(user);
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setPriority(request.getPriority());
        task.setStatus(request.getStatus());
        task.setDueDate(request.getDueDate());

        Task savedTask = taskRepository.save(task);

        return mapToResponse(savedTask);
    }

    // Update an existing task
    public TaskResponse updateTask(
            Long taskId,
            String email,
            TaskRequest request
    ) {

        User user = getUserByEmail(email);

        Task existingTask = taskRepository.findById(taskId)
                .orElseThrow(() ->
                        new RuntimeException("Task not found"));

        // Check task ownership
        if (!existingTask.getUser().getRecordId()
                .equals(user.getRecordId())) {

            throw new RuntimeException(
                    "You cannot update this task"
            );
        }

        // Update task fields
        existingTask.setTitle(request.getTitle());
        existingTask.setDescription(request.getDescription());
        existingTask.setPriority(request.getPriority());
        existingTask.setStatus(request.getStatus());
        existingTask.setDueDate(request.getDueDate());

        Task updatedTask = taskRepository.save(existingTask);

        return mapToResponse(updatedTask);
    }

    // Delete a task
    public void deleteTask(Long taskId, String email) {

        User user = getUserByEmail(email);

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() ->
                        new RuntimeException("Task not found"));

        // Check task ownership
        if (!task.getUser().getRecordId()
                .equals(user.getRecordId())) {

            throw new RuntimeException(
                    "You cannot delete this task"
            );
        }

        taskRepository.delete(task);
    }

    // Find user using email
    private User getUserByEmail(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));
    }

    // Convert Task Entity into TaskResponse DTO
    private TaskResponse mapToResponse(Task task) {

        TaskResponse response = new TaskResponse();

        response.setId(task.getRecordId());
        response.setTitle(task.getTitle());
        response.setDescription(task.getDescription());
        response.setPriority(task.getPriority());
        response.setStatus(task.getStatus());
        response.setDueDate(task.getDueDate());
        response.setCreatedAt(task.getCreatedAt());
        response.setUpdatedAt(task.getUpdatedAt());

        return response;
    }
}
