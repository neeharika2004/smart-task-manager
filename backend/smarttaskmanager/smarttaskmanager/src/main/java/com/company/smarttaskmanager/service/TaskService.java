package com.company.smarttaskmanager.service;

import com.company.smarttaskmanager.requestDto.TaskRequest;
import com.company.smarttaskmanager.responseDto.TaskResponse;
import com.company.smarttaskmanager.model.*;
import com.company.smarttaskmanager.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public TaskService(TaskRepository taskRepository,
                       ProjectRepository projectRepository,
                       UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
    }

    public TaskResponse createTask(TaskRequest dto) {
        checkCurrentUserRole("ADMIN", "MANAGER");

        Task task = new Task();
        task.setTitle(dto.getTitle());
        task.setDescription(dto.getDescription());
        task.setStatus(dto.getStatus());
        task.setDueDate(dto.getDueDate());

        Project project = projectRepository.findById(dto.getProjectId())
                .orElseThrow(() -> new RuntimeException("Project not found"));
        task.setProject(project);

        if (dto.getAssignedToId() != null) {
            User assignedTo = userRepository.findById(dto.getAssignedToId())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            task.setAssignedTo(assignedTo);
        }

        Task saved = taskRepository.save(task);
        return toResponseDto(saved);
    }

    public List<TaskResponse> getAllTasks() {
        checkCurrentUserRole("ADMIN", "MANAGER");

        return taskRepository.findAll().stream()
                .map(this::toResponseDto)
                .collect(Collectors.toList());
    }

    public List<TaskResponse> getTasksForUser(Long userId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();

        User currentUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        boolean isAdminOrManager = auth.getAuthorities().stream()
                .anyMatch(r -> r.getAuthority().equals("ROLE_ADMIN") || r.getAuthority().equals("ROLE_MANAGER"));

        if (!isAdminOrManager && !currentUser.getId().equals(userId)) {
            throw new AccessDeniedException("You do not have permission to view these tasks");
        }
        return taskRepository.findByAssignedToId(userId).stream()
                .map(this::toResponseDto)
                .toList();
    }

    @Transactional
    public TaskResponse updateTaskStatus(Long taskId, String status) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Task task = taskRepository.findById(taskId).orElseThrow(() -> new RuntimeException("Task not found with id " + taskId));

        boolean isManager = auth.getAuthorities().stream()
                .anyMatch(r -> r.getAuthority().equals("ROLE_MANAGER"));

        boolean isAssignedUser = task.getAssignedTo() != null && task.getAssignedTo().getId().equals(currentUser.getId());

        if (!(isManager || isAssignedUser)) {
            throw new AccessDeniedException("You are not allowed to update this task");
        }

        task.setStatus(status);

        Task updatedTask = taskRepository.save(task);

        return toResponseDto(updatedTask);
    }

    @Transactional
    public void deleteTask(Long taskId) {
        checkCurrentUserRole("ADMIN");

        if (!taskRepository.existsById(taskId)) {
            throw new RuntimeException("Task not found with id " + taskId);
        }
        taskRepository.deleteById(taskId);
    }

    private void checkCurrentUserRole(String... allowedRoles) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        boolean allowed = auth.getAuthorities().stream()
                .anyMatch(role -> {
                    for (String allowedRole : allowedRoles) {
                        if (role.getAuthority().equals("ROLE_" + allowedRole)) {
                            return true;
                        }
                    }
                    return false;
                });

        if(!allowed) {
            throw new AccessDeniedException("You do not have permission to perform this action");
        }
    }

    public TaskResponse toResponseDto(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getDueDate(),
                task.getAssignedTo() != null ? task.getAssignedTo().getUsername() : null,
                task.getProject() != null ? task.getProject().getName() : null
        );
    }
}
