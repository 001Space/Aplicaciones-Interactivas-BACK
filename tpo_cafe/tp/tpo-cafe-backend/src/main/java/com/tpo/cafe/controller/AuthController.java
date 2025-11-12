package com.tpo.cafe.controller;

import com.tpo.cafe.dto.*;
import com.tpo.cafe.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest req) {
        return ResponseEntity.ok(authService.register(req));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest req) {
        return ResponseEntity.ok(authService.authenticate(req));
    }

    @GetMapping("/whoami")
    public ResponseEntity<?> whoami(java.security.Principal p) {
        var auth = org.springframework.security.core.context.SecurityContextHolder
            .getContext().getAuthentication();
        var body = java.util.Map.of(
            "username", p != null ? p.getName() : null,
            "authorities", auth != null ? auth.getAuthorities() : java.util.List.of()
        );
        return ResponseEntity.ok(body);
    }
}
