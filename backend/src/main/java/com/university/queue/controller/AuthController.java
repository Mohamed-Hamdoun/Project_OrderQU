package com.university.queue.controller;

import com.university.queue.dto.AdminResponse;
import com.university.queue.dto.LoginRequest;
import com.university.queue.dto.LoginResponse;
import com.university.queue.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public AdminResponse me(Authentication authentication) {
        return authService.currentAdmin(authentication.getName());
    }
}
