package com.social.post.controller;

import com.social.post.dto.Result;
import com.social.post.service.LikeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/like")
public class LikeController {

    @Autowired
    private LikeService likeService;

    @PostMapping("/toggle")
    public Result<Map<String, Object>> toggleLike(
            @RequestAttribute Long userId,
            @RequestParam String targetType,
            @RequestParam Long targetId) {
        boolean liked = likeService.toggleLike(targetType, targetId, userId);
        Long likeCount = likeService.getLikeCount(targetType, targetId);
        return Result.success(Map.of("liked", liked, "likeCount", likeCount));
    }

    @GetMapping("/check")
    public Result<Map<String, Object>> checkLike(
            @RequestAttribute Long userId,
            @RequestParam String targetType,
            @RequestParam Long targetId) {
        boolean hasLiked = likeService.hasLiked(targetType, targetId, userId);
        Long likeCount = likeService.getLikeCount(targetType, targetId);
        return Result.success(Map.of("liked", hasLiked, "likeCount", likeCount));
    }

    @GetMapping("/count")
    public Result<Map<String, Object>> getLikeCount(
            @RequestParam String targetType,
            @RequestParam Long targetId) {
        Long likeCount = likeService.getLikeCount(targetType, targetId);
        return Result.success(Map.of("likeCount", likeCount));
    }
}
