package com.company.smarttaskmanager.responseDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    private Long id;
    private String username;
    private String email;   // Keep nullable if no email in User entity
    private List<String> roles;  // List with one role string
}
