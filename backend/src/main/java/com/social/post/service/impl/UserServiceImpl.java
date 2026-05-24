package com.social.post.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.social.post.dto.LoginRequest;
import com.social.post.dto.RegisterRequest;
import com.social.post.entity.User;
import com.social.post.mapper.UserMapper;
import com.social.post.service.UserService;
import com.social.post.utils.JwtUtil;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public Map<String, Object> login(LoginRequest request) {
        User user = userMapper.selectOne(
            new QueryWrapper<User>().eq("username", request.getUsername())
        );

        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        if (!BCrypt.checkpw(request.getPassword(), user.getPassword()) && !request.getPassword().equals(user.getPassword())) {
            throw new RuntimeException("密码错误");
        }

        if (user.getStatus() == 0) {
            throw new RuntimeException("用户已被禁用");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getUsername());

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", user);
        return result;
    }

    @Override
    public Map<String, Object> register(RegisterRequest request) {
        User existUser = userMapper.selectOne(
            new QueryWrapper<User>().eq("username", request.getUsername())
        );

        if (existUser != null) {
            throw new RuntimeException("用户名已存在");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(BCrypt.hashpw(request.getPassword(), BCrypt.gensalt()));
        user.setNickname(request.getNickname() != null ? request.getNickname() : request.getUsername());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setStatus(1);
        user.setRole("user");

        userMapper.insert(user);

        String token = jwtUtil.generateToken(user.getId(), user.getUsername());

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", user);
        return result;
    }

    @Override
    public User getUserById(Long id) {
        return userMapper.selectById(id);
    }

    @Override
    public User getUserByUsername(String username) {
        return userMapper.selectOne(
            new QueryWrapper<User>().eq("username", username)
        );
    }

    @Override
    public User updateUser(User user) {
        userMapper.updateById(user);
        return userMapper.selectById(user.getId());
    }

    @Override
    public Map<String, Object> getCurrentUserInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user != null) {
            user.setPassword(null);
        }
        Map<String, Object> result = new HashMap<>();
        result.put("user", user);
        return result;
    }

    @Override
    public User updateAvatar(Long userId, String avatarUrl) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        user.setAvatar(avatarUrl);
        userMapper.updateById(user);
        return userMapper.selectById(userId);
    }

    @Override
    public boolean isAdmin(Long userId) {
        User user = userMapper.selectById(userId);
        return user != null && "admin".equals(user.getRole());
    }

    @Override
    public String getUserRole(Long userId) {
        User user = userMapper.selectById(userId);
        return user != null ? user.getRole() : "user";
    }

    @Override
    public User banUser(Long adminId, Long userId) {
        if (!isAdmin(adminId)) {
            throw new RuntimeException("无权限操作");
        }
        
        User targetUser = userMapper.selectById(userId);
        if (targetUser == null) {
            throw new RuntimeException("用户不存在");
        }
        
        if ("admin".equals(targetUser.getRole())) {
            throw new RuntimeException("不能封禁管理员");
        }
        
        targetUser.setStatus(0);
        userMapper.updateById(targetUser);
        return targetUser;
    }

    @Override
    public User unbanUser(Long adminId, Long userId) {
        if (!isAdmin(adminId)) {
            throw new RuntimeException("无权限操作");
        }
        
        User targetUser = userMapper.selectById(userId);
        if (targetUser == null) {
            throw new RuntimeException("用户不存在");
        }
        
        targetUser.setStatus(1);
        userMapper.updateById(targetUser);
        return targetUser;
    }

    @Override
    public List<User> getAllUsers() {
        return userMapper.selectList(null);
    }
}
