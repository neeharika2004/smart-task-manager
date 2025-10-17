package com.company.smarttaskmanager.controller;

import com.company.smarttaskmanager.requestDto.TaskRequest;
import com.company.smarttaskmanager.responseDto.ProjectResponse;
import com.company.smarttaskmanager.responseDto.TaskResponse;
import com.company.smarttaskmanager.responseDto.TaskStatusUpdate;
import com.company.smarttaskmanager.service.ProjectService;
import com.company.smarttaskmanager.service.TaskService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@CrossOrigin(origins = "http://localhost:5173")
public class TaskController {

    private final ProjectService projectService;
    private final TaskService taskService;

    public TaskController(TaskService taskService,ProjectService projectService) {
        this.taskService = taskService;
        this.projectService=projectService;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @PostMapping
    public TaskResponse create(@RequestBody TaskRequest dto) {
        return taskService.createTask(dto);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @GetMapping
    public List<TaskResponse> getAll() {
        return taskService.getAllTasks();
    }

    @PreAuthorize("hasAnyRole('USER')")
    @GetMapping("/user/{userId}")
    public List<TaskResponse> getTasksByUser(@PathVariable Long userId) {
        return taskService.getTasksForUser(userId);
    }

    @PreAuthorize("hasAnyRole('MANAGER', 'USER') and @taskSecurity.isAssignedToUser(#taskId, authentication.name)")
    @PutMapping("/{taskId}/status")
    public TaskResponse updateTaskStatus(@PathVariable Long taskId, @RequestBody TaskStatusUpdate statusUpdate) {
        return taskService.updateTaskStatus(taskId, statusUpdate.getStatus());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public void deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
    }

//    @GetMapping("/project/{projectId}")
//    public List<TaskResponse> getTasksByProject(@PathVariable Long projectId) {
//        return taskService.getTasksByProjectId(projectId);
//    }

}
