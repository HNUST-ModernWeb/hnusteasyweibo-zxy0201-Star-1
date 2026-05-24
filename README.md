# JavaWeb社交帖子发布系统 - 完整搭建运行教程

## 📋 项目概述

这是一个完整的社交帖子发布系统，包含：
- **后端**：Spring Boot + MyBatis-Plus + MySQL + JWT + WebSocket
- **前端**：Vue3 + Element Plus + Axios + Pinia

### 功能特性
✅ 用户注册、登录、JWT认证
✅ 帖子发布、编辑、删除、浏览
✅ 图片上传、评论系统
✅ 点赞功能、实时通知
✅ 话题标签、分类筛选
✅ RBAC权限控制（管理员/普通用户）
✅ WebSocket实时通信

---

## 🔧 环境准备

### 1. 安装Java JDK 8或更高版本

下载地址：https://www.oracle.com/java/technologies/downloads/

验证安装：
```bash
java -version
```

### 2. 安装Node.js 16或更高版本

下载地址：https://nodejs.org/

验证安装：
```bash
node -v
npm -v
```

### 3. 安装MySQL 5.7或更高版本

下载地址：https://dev.mysql.com/downloads/mysql/

验证安装：
```bash
mysql --version
```

---

## 🚀 数据库设置

### 步骤1：启动MySQL服务

Windows：
```bash
net start mysql
```

### 步骤2：创建数据库

打开MySQL命令行或使用Navicat等工具，执行以下SQL：

```sql
CREATE DATABASE IF NOT EXISTS social_post DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE social_post;
```

### 步骤3：导入数据库表结构

在项目目录中找到并执行SQL文件：
```
sql/database.sql
```

或者复制以下内容到MySQL命令行执行：

```sql
-- 用户表
CREATE TABLE IF NOT EXISTS `sys_user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(200) NOT NULL COMMENT '密码',
  `nickname` VARCHAR(100) DEFAULT NULL COMMENT '昵称',
  `avatar` VARCHAR(500) DEFAULT NULL COMMENT '头像URL',
  `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `bio` VARCHAR(500) DEFAULT NULL COMMENT '个人简介',
  `status` TINYINT DEFAULT 1 COMMENT '状态: 0禁用 1正常',
  `role` VARCHAR(20) DEFAULT 'user' COMMENT '角色: admin管理员 user普通用户',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 帖子表
CREATE TABLE IF NOT EXISTS `sys_post` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '帖子ID',
  `user_id` BIGINT NOT NULL COMMENT '发布用户ID',
  `title` VARCHAR(200) NOT NULL COMMENT '帖子标题',
  `content` TEXT NOT NULL COMMENT '帖子内容',
  `images` VARCHAR(2000) DEFAULT NULL COMMENT '图片URL列表',
  `like_count` INT DEFAULT 0 COMMENT '点赞数',
  `comment_count` INT DEFAULT 0 COMMENT '评论数',
  `view_count` INT DEFAULT 0 COMMENT '浏览数',
  `status` TINYINT DEFAULT 1 COMMENT '状态',
  `is_top` TINYINT DEFAULT 0 COMMENT '是否置顶',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='帖子表';

-- 评论表
CREATE TABLE IF NOT EXISTS `sys_comment` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `post_id` BIGINT NOT NULL,
  `user_id` BIGINT NOT NULL,
  `parent_id` BIGINT DEFAULT NULL,
  `content` TEXT NOT NULL,
  `like_count` INT DEFAULT 0,
  `status` TINYINT DEFAULT 1,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_post_id` (`post_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评论表';

-- 点赞表
CREATE TABLE IF NOT EXISTS `sys_like` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `target_type` VARCHAR(20) NOT NULL,
  `target_id` BIGINT NOT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_target` (`user_id`, `target_type`, `target_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='点赞表';

-- 话题表
CREATE TABLE IF NOT EXISTS `sys_topic` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(50) NOT NULL,
  `description` VARCHAR(500) DEFAULT NULL,
  `post_count` INT DEFAULT 0,
  `status` TINYINT DEFAULT 1,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='话题表';

-- 帖子话题关联表
CREATE TABLE IF NOT EXISTS `sys_post_topic` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `post_id` BIGINT NOT NULL,
  `topic_id` BIGINT NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_post_topic` (`post_id`, `topic_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='帖子话题关联表';

-- 通知表
CREATE TABLE IF NOT EXISTS `sys_notification` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `type` VARCHAR(30) NOT NULL,
  `title` VARCHAR(200) DEFAULT NULL,
  `content` VARCHAR(500) DEFAULT NULL,
  `from_user_id` BIGINT DEFAULT NULL,
  `target_type` VARCHAR(20) DEFAULT NULL,
  `target_id` BIGINT DEFAULT NULL,
  `is_read` TINYINT DEFAULT 0,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='消息通知表';

-- 文件表
CREATE TABLE IF NOT EXISTS `sys_file` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `file_name` VARCHAR(200) NOT NULL,
  `file_path` VARCHAR(500) NOT NULL,
  `file_url` VARCHAR(500) NOT NULL,
  `file_size` BIGINT DEFAULT NULL,
  `file_type` VARCHAR(50) DEFAULT NULL,
  `upload_user_id` BIGINT DEFAULT NULL,
  `status` TINYINT DEFAULT 1,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文件上传记录表';

-- 初始化测试数据
INSERT INTO `sys_user` (`username`, `password`, `nickname`, `role`, `status`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '系统管理员', 'admin', 1),
('testuser', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36DnWVbKn1zJ0N3jS7S3i1u', '测试用户', 'user', 1);

INSERT INTO `sys_topic` (`name`, `description`, `post_count`) VALUES
('日常分享', '分享你的日常生活', 0),
('技术交流', '编程技术讨论', 0),
('美食推荐', '发现美食', 0),
('旅行攻略', '旅行经验分享', 0),
('情感树洞', '倾诉心声', 0),
('问答求助', '有问题尽管问', 0);
```

**注意**：默认账号密码需要通过注册新用户来创建，或者手动注册。

---

## 🎯 后端启动

### 步骤1：修改数据库配置

打开后端配置文件：
```
backend/src/main/resources/application.yml
```

修改数据库连接信息：
```yaml
spring:
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://localhost:3306/social_post?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root          # 改成你的MySQL用户名
    password: root           # 改成你的MySQL密码
```

### 步骤2：修改文件上传路径

```yaml
file:
  upload:
    path: D:/social-post-uploads/  # 改成你想要的路径，确保目录存在
```

### 步骤3：编译和启动

使用Maven启动：
```bash
cd backend
mvn clean install
mvn spring-boot:run
```

或者使用IDE直接运行：
```
找到 SocialPostApplication.java
右键 -> Run As -> Spring Boot App
```

启动成功后会看到：
```
========================================
社交帖子发布系统后端启动成功!
访问地址: http://localhost:8080/api
========================================
```

---

## 🌐 前端启动

### 步骤1：安装依赖

```bash
cd frontend
npm install
```

### 步骤2：启动开发服务器

```bash
npm run dev
```

启动成功后会看到：
```
  VITE v4.x.x  ready in xxx ms

  ➜  Local:   http://localhost:3000/
  ➜  Network: http://192.168.x.x:3000/
```

### 步骤3：访问应用

打开浏览器访问：http://localhost:3000

---

## 🧪 测试账号

由于数据库初始化时密码是加密的，建议通过注册功能创建新账号：

### 注册新账号
1. 访问登录页面
2. 点击"立即注册"
3. 填写用户名、密码、昵称等信息
4. 注册成功后自动登录

---

## ❗ 常见问题

### 1. 数据库连接失败
- 检查MySQL服务是否启动
- 检查用户名密码是否正确
- 检查数据库是否创建

### 2. 端口被占用
- 后端默认端口：8080
- 前端默认端口：3000
- 如果端口被占用，可以修改配置文件中的端口号

### 3. 图片上传失败
- 检查上传目录是否存在
- 检查目录权限
- 检查文件大小是否超限

### 4. WebSocket连接失败
- 检查后端是否正常启动
- 检查前端WebSocket URL配置
- 刷新页面重试

---

## 📁 项目结构

```
├── sql/
│   └── database.sql          # 数据库建表SQL
├── backend/                   # Spring Boot后端
│   ├── src/
│   │   └── main/
│   │       ├── java/com/social/post/
│   │       │   ├── controller/    # 控制器层
│   │       │   ├── service/      # 服务层
│   │       │   ├── mapper/        # 数据访问层
│   │       │   ├── entity/       # 实体类
│   │       │   ├── dto/          # 数据传输对象
│   │       │   ├── config/       # 配置类
│   │       │   └── utils/        # 工具类
│   │       └── resources/
│   │           ├── application.yml
│   │           └── mapper/        # MyBatis XML映射文件
│   └── pom.xml
└── frontend/                  # Vue3前端
    ├── src/
    │   ├── api/               # API接口
    │   ├── components/        # 公共组件
    │   ├── views/             # 页面组件
    │   ├── router/            # 路由配置
    │   ├── store/             # 状态管理
    │   └── utils/             # 工具函数
    ├── package.json
    ├── vite.config.js
    └── index.html
```

---

## 🎉 恭喜

现在你应该能够成功运行整个项目了！如有问题，请查看控制台输出或联系开发者。
