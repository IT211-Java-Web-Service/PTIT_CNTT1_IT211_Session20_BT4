package com.rk.bt4.controller;

import com.rk.bt4.dto.AuthRequest;
import com.rk.bt4.dto.AuthResponse;
import com.rk.bt4.dto.RefreshRequest;
import com.rk.bt4.model.Student;
import com.rk.bt4.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/elearning/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {
        AuthResponse resp = authService.login(request.getEmail(), request.getPassword());
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@RequestBody RefreshRequest request) {
        AuthResponse resp = authService.refreshAccessToken(request.getRefreshToken());
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof Student) {
            Student student = (Student) auth.getPrincipal();
            authService.logout(student);
        }
        SecurityContextHolder.clearContext();
        return ResponseEntity.ok().build();
    }
}

