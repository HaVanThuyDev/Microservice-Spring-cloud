package com.example.securityservice.service.Impl;

import com.example.securityservice.entity.User;
import com.example.securityservice.repository.UserRepository;
import com.example.securityservice.security.JwtService;
import com.example.securityservice.service.AuthService;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@Transactional
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Override
    public User register(User user) {
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new IllegalArgumentException("Username existed: " + user.getUsername());
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("Email existed: " + user.getEmail());
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    @Override
    public String login(String username, String password, String existingToken) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BadCredentialsException("Incorrect username or password"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BadCredentialsException("Incorrect username or password");
        }

        // Nếu chưa có token → login lần đầu
        if (!StringUtils.hasText(existingToken)) {
            log.info("First login successful for user: {}", username);
            return jwtService.generateToken(user);
        }

        // Nếu có token → kiểm tra token
        if (jwtService.validateToken(existingToken)) {
            String usernameFromToken = jwtService.extractUsername(existingToken);
            if (username.equals(usernameFromToken)) {
                log.info("Second login successful for user: {}", username);
                return existingToken; // có thể trả lại token cũ
            } else {
                throw new BadCredentialsException("Token does not belong to the user");
            }
        } else {
            throw new BadCredentialsException("Invalid or expired token provided for login");
        }
    }

    @Override
    public String refreshToken(String oldToken) {
        if (!jwtService.validateToken(oldToken)) {
            throw new BadCredentialsException("Invalid or expired token");
        }
        String username = jwtService.extractUsername(oldToken);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + username));
        return jwtService.generateToken(user);
    }

    @Override
    public boolean validateToken(String token) {
        return jwtService.validateToken(token);
    }
}
