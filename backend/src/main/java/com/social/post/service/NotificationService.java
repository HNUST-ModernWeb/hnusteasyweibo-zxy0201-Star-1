package com.social.post.service;

import com.social.post.entity.Notification;

import java.util.List;

public interface NotificationService {
    void createNotification(Long userId, String type, String title, String content, Long fromUserId, String targetType, Long targetId);
    List<Notification> getUserNotifications(Long userId);
    void markAsRead(Long notificationId);
    void markAllAsRead(Long userId);
    Long getUnreadCount(Long userId);
}
