package com.auth.backend.service;

import com.auth.backend.dto.*;
import com.auth.backend.model.User;
import com.auth.backend.repository.UserRepository;
import com.auth.backend.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final WebClient.Builder webClientBuilder;
    
    @Value("${google.client.id}")
    private String googleClientId;
    
    @Value("${google.client.secret}")
    private String googleClientSecret;
    
    @Value("${google.redirect.uri}")
    private String googleRedirectUri;
    
    @Transactional
    public AuthResponse signUp(SignUpRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("User already exists");
        }
        
        User user = new User();
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        
        user = userRepository.save(user);
        
        String token = jwtUtil.generateToken(user.getId(), user.getEmail());
        
        UserResponse userResponse = new UserResponse(
            user.getId(),
            user.getEmail(),
            user.getName(),
            user.getPicture(),
            user.getCreatedAt()
        );
        
        return new AuthResponse(token, userResponse);
    }
    
    public AuthResponse signIn(SignInRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));
        
        if (user.getPasswordHash() == null) {
            throw new RuntimeException("Please sign in with Google");
        }
        
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new RuntimeException("Invalid credentials");
        }
        
        String token = jwtUtil.generateToken(user.getId(), user.getEmail());
        
        UserResponse userResponse = new UserResponse(
            user.getId(),
            user.getEmail(),
            user.getName(),
            user.getPicture(),
            user.getCreatedAt()
        );
        
        return new AuthResponse(token, userResponse);
    }
    
    public String getGoogleAuthUrl() {
        return "https://accounts.google.com/o/oauth2/v2/auth" +
                "?client_id=" + googleClientId +
                "&redirect_uri=" + googleRedirectUri +
                "&response_type=code" +
                "&scope=openid email profile" +
                "&access_type=offline" +
                "&prompt=consent";
    }
    
    @Transactional
    public String handleGoogleCallback(String code) {
        try {
            // Exchange code for token
            Map<String, Object> tokenRequest = Map.of(
                "code", code,
                "client_id", googleClientId,
                "client_secret", googleClientSecret,
                "redirect_uri", googleRedirectUri,
                "grant_type", "authorization_code"
            );
            
            Map tokenResponse = webClientBuilder.build()
                    .post()
                    .uri("https://oauth2.googleapis.com/token")
                    .bodyValue(tokenRequest)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
            
            String accessToken = (String) tokenResponse.get("access_token");
            
            // Get user info
            Map userInfo = webClientBuilder.build()
                    .get()
                    .uri("https://www.googleapis.com/oauth2/v2/userinfo")
                    .header("Authorization", "Bearer " + accessToken)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
            
            String googleId = (String) userInfo.get("id");
            String email = (String) userInfo.get("email");
            String name = (String) userInfo.get("name");
            String picture = (String) userInfo.get("picture");
            
            // Find or create user
            User user = userRepository.findByGoogleId(googleId)
                    .orElseGet(() -> {
                        User newUser = userRepository.findByEmail(email)
                                .orElse(new User());
                        newUser.setEmail(email);
                        newUser.setGoogleId(googleId);
                        newUser.setName(name);
                        newUser.setPicture(picture);
                        return userRepository.save(newUser);
                    });
            
            return jwtUtil.generateToken(user.getId(), user.getEmail());
        } catch (Exception e) {
            throw new RuntimeException("OAuth failed: " + e.getMessage());
        }
    }
    
    public UserResponse getCurrentUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return new UserResponse(
            user.getId(),
            user.getEmail(),
            user.getName(),
            user.getPicture(),
            user.getCreatedAt()
        );
    }
}
