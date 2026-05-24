package com.social.post.controller;

import com.social.post.dto.*;
import com.social.post.entity.User;
import com.social.post.mapper.UserMapper;
import com.social.post.service.UserService;
import jakarta.validation.Valid;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private UserMapper userMapper;

    @Value("${file.upload.path}")
    private String uploadPath;

    @Value("${server.port}")
    private String serverPort;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginRequest request) {
        Map<String, Object> result = userService.login(request);
        return Result.success(result);
    }

    @PostMapping("/register")
    public Result<Map<String, Object>> register(@Valid @RequestBody RegisterRequest request) {
        Map<String, Object> result = userService.register(request);
        return Result.success(result);
    }

    @GetMapping("/info/{id}")
    public Result<Map<String, Object>> getUserInfo(@PathVariable Long id) {
        Map<String, Object> result = userService.getCurrentUserInfo(id);
        return Result.success(result);
    }

    @GetMapping("/info")
    public Result<Map<String, Object>> getCurrentUserInfo(@RequestAttribute Long userId) {
        Map<String, Object> result = userService.getCurrentUserInfo(userId);
        return Result.success(result);
    }

    @PutMapping("/update")
    public Result<Map<String, Object>> updateUser(
            @RequestAttribute Long userId,
            @RequestBody com.social.post.entity.User user) {
        user.setId(userId);
        com.social.post.entity.User updatedUser = userService.updateUser(user);
        Map<String, Object> result = Map.of("user", updatedUser);
        return Result.success(result);
    }

    @PostMapping("/avatar")
    public Result<Map<String, Object>> uploadAvatar(
            @RequestAttribute Long userId,
            @RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return Result.error("请选择要上传的图片");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.matches(".*\\.(jpg|jpeg|png|gif|webp)$")) {
            return Result.error("只支持jpg、jpeg、png、gif、webp格式的图片");
        }

        String newFilename = UUID.randomUUID().toString() + originalFilename.substring(originalFilename.lastIndexOf("."));
        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        File dest = new File(uploadPath + newFilename);
        try {
            file.transferTo(dest);
            String avatarUrl = "http://localhost:" + serverPort + "/uploads/" + newFilename;
            User updatedUser = userService.updateAvatar(userId, avatarUrl);
            Map<String, Object> result = Map.of("avatar", avatarUrl, "user", updatedUser);
            return Result.success(result);
        } catch (IOException e) {
            return Result.error("图片上传失败: " + e.getMessage());
        }
    }

    @PostMapping("/init-test-users")
    public Result<Map<String, Object>> initTestUsers() {
        User existAdmin = userService.getUserByUsername("admin");
        if (existAdmin != null) {
            return Result.error("测试用户已存在");
        }

        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(BCrypt.hashpw("123456", BCrypt.gensalt()));
        admin.setNickname("系统管理员");
        admin.setRole("admin");
        admin.setStatus(1);
        userMapper.insert(admin);

        User testuser = new User();
        testuser.setUsername("testuser");
        testuser.setPassword(BCrypt.hashpw("123456", BCrypt.gensalt()));
        testuser.setNickname("测试用户");
        testuser.setRole("user");
        testuser.setStatus(1);
        userMapper.insert(testuser);

        Map<String, Object> result = Map.of(
            "message", "测试用户创建成功",
            "users", Map.of(
                "admin", "密码: 123456",
                "testuser", "密码: 123456"
            )
        );
        return Result.success(result);
    }

    @PostMapping("/ban/{userId}")
    public Result<User> banUser(@PathVariable Long userId, @RequestAttribute("userId") Long adminId) {
        User user = userService.banUser(adminId, userId);
        return Result.success(user);
    }

    @PostMapping("/unban/{userId}")
    public Result<User> unbanUser(@PathVariable Long userId, @RequestAttribute("userId") Long adminId) {
        User user = userService.unbanUser(adminId, userId);
        return Result.success(user);
    }

    @GetMapping("/list")
    public Result<List<User>> getAllUsers(@RequestAttribute("userId") Long userId) {
        if (!userService.isAdmin(userId)) {
            return Result.error("无权限访问");
        }
        List<User> users = userService.getAllUsers();
        users.forEach(u -> u.setPassword(null));
        return Result.success(users);
    }
}
