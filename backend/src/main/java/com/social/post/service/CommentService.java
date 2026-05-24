package com.social.post.service;

import com.social.post.dto.CommentRequest;
import com.social.post.entity.Comment;

import java.util.List;

public interface CommentService {
    Comment createComment(Long postId, CommentRequest request, Long userId);
    boolean deleteComment(Long commentId, Long userId);
    List<Comment> getPostComments(Long postId);
    List<Comment> getUserComments(Long userId);
    List<Comment> getCommentReplies(Long commentId);
    List<Comment> getCommentTree(Long postId);
}
