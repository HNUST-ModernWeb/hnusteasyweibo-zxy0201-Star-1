package com.social.post.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.social.post.entity.Topic;
import com.social.post.mapper.TopicMapper;
import com.social.post.service.TopicService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TopicServiceImpl implements TopicService {

    private static final Logger logger = LoggerFactory.getLogger(TopicServiceImpl.class);

    @Autowired
    private TopicMapper topicMapper;

    @Override
    public List<Topic> getAllTopics() {
        logger.debug("获取所有话题列表");
        try {
            List<Topic> topics = topicMapper.selectList(
                new QueryWrapper<Topic>()
                    .eq("status", 1)
                    .orderByDesc("post_count")
            );
            logger.debug("获取话题列表成功，共 {} 条", topics.size());
            return topics;
        } catch (Exception e) {
            logger.error("获取话题列表失败: {}", e.getMessage(), e);
            throw e;
        }
    }

    @Override
    public Topic getTopicById(Long id) {
        logger.debug("获取话题详情 - id: {}", id);
        try {
            Topic topic = topicMapper.selectById(id);
            logger.debug("获取话题详情成功: {}", topic != null ? topic.getName() : "不存在");
            return topic;
        } catch (Exception e) {
            logger.error("获取话题详情失败: {}", e.getMessage(), e);
            throw e;
        }
    }
}
