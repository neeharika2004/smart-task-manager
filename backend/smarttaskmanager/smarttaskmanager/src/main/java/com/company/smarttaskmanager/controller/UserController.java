package com.company.smarttaskmanager.controller;

import com.company.smarttaskmanager.responseDto.UserResponse;
import com.company.smarttaskmanager.service.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:5173")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Get all users (Admin only)
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public List<UserResponse> getAllUsers() {
        return userService.getAllUsers();
    }

    // Promote user to manager (Admin only)
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{userId}/role")
    public UserResponse promoteToManager(@PathVariable Long userId) {
        return userService.updateUserRoleToManager(userId);
    }
}

