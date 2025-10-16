package com.example.securityservice.controller;

import com.example.securityservice.entity.User;
import com.example.securityservice.service.AuthService;
import com.example.securityservice.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    public AuthController(AuthService authService, UserService userService) {
        this.authService = authService;
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<User> register(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");
        String email = request.get("email");
        Set<String> roles = new HashSet<>(Collections.singletonList("USER"));
        User newUser = new User();
        newUser.setUsername(username);
        newUser.setPassword(password);
        newUser.setEmail(email);
        newUser.setRoles(userService.convertRoles(roles));
        User saved = authService.register(newUser);
        return ResponseEntity.ok(saved);
    }
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");
        String existingToken = request.get("token");
        String newToken = authService.login(username, password, existingToken);
        Map<String, Object> response = new HashMap<>();
        response.put("username", username);
        response.put("token", newToken);
        response.put("message", "Login successful");
        return ResponseEntity.ok(response);
    }
}
