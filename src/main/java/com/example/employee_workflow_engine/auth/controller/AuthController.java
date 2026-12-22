package com.example.employee_workflow_engine.auth.controller;

import com.example.employee_workflow_engine.auth.dto.LoginRequest;
import com.example.employee_workflow_engine.auth.dto.LoginResponse;
import com.example.employee_workflow_engine.auth.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public LoginResponse login(
            @Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}