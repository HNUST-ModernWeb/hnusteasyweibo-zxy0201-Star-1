package com.social.post.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("sys_topic")
public class Topic {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String description;
    private Integer postCount;
    private Integer status;
    private LocalDateTime createTime;
}
