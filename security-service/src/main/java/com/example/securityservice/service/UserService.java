package com.example.securityservice.service;

import com.example.securityservice.dto.UserDto;
import com.example.securityservice.entity.Role;
import com.example.securityservice.entity.User;
import java.util.List;
import java.util.Set;

public interface UserService {

    UserDto createUser(User user);
    List<User> getAllUsers();
    User getUserById(Long id);
    User getUserByUsername(String username);
    User getUserByEmail(String email);
    User updateUser(Long id, User updatedUser);
    void deleteUser(Long id);
    void changePassword(Long id, String oldPassword, String newPassword);
    void resetPassword(String email);
    User addRolesToUser(Long userId, Set<String> roles);
    User removeRolesFromUser(Long userId, Set<String> roles);
    Set<Role> convertRoles(Set<String> roles);
    List<User> getUsersByRole(Role role);
}
