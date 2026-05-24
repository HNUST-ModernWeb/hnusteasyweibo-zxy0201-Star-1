# 📝 日志配置与排查指南

## 🔧 日志配置说明

### 当前日志级别配置

| 模块 | 日志级别 | 说明 |
|------|----------|------|
| `root` | INFO | 根日志级别 |
| `com.social.post` | DEBUG | 应用所有包 |
| `com.social.post.controller` | DEBUG | 控制器层 |
| `com.social.post.service` | DEBUG | 服务层 |
| `com.social.post.mapper` | DEBUG | 数据访问层 |
| `com.social.post.config` | DEBUG | 配置类 |
| `org.springframework.web` | DEBUG | Spring Web |
| `org.mybatis` | DEBUG | MyBatis |
| `com.baomidou.mybatisplus` | DEBUG | MyBatis Plus |

### 日志格式

```
yyyy-MM-dd HH:mm:ss.SSS [线程名] 级别 类名 - 消息
```

示例：
```
2024-01-15 10:30:45.123 [http-nio-8080-exec-1] INFO  PostController - 获取帖子列表 - page: 1, size: 10, topicId: null, keyword: null
```

## 🚀 启动时关键日志

### 成功启动标志

```
========================================
社交帖子发布系统后端启动成功!
访问地址: http://localhost:8080/api
========================================
```

### 数据库连接成功

```
DEBUG DataSourceConfiguration - Starting embedded database
DEBUG DataSourceConfiguration - Created database connection pool
INFO  SqlSessionFactoryBean - Property 'configuration' of class...
DEBUG MapperScannerConfigurer - Scanning for mappers...
```

### 端口监听

```
INFO  TomcatWebServer - Tomcat started on port(s): 8080 (http)
```

## 🔍 常见问题排查

### 问题1：前端请求失败

**现象**：
```
Home.vue:151 加载帖子失败: Error: 请求失败
```

**排查步骤**：

1. **检查后端是否启动**
```bash
netstat -ano | findstr :8080
```

2. **检查后端日志**
```
INFO  PostController - 获取帖子列表 - page: 1, size: 10, topicId: null, keyword: null
DEBUG PostServiceImpl - 获取帖子列表 - page: 1, size: 10, topicId: null, keyword: null
```

3. **检查数据库连接**
```
ERROR com.zaxxer.hikari.pool.HikariPool - HikariPool-1 - Exception during pool initialization.
```

### 问题2：数据库连接失败

**可能原因**：
- MySQL服务未启动
- 数据库密码错误
- 数据库不存在

**日志表现**：
```
WARN  com.zaxxer.hikari.pool.PoolBase - HikariPool-1 - Failed to execute isValid() for connection
ERROR com.zaxxer.hikari.pool.HikariPool - HikariPool-1 - Exception during pool initialization.
```

**解决**：
```bash
net start mysql
```

### 问题3：Mapper绑定失败

**日志表现**：
```
DEBUG org.mybatis.spring.SqlSessionFactoryBean - Parsed mapper file...
ERROR org.mybatis.spring.MybatisSystemException - nested exception is org.apache.ibatis.binding.BindingException: Invalid bound statement (not found)
```

**解决**：
- 检查Mapper接口是否继承BaseMapper
- 检查@MapperScan路径是否正确

### 问题4：权限拦截失败

**日志表现**：
```
DEBUG JwtInterceptor - 请求路径: /api/post/list, 是否放行: true
DEBUG JwtInterceptor - token验证失败: xxx
```

## 📊 日志级别说明

| 级别 | 说明 | 使用场景 |
|------|------|----------|
| **TRACE** | 最详细的日志 | 深度调试 |
| **DEBUG** | 详细信息 | 开发调试 |
| **INFO** | 一般信息 | 正常运行状态 |
| **WARN** | 警告信息 | 潜在问题 |
| **ERROR** | 错误信息 | 异常情况 |

## 📝 排查流程图

```
前端请求失败
    ↓
检查后端日志
    ↓
├─ 服务未启动？ → 启动后端
├─ 数据库连接失败？ → 检查MySQL
├─ SQL执行失败？ → 检查SQL日志
└─ 业务异常？ → 检查ERROR日志
```

## 🔧 常用排查命令

### 1. 检查端口占用

```bash
netstat -ano | findstr :8080
```

### 2. 杀死占用进程

```bash
taskkill /F /PID <进程ID>
```

### 3. 启动MySQL服务

```bash
net start mysql
```

### 4. 查看数据库表

```sql
USE social_post;
SHOW TABLES;
```

### 5. 测试API接口

```bash
curl http://localhost:8080/api/post/list
```

## 📁 关键日志文件位置

| 文件 | 路径 |
|------|------|
| 配置文件 | `backend/src/main/resources/application.yml` |
| 启动类 | `backend/src/main/java/com/social/post/SocialPostApplication.java` |
| Post控制器 | `backend/src/main/java/com/social/post/controller/PostController.java` |
| Post服务 | `backend/src/main/java/com/social/post/service/impl/PostServiceImpl.java` |

## ✅ 正常启动日志示例

```
2024-01-15 10:00:00.001 [main] INFO  SocialPostApplication - Starting SocialPostApplication using Java 17
2024-01-15 10:00:01.234 [main] INFO  TomcatWebServer - Tomcat initialized with port(s): 8080 (http)
2024-01-15 10:00:02.345 [main] DEBUG SqlSessionFactoryBean - Creating SqlSessionFactory
2024-01-15 10:00:03.456 [main] DEBUG MapperScannerConfigurer - Scanning for mappers...
2024-01-15 10:00:04.567 [main] INFO  TomcatWebServer - Tomcat started on port(s): 8080 (http)
2024-01-15 10:00:05.678 [main] INFO  SocialPostApplication - Started SocialPostApplication in 5.678 seconds
========================================
社交帖子发布系统后端启动成功!
访问地址: http://localhost:8080/api
========================================
```

## 🚀 启动步骤

```bash
# 1. 启动MySQL
net start mysql

# 2. 进入后端目录
cd backend

# 3. 清理并编译
mvn clean install -U

# 4. 启动服务
mvn spring-boot:run
```

---

**文档版本**: 1.0  
**最后更新**: 2026年5月16日  
**作者**: 系统自动生成
