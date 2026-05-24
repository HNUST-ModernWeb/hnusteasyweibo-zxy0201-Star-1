package com.social.post.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.social.post.entity.Like;
import com.social.post.entity.Post;
import com.social.post.entity.Comment;
import com.social.post.mapper.LikeMapper;
import com.social.post.mapper.PostMapper;
import com.social.post.mapper.CommentMapper;
import com.social.post.service.LikeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LikeServiceImpl implements LikeService {

    @Autowired
    private LikeMapper likeMapper;

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private CommentMapper commentMapper;

    @Override
    @Transactional
    public boolean toggleLike(String targetType, Long targetId, Long userId) {
        Like existingLike = likeMapper.selectOne(
            new QueryWrapper<Like>()
                .eq("user_id", userId)
                .eq("target_type", targetType)
                .eq("target_id", targetId)
        );

        if (existingLike != null) {
            likeMapper.deleteById(existingLike.getId());
            updateLikeCount(targetType, targetId, -1);
            return false;
        } else {
            Like like = new Like();
            like.setUserId(userId);
            like.setTargetType(targetType);
            like.setTargetId(targetId);
            likeMapper.insert(like);
            updateLikeCount(targetType, targetId, 1);
            return true;
        }
    }

    @Override
    public boolean hasLiked(String targetType, Long targetId, Long userId) {
        Like like = likeMapper.selectOne(
            new QueryWrapper<Like>()
                .eq("user_id", userId)
                .eq("target_type", targetType)
                .eq("target_id", targetId)
        );
        return like != null;
    }

    @Override
    public Long getLikeCount(String targetType, Long targetId) {
        return likeMapper.selectCount(
            new QueryWrapper<Like>()
                .eq("target_type", targetType)
                .eq("target_id", targetId)
        );
    }

    private void updateLikeCount(String targetType, Long targetId, int delta) {
        if ("post".equals(targetType)) {
            Post post = postMapper.selectById(targetId);
            if (post != null) {
                post.setLikeCount(Math.max(0, post.getLikeCount() + delta));
                postMapper.updateById(post);
            }
        } else if ("comment".equals(targetType)) {
            Comment comment = commentMapper.selectById(targetId);
            if (comment != null) {
                comment.setLikeCount(Math.max(0, comment.getLikeCount() + delta));
                commentMapper.updateById(comment);
            }
        }
    }
}
