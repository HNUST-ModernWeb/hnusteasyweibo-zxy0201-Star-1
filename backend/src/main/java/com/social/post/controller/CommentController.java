package com.social.post.controller;

import com.social.post.dto.CommentRequest;
import com.social.post.dto.Result;
import com.social.post.entity.Comment;
import com.social.post.service.CommentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comment")
public class CommentController {

    @Autowired
    private CommentService commentService;

    @PostMapping("/create/{postId}")
    public Result<Comment> createComment(
            @PathVariable Long postId,
            @RequestAttribute Long userId,
            @Valid @RequestBody CommentRequest request) {
        Comment comment = commentService.createComment(postId, request, userId);
        return Result.success(comment);
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteComment(
            @PathVariable Long id,
            @RequestAttribute Long userId) {
        commentService.deleteComment(id, userId);
        return Result.success();
    }

    @GetMapping("/post/{postId}")
    public Result<List<Comment>> getPostComments(@PathVariable Long postId) {
        List<Comment> comments = commentService.getPostComments(postId);
        return Result.success(comments);
    }

    @GetMapping("/user/{userId}")
    public Result<List<Comment>> getUserComments(@PathVariable Long userId) {
        List<Comment> comments = commentService.getUserComments(userId);
        return Result.success(comments);
    }

    @GetMapping("/my")
    public Result<List<Comment>> getMyComments(@RequestAttribute Long userId) {
        List<Comment> comments = commentService.getUserComments(userId);
        return Result.success(comments);
    }

    @GetMapping("/replies/{commentId}")
    public Result<List<Comment>> getCommentReplies(@PathVariable Long commentId) {
        List<Comment> replies = commentService.getCommentReplies(commentId);
        return Result.success(replies);
    }

    @GetMapping("/tree/{postId}")
    public Result<List<Comment>> getCommentTree(@PathVariable Long postId) {
        List<Comment> comments = commentService.getCommentTree(postId);
        return Result.success(comments);
    }
}
