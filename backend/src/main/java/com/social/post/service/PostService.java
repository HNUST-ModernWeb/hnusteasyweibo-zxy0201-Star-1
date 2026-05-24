package com.social.post.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.social.post.dto.PostCreateRequest;
import com.social.post.entity.Post;

import java.util.List;
import java.util.Map;

public interface PostService {
    Post createPost(PostCreateRequest request, Long userId);
    Post updatePost(Long postId, PostCreateRequest request, Long userId);
    boolean deletePost(Long postId, Long userId);
    Post getPostById(Long id);
    Page<Post> getPostList(Integer page, Integer size, Long topicId, String keyword);
    List<Map<String, Object>> getUserPosts(Long userId, Integer page, Integer size);
    void incrementViewCount(Long postId);
}
