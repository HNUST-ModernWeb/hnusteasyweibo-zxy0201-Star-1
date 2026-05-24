package com.social.post;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.social.post.mapper")
public class SocialPostApplication {

    public static void main(String[] args) {
        SpringApplication.run(SocialPostApplication.class, args);
        System.out.println("========================================");
        System.out.println("社交帖子发布系统后端启动成功!");
        System.out.println("访问地址: http://localhost:8080/api");
        System.out.println("========================================");
    }
}
