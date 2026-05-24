package com.social.post.controller;

import com.social.post.dto.Result;
import com.social.post.entity.Notification;
import com.social.post.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notification")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @GetMapping("/list")
    public Result<List<Notification>> getNotificationList(@RequestAttribute Long userId) {
        List<Notification> notifications = notificationService.getUserNotifications(userId);
        return Result.success(notifications);
    }

    @GetMapping("/unread-count")
    public Result<Map<String, Object>> getUnreadCount(@RequestAttribute Long userId) {
        Long count = notificationService.getUnreadCount(userId);
        return Result.success(Map.of("count", count));
    }

    @PutMapping("/read/{id}")
    public Result<Void> markAsRead(
            @PathVariable Long id,
            @RequestAttribute Long userId) {
        notificationService.markAsRead(id);
        return Result.success();
    }

    @PutMapping("/read-all")
    public Result<Void> markAllAsRead(@RequestAttribute Long userId) {
        notificationService.markAllAsRead(userId);
        return Result.success();
    }
}
