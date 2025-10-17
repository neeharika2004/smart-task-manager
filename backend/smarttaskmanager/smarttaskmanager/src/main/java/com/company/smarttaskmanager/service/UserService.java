package com.company.smarttaskmanager.service;

import com.company.smarttaskmanager.model.User;
import com.company.smarttaskmanager.repository.UserRepository;
import com.company.smarttaskmanager.responseDto.UserResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Admin only: Get all users
    public List<UserResponse> getAllUsers() {
        checkCurrentUserRole("ADMIN");

        return userRepository.findAll().stream()
                .map(this::toResponseDto)
                .toList();
    }

    // Admin only: Promote user to MANAGER by changing role String
    public UserResponse updateUserRoleToManager(Long userId) {
        checkCurrentUserRole("ADMIN");

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setRole("ROLE_MANAGER");
        userRepository.save(user);

        return toResponseDto(user);
    }

    // Helper to convert User to UserResponse DTO
    private UserResponse toResponseDto(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                // No email field in User, so passing null
                null,
                List.of(user.getRole()) // single role string as list
        );
    }

    // Check if authenticated user has one of the allowed roles
    private void checkCurrentUserRole(String... allowedRoles) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        boolean allowed = auth.getAuthorities().stream()
                .anyMatch(grantedAuthority -> {
                    for (String allowedRole : allowedRoles) {
                        if (grantedAuthority.getAuthority().equals("ROLE_" + allowedRole)) {
                            return true;
                        }
                    }
                    return false;
                });

        if (!allowed) {
            throw new AccessDeniedException("You do not have permission to perform this action.");
        }
    }
}
