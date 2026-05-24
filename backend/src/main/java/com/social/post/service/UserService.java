package com.social.post.service;

import com.social.post.dto.LoginRequest;
import com.social.post.dto.RegisterRequest;
import com.social.post.entity.User;

import java.util.List;
import java.util.Map;

public interface UserService {
    Map<String, Object> login(LoginRequest request);
    Map<String, Object> register(RegisterRequest request);
    User getUserById(Long id);
    User getUserByUsername(String username);
    User updateUser(User user);
    Map<String, Object> getCurrentUserInfo(Long userId);
    User updateAvatar(Long userId, String avatarUrl);
    boolean isAdmin(Long userId);
    String getUserRole(Long userId);
    User banUser(Long adminId, Long userId);
    User unbanUser(Long adminId, Long userId);
    List<User> getAllUsers();
}
