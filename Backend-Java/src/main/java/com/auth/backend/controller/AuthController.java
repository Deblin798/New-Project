package com.auth.backend.controller;

import com.auth.backend.dto.*;
import com.auth.backend.service.AuthService;
import com.auth.backend.util.JwtUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    
    private final AuthService authService;
    private final JwtUtil jwtUtil;
    
    @Value("${frontend.url}")
    private String frontendUrl;
    
    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> signUp(@Valid @RequestBody SignUpRequest request) {
        try {
            AuthResponse response = authService.signUp(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @PostMapping("/signin")
    public ResponseEntity<AuthResponse> signIn(@Valid @RequestBody SignInRequest request) {
        try {
            AuthResponse response = authService.signIn(request);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }
    
    @GetMapping("/google")
    public ResponseEntity<GoogleAuthResponse> googleAuth() {
        String url = authService.getGoogleAuthUrl();
        return ResponseEntity.ok(new GoogleAuthResponse(url));
    }
    
    @GetMapping("/google/callback")
    public RedirectView googleCallback(@RequestParam(required = false) String code) {
        if (code == null) {
            return new RedirectView(frontendUrl + "/auth?error=no_code");
        }
        
        try {
            String token = authService.handleGoogleCallback(code);
            return new RedirectView(frontendUrl + "/?token=" + token);
        } catch (Exception e) {
            return new RedirectView(frontendUrl + "/auth?error=oauth_failed");
        }
    }
    
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(@RequestHeader("Authorization") String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
            
            String token = authHeader.substring(7);
            if (!jwtUtil.isTokenValid(token)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
            
            Long userId = jwtUtil.extractUserId(token);
            UserResponse user = authService.getCurrentUser(userId);
            
            // Return wrapped in user object to match Node.js/Python format
            return ResponseEntity.ok(Map.of("user", user));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }
}
