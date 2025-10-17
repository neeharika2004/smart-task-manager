package com.company.smarttaskmanager.service;

import com.company.smarttaskmanager.model.Project;
import com.company.smarttaskmanager.model.User;
import com.company.smarttaskmanager.repository.ProjectRepository;
import com.company.smarttaskmanager.repository.UserRepository;
import com.company.smarttaskmanager.responseDto.ProjectResponse;
import com.company.smarttaskmanager.service.TaskService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ProjectService {
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final TaskService taskService;

    public ProjectService(ProjectRepository projectRepository, UserRepository userRepository, TaskService taskService) {
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.taskService = taskService;
    }

    public ProjectResponse createProject(Project project) {
        // Only Admin and Manager can create projects
        checkCurrentUserRole("ADMIN", "MANAGER");

        Project projectCreated = new Project();
        projectCreated.setName(project.getName());
        projectCreated.setDescription(project.getDescription());
        projectCreated.setStartDate(project.getStartDate());
        projectCreated.setEndDate(project.getEndDate());

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User creator = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        projectCreated.setCreatedBy(creator);

        projectRepository.save(projectCreated);
        return toResponseDto(projectCreated);
    }

    public ProjectResponse updateProject(Long id, Project project) {
        checkCurrentUserRole("ADMIN", "MANAGER");

        Project existing = projectRepository.findById(id).orElseThrow(() -> new RuntimeException("Project not found"));
        existing.setName(project.getName());
        existing.setDescription(project.getDescription());
        existing.setStartDate(project.getStartDate());
        existing.setEndDate(project.getEndDate());
        projectRepository.save(existing);
        return toResponseDto(existing);
    }

    public void deleteProject(Long id) {
        checkCurrentUserRole("ADMIN");
        projectRepository.deleteById(id);
    }

    public List<ProjectResponse> getAllProjects(){
        checkCurrentUserRole("ADMIN", "MANAGER");
        return projectRepository.findAll().stream()
                .map(this::toResponseDto)
                .toList();
    }

    public List<ProjectResponse> getProjectsForUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User currentUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        boolean isAdminOrManager = auth.getAuthorities().stream()
                .anyMatch(r -> r.getAuthority().equals("ROLE_ADMIN") || r.getAuthority().equals("ROLE_MANAGER"));

        if (isAdminOrManager) {
            return projectRepository.findAll().stream()
                    .map(this::toResponseDto)
                    .toList();
        }

        List<Project> projects = projectRepository.findDistinctByTasks_AssignedTo_Id(currentUser.getId());

        return projects.stream()
                .map(this::toResponseDto)
                .toList();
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

    public ProjectResponse toResponseDto(Project project){
        ProjectResponse response=new ProjectResponse();
        response.setId(project.getId());
        response.setName(project.getName());
        response.setDescription(project.getDescription());
        response.setStartDate(project.getStartDate());
        response.setEndDate(project.getEndDate());
        response.setCreatedByUsername(project.getCreatedBy().getUsername());
        if(project.getTasks()==null) response.setTasks(null);
        else response.setTasks(project.getTasks().stream().map(task -> taskService.toResponseDto(task)).toList());
        return response;
    }
}
