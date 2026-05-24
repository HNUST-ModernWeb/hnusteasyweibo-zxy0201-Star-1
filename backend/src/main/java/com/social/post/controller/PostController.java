package com.social.post.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.social.post.dto.PostCreateRequest;
import com.social.post.dto.Result;
import com.social.post.entity.Post;
import com.social.post.service.PostService;
import com.social.post.service.UserService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/post")
public class PostController {

    private static final Logger logger = LoggerFactory.getLogger(PostController.class);

    @Autowired
    private PostService postService;

    @Autowired
    private UserService userService;

    @PostMapping("/create")
    public Result<Post> createPost(
            @RequestAttribute Long userId,
            @Valid @RequestBody PostCreateRequest request) {
        logger.info("创建帖子 - userId: {}, title: {}", userId, request.getTitle());
        Post post = postService.createPost(request, userId);
        logger.info("创建帖子成功 - postId: {}", post.getId());
        return Result.success(post);
    }

    @PutMapping("/update/{id}")
    public Result<Post> updatePost(
            @PathVariable Long id,
            @RequestAttribute Long userId,
            @Valid @RequestBody PostCreateRequest request) {
        logger.info("更新帖子 - postId: {}, userId: {}", id, userId);
        Post post = postService.updatePost(id, request, userId);
        logger.info("更新帖子成功 - postId: {}", id);
        return Result.success(post);
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> deletePost(
            @PathVariable Long id,
            @RequestAttribute Long userId) {
        logger.info("删除帖子 - postId: {}, userId: {}", id, userId);
        postService.deletePost(id, userId);
        logger.info("删除帖子成功 - postId: {}", id);
        return Result.success();
    }

    @GetMapping("/detail/{id}")
    public Result<Map<String, Object>> getPostDetail(@PathVariable Long id) {
        logger.info("获取帖子详情 - postId: {}", id);
        Post post = postService.getPostById(id);
        if (post == null) {
            logger.warn("帖子不存在 - postId: {}", id);
            return Result.error("帖子不存在");
        }
        Map<String, Object> result = Map.of("post", post);
        return Result.success(result);
    }

    @GetMapping("/list")
    public Result<Page<Post>> getPostList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long topicId,
            @RequestParam(required = false) String keyword) {
        logger.info("========== 获取帖子列表请求开始 ==========");
        logger.info("请求参数 - page: {}, size: {}, topicId: {}, keyword: {}", page, size, topicId, keyword);
        
        try {
            logger.info("调用 PostService.getPostList()");
            Page<Post> posts = postService.getPostList(page, size, topicId, keyword);
            logger.info("获取帖子列表成功");
            logger.info("查询结果 - 总数: {}, 当前页记录数: {}", posts.getTotal(), posts.getRecords().size());
            logger.info("========== 获取帖子列表请求结束 ==========");
            return Result.success(posts);
        } catch (Exception e) {
            logger.error("========== 获取帖子列表请求失败 ==========");
            logger.error("错误信息: {}", e.getMessage());
            logger.error("异常堆栈:", e);
            return Result.error("获取帖子列表失败: " + e.getMessage());
        }
    }

    @GetMapping("/user/{userId}")
    public Result<List<Map<String, Object>>> getUserPosts(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        logger.info("获取用户帖子 - userId: {}, page: {}, size: {}", userId, page, size);
        List<Map<String, Object>> posts = postService.getUserPosts(userId, page, size);
        return Result.success(posts);
    }

    @GetMapping("/my")
    public Result<List<Map<String, Object>>> getMyPosts(
            @RequestAttribute Long userId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        logger.info("获取我的帖子 - userId: {}, page: {}, size: {}", userId, page, size);
        List<Map<String, Object>> posts = postService.getUserPosts(userId, page, size);
        return Result.success(posts);
    }
}
