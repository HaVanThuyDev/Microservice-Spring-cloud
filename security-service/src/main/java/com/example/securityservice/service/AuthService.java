package com.example.securityservice.service;

import com.example.securityservice.entity.User;

public interface AuthService {

    User register(User user);

    String login(String username, String password, String existingToken);

    String refreshToken(String oldToken);

    boolean validateToken(String token);
}
