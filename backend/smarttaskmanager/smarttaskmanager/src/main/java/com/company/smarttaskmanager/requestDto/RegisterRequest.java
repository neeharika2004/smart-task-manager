package com.company.smarttaskmanager.requestDto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RegisterRequest {
    private String username;
    private String password;
    private String role; // optional; e.g. "USER", "ADMIN" (we convert to ROLE_ prefix)
}
