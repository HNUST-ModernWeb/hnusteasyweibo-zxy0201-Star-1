package com.social.post.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.social.post.entity.Notification;
import com.social.post.mapper.NotificationMapper;
import com.social.post.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationServiceImpl implements NotificationService {

    @Autowired
    private NotificationMapper notificationMapper;

    @Override
    @Transactional
    public void createNotification(Long userId, String type, String title, String content, Long fromUserId, String targetType, Long targetId) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setType(type);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setFromUserId(fromUserId);
        notification.setTargetType(targetType);
        notification.setTargetId(targetId);
        notification.setIsRead(0);

        notificationMapper.insert(notification);
    }

    @Override
    public List<Notification> getUserNotifications(Long userId) {
        return notificationMapper.selectList(
            new QueryWrapper<Notification>()
                .eq("user_id", userId)
                .orderByDesc("create_time")
        );
    }

    @Override
    @Transactional
    public void markAsRead(Long notificationId) {
        Notification notification = notificationMapper.selectById(notificationId);
        if (notification != null) {
            notification.setIsRead(1);
            notificationMapper.updateById(notification);
        }
    }

    @Override
    @Transactional
    public void markAllAsRead(Long userId) {
        List<Notification> notifications = notificationMapper.selectList(
            new QueryWrapper<Notification>()
                .eq("user_id", userId)
                .eq("is_read", 0)
        );

        for (Notification notification : notifications) {
            notification.setIsRead(1);
            notificationMapper.updateById(notification);
        }
    }

    @Override
    public Long getUnreadCount(Long userId) {
        return notificationMapper.selectCount(
            new QueryWrapper<Notification>()
                .eq("user_id", userId)
                .eq("is_read", 0)
        );
    }
}
