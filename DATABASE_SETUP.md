# 🗄️ 数据库设置完整指南

## 📋 前置条件

### 1. 确认MySQL已安装

打开命令行（CMD或PowerShell），输入：

```bash
mysql --version
```

如果显示版本号（如 `mysql 8.0.x`），说明已安装。

### 2. 启动MySQL服务

#### Windows服务方式
```bash
net start mysql
```

#### 或检查服务状态
```bash
net start | findstr mysql
```

## 🔧 数据库设置步骤

### 步骤1：登录MySQL

打开命令行，输入：

```bash
mysql -u root -p
```

输入你的MySQL密码（默认通常是 `root` 或为空）

成功后会看到：
```
mysql>
```

### 步骤2：创建数据库

在MySQL命令行中执行：

```sql
CREATE DATABASE IF NOT EXISTS social_post DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

看到 `Query OK` 表示成功。

### 步骤3：切换到数据库

```sql
USE social_post;
```

### 步骤4：创建数据表

有三种方式，推荐方式一：

---

#### 方式一：直接执行SQL文件（推荐）

打开一个新的命令行窗口（非MySQL命令行），执行：

```bash
mysql -u root -p social_post < "C:\Users\zxy\Desktop\java实验2\java zuoye2\sql\database.sql"
```

**或者**分步执行：
```bash
mysql -u root -p
```

在MySQL命令行中：

```sql
USE social_post;
SOURCE "C:/Users/zxy/Desktop/java实验2/java zuoye2/sql/database.sql";
```

---

#### 方式二：手动创建表

在MySQL命令行中直接复制粘贴以下SQL：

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

---

#### 方式三：使用Navicat等工具

如果你使用Navicat Premium或其他数据库工具：

1. 打开Navicat
2. 连接MySQL
3. 新建连接，输入密码
4. 右键 → 新建数据库 → 命名为 `social_post`
5. 右键数据库 → 运行SQL文件 → 选择 `sql/database.sql`

---

## ✅ 验证数据库设置

在MySQL命令行中执行：

```sql
USE social_post;
SHOW TABLES;
```

应该看到8张表：

```
+------------------------+
| Tables_in_social_post  |
+------------------------+
| sys_comment            |
| sys_file               |
| sys_like               |
| sys_notification       |
| sys_post               |
| sys_post_topic         |
| sys_topic              |
| sys_user               |
+------------------------+
8 rows in set
```

## 🔧 配置数据库连接

确保 [application.yml](file:///C:/Users/zxy/Desktop/java实验2/java zuoye2/backend/src/main/resources/application.yml) 中的配置正确：

```yaml
spring:
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://localhost:3306/social_post?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root          # ← 改成你的用户名
    password: root           # ← 改成你的密码
```

## ⚠️ 常见问题

### 问题1：MySQL服务未启动

**解决**：
```bash
net start mysql
```

或
```bash
net start mysql80
```

### 问题2：拒绝访问

**解决**：以管理员身份运行命令行

### 问题3：数据库已存在

这没问题，`CREATE DATABASE IF NOT EXISTS` 会自动跳过

### 问题4：密码错误

**解决**：修改 application.yml 中的密码

### 问题5：端口3306被占用

**解决**：
```bash
netstat -ano | findstr 3306
```

查看哪个进程占用了端口

## 🎯 下一步

数据库设置完成后，运行后端：

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

看到以下输出表示成功：

```
========================================
社交帖子发布系统后端启动成功!
访问地址: http://localhost:8080/api
========================================
```

---

**数据库文件位置**: `C:\Users\zxy\Desktop\java实验2\java zuoye2\sql\database.sql`
