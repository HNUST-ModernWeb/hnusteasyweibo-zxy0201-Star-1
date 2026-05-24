package com.social.post.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.social.post.dto.CommentRequest;
import com.social.post.entity.Comment;
import com.social.post.entity.Post;
import com.social.post.entity.User;
import com.social.post.mapper.CommentMapper;
import com.social.post.mapper.PostMapper;
import com.social.post.mapper.UserMapper;
import com.social.post.service.CommentService;
import com.social.post.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CommentServiceImpl implements CommentService {

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private UserService userService;

    @Autowired
    private UserMapper userMapper;

    @Override
    @Transactional
    public Comment createComment(Long postId, CommentRequest request, Long userId) {
        Post post = postMapper.selectById(postId);
        if (post == null) {
            throw new RuntimeException("帖子不存在");
        }

        Comment comment = new Comment();
        comment.setPostId(postId);
        comment.setUserId(userId);
        comment.setContent(request.getContent());
        comment.setParentId(request.getParentId());
        comment.setLikeCount(0);
        comment.setStatus(1);

        commentMapper.insert(comment);

        post.setCommentCount(post.getCommentCount() + 1);
        postMapper.updateById(post);

        return comment;
    }

    @Override
    @Transactional
    public boolean deleteComment(Long commentId, Long userId) {
        Comment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            throw new RuntimeException("评论不存在");
        }

        if (!comment.getUserId().equals(userId) && !userService.isAdmin(userId)) {
            throw new RuntimeException("无权限删除");
        }

        Post post = postMapper.selectById(comment.getPostId());
        if (post != null) {
            post.setCommentCount(Math.max(0, post.getCommentCount() - 1));
            postMapper.updateById(post);
        }

        return commentMapper.deleteById(commentId) > 0;
    }

    @Override
    public List<Comment> getPostComments(Long postId) {
        List<Comment> comments = commentMapper.selectList(
            new QueryWrapper<Comment>()
                .eq("post_id", postId)
                .eq("status", 1)
                .isNull("parent_id")
                .orderByDesc("like_count", "create_time")
        );
        fillUserInfo(comments);
        return comments;
    }

    @Override
    public List<Comment> getUserComments(Long userId) {
        List<Comment> comments = commentMapper.selectList(
            new QueryWrapper<Comment>()
                .eq("user_id", userId)
                .eq("status", 1)
                .orderByDesc("create_time")
        );
        fillUserInfo(comments);
        return comments;
    }

    @Override
    public List<Comment> getCommentReplies(Long commentId) {
        List<Comment> replies = commentMapper.selectList(
            new QueryWrapper<Comment>()
                .eq("parent_id", commentId)
                .eq("status", 1)
                .orderByAsc("create_time")
        );
        fillUserInfo(replies);
        return replies;
    }

    @Override
    public List<Comment> getCommentTree(Long postId) {
        List<Comment> allComments = commentMapper.selectList(
            new QueryWrapper<Comment>()
                .eq("post_id", postId)
                .eq("status", 1)
                .orderByDesc("like_count", "create_time")
        );
        fillUserInfo(allComments);
        
        Map<Long, List<Comment>> groupedComments = new HashMap<>();
        List<Comment> rootComments = new ArrayList<>();
        
        for (Comment comment : allComments) {
            if (comment.getParentId() == null) {
                rootComments.add(comment);
            } else {
                groupedComments.computeIfAbsent(comment.getParentId(), k -> new ArrayList<>()).add(comment);
            }
        }
        
        for (Comment comment : rootComments) {
            buildCommentTree(comment, groupedComments, 0);
        }
        
        return rootComments;
    }
    
    private void buildCommentTree(Comment parent, Map<Long, List<Comment>> groupedComments, int depth) {
        List<Comment> children = groupedComments.get(parent.getId());
        if (children != null && !children.isEmpty()) {
            if (depth < 2) {
                for (Comment child : children) {
                    buildCommentTree(child, groupedComments, depth + 1);
                }
            }
            parent.setReplies(children);
        }
    }
    
    private void fillUserInfo(List<Comment> comments) {
        for (Comment comment : comments) {
            if (comment != null && comment.getUserId() != null) {
                User user = userMapper.selectById(comment.getUserId());
                if (user != null) {
                    comment.setUsername(user.getUsername());
                    comment.setNickname(user.getNickname());
                    comment.setAvatar(user.getAvatar());
                }
            }
        }
    }
}
