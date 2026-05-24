package com.social.post.service;

public interface LikeService {
    boolean toggleLike(String targetType, Long targetId, Long userId);
    boolean hasLiked(String targetType, Long targetId, Long userId);
    Long getLikeCount(String targetType, Long targetId);
}
