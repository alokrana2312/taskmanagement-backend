package com.taskmanagement.controller;


import com.taskmanagement.dto.TaskRequest;
import com.taskmanagement.dto.TaskResponse;
import com.taskmanagement.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private  final TaskService taskService;

    //constructor injection
    public TaskController(TaskService taskService){
        this.taskService = taskService;
    }
    // ==========================================
    // Get all tasks of logged-in user
    // ==========================================
    @GetMapping
    public ResponseEntity<List<TaskResponse>> getAllTasks(
            Authentication authentication
    ){
        String email = authentication.getName();

        List<TaskResponse> tasks = taskService.getAllTasks(email);

        return ResponseEntity.ok(tasks);
    }
    // ==========================================
    // Create a new task
    // ==========================================
    @PostMapping
    public ResponseEntity<TaskResponse> createTask(
            @Valid @RequestBody TaskRequest request,
            Authentication authentication
            ){
        String email = authentication.getName();
        TaskResponse response = taskService.createTask(email,request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
    // ==========================================
    // Update an existing task
    // ==========================================
    @PutMapping("/{taskId}")
    public ResponseEntity<TaskResponse> updateTask(
            @PathVariable Long taskId,
            @Valid @RequestBody TaskRequest request,
            Authentication authentication
    ){
        String email = authentication.getName();
        TaskResponse response = taskService.updateTask(taskId,email,request);

        return ResponseEntity.ok(response);
    }
    // ==========================================
    // Delete an existing task
    // ==========================================
    @DeleteMapping("/{taskId}")
    public ResponseEntity<Map<String,String>> deleteTask(
            @PathVariable Long taskId,
            Authentication authentication
    ){
        String email = authentication.getName();
        taskService.deleteTask(taskId,email);

        return ResponseEntity.ok(
                Map.of("message", "Task deleted successfully")
        );
    }

}
