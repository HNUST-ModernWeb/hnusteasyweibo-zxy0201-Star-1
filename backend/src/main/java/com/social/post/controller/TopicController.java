package com.social.post.controller;

import com.social.post.dto.Result;
import com.social.post.entity.Topic;
import com.social.post.service.TopicService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/topic")
public class TopicController {

    @Autowired
    private TopicService topicService;

    @GetMapping("/list")
    public Result<List<Topic>> getTopicList() {
        List<Topic> topics = topicService.getAllTopics();
        return Result.success(topics);
    }

    @GetMapping("/detail/{id}")
    public Result<Topic> getTopicDetail(@PathVariable Long id) {
        Topic topic = topicService.getTopicById(id);
        return Result.success(topic);
    }
}
