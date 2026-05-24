package com.social.post.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.social.post.dto.PostCreateRequest;
import com.social.post.entity.Post;
import com.social.post.entity.PostTopic;
import com.social.post.entity.Topic;
import com.social.post.entity.User;
import com.social.post.mapper.PostMapper;
import com.social.post.mapper.PostTopicMapper;
import com.social.post.mapper.TopicMapper;
import com.social.post.mapper.UserMapper;
import com.social.post.service.PostService;
import com.social.post.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PostServiceImpl implements PostService {

    private static final Logger logger = LoggerFactory.getLogger(PostServiceImpl.class);

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private PostTopicMapper postTopicMapper;

    @Autowired
    private TopicMapper topicMapper;

    @Autowired
    private UserService userService;

    @Autowired
    private UserMapper userMapper;

    @Override
    @Transactional
    public Post createPost(PostCreateRequest request, Long userId) {
        Post post = new Post();
        post.setUserId(userId);
        post.setTitle(request.getTitle());
        post.setContent(request.getContent());
        post.setImages(request.getImages());
        post.setLikeCount(0);
        post.setCommentCount(0);
        post.setViewCount(0);
        post.setStatus(1);
        post.setIsTop(0);

        postMapper.insert(post);

        if (request.getTopicIds() != null && !request.getTopicIds().isEmpty()) {
            for (Long topicId : request.getTopicIds()) {
                PostTopic postTopic = new PostTopic();
                postTopic.setPostId(post.getId());
                postTopic.setTopicId(topicId);
                postTopicMapper.insert(postTopic);

                Topic topic = topicMapper.selectById(topicId);
                if (topic != null) {
                    topic.setPostCount(topic.getPostCount() + 1);
                    topicMapper.updateById(topic);
                }
            }
        }

        return post;
    }

    @Override
    @Transactional
    public Post updatePost(Long postId, PostCreateRequest request, Long userId) {
        Post post = postMapper.selectById(postId);
        if (post == null) {
            throw new RuntimeException("帖子不存在");
        }
        
        if (!post.getUserId().equals(userId) && !userService.isAdmin(userId)) {
            throw new RuntimeException("无权限修改");
        }

        post.setTitle(request.getTitle());
        post.setContent(request.getContent());
        if (request.getImages() != null) {
            post.setImages(request.getImages());
        }

        postMapper.updateById(post);
        return post;
    }

    @Override
    @Transactional
    public boolean deletePost(Long postId, Long userId) {
        Post post = postMapper.selectById(postId);
        if (post == null) {
            throw new RuntimeException("帖子不存在");
        }

        if (!post.getUserId().equals(userId) && !userService.isAdmin(userId)) {
            throw new RuntimeException("无权限删除");
        }

        postTopicMapper.delete(
            new QueryWrapper<PostTopic>().eq("post_id", postId)
        );

        return postMapper.deleteById(postId) > 0;
    }

    @Override
    public Post getPostById(Long id) {
        Post post = postMapper.selectById(id);
        if (post != null) {
            post.setViewCount(post.getViewCount() + 1);
            postMapper.updateById(post);
            fillUserInfo(post);
        }
        return post;
    }
    
    private void fillUserInfo(Post post) {
        if (post != null && post.getUserId() != null) {
            User user = userMapper.selectById(post.getUserId());
            if (user != null) {
                post.setUsername(user.getUsername());
                post.setNickname(user.getNickname());
                post.setAvatar(user.getAvatar());
            }
        }
    }
    
    private void fillUserInfo(List<Post> posts) {
        for (Post post : posts) {
            fillUserInfo(post);
        }
    }

    @Override
    public Page<Post> getPostList(Integer page, Integer size, Long topicId, String keyword) {
        logger.info("---------- PostServiceImpl.getPostList() 开始 ----------");
        logger.info("输入参数 - page: {}, size: {}, topicId: {}, keyword: {}", page, size, topicId, keyword);
        
        try {
            logger.info("创建分页参数 Page({}, {})", page, size);
            Page<Post> pageParam = new Page<>(page, size);
            
            logger.info("构建查询条件");
            QueryWrapper<Post> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("status", 1);
            logger.info("添加条件: status = 1");
            queryWrapper.orderByDesc("is_top", "create_time");
            logger.info("添加排序: is_top DESC, create_time DESC");

            if (topicId != null) {
                logger.info("按话题筛选 - topicId: {}", topicId);
                List<PostTopic> postTopics = postTopicMapper.selectList(
                    new QueryWrapper<PostTopic>().eq("topic_id", topicId)
                );
                logger.info("查询到帖子话题关联记录数: {}", postTopics.size());
                
                List<Long> postIds = postTopics.stream()
                    .map(PostTopic::getPostId)
                    .collect(Collectors.toList());

                if (!postIds.isEmpty()) {
                    queryWrapper.in("id", postIds);
                    logger.info("筛选帖子ID数量: {}", postIds.size());
                } else {
                    queryWrapper.in("id", -1);
                    logger.info("未找到关联帖子，设置条件 id IN (-1) 返回空结果");
                }
            }

            if (keyword != null && !keyword.isEmpty()) {
                queryWrapper.and(w -> w.like("title", keyword).or().like("content", keyword));
                logger.info("添加关键词搜索条件: title LIKE '%{}%' OR content LIKE '%{}%'", keyword, keyword);
            }

            logger.info("执行数据库查询 postMapper.selectPage()");
            Page<Post> result = postMapper.selectPage(pageParam, queryWrapper);
            logger.info("查询结果 - 总数: {}, 当前页数量: {}", result.getTotal(), result.getRecords().size());
            
            logger.info("填充用户信息");
            fillUserInfo(result.getRecords());
            logger.info("用户信息填充完成");

            logger.info("---------- PostServiceImpl.getPostList() 结束 ----------");
            return result;
        } catch (Exception e) {
            logger.error("---------- PostServiceImpl.getPostList() 异常 ----------");
            logger.error("异常类型: {}", e.getClass().getName());
            logger.error("异常信息: {}", e.getMessage());
            logger.error("异常堆栈:", e);
            throw e;
        }
    }

    @Override
    public List<Map<String, Object>> getUserPosts(Long userId, Integer page, Integer size) {
        QueryWrapper<Post> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.orderByDesc("create_time");

        Page<Post> pageParam = new Page<>(page, size);
        Page<Post> result = postMapper.selectPage(pageParam, queryWrapper);

        List<Map<String, Object>> posts = new ArrayList<>();
        for (Post post : result.getRecords()) {
            Map<String, Object> postMap = new HashMap<>();
            postMap.put("post", post);
            posts.add(postMap);
        }
        return posts;
    }

    @Override
    public void incrementViewCount(Long postId) {
        Post post = postMapper.selectById(postId);
        if (post != null) {
            post.setViewCount(post.getViewCount() + 1);
            postMapper.updateById(post);
        }
    }
}
