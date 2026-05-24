package com.social.post.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;

@Data
public class CommentRequest {
    @NotBlank(message = "评论内容不能为空")
    private String content;

    private Long parentId;
}
