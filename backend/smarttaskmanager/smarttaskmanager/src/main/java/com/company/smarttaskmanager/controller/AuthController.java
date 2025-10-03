package com.company.smarttaskmanager.controller;

import com.company.smarttaskmanager.requestDto.LoginRequest;
import com.company.smarttaskmanager.requestDto.RegisterRequest;
import com.company.smarttaskmanager.responseDto.AuthResponse;
import com.company.smarttaskmanager.service.AuthService;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "http://localhost:5173") // adjust if your frontend origin is different
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public AuthResponse register(@RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
