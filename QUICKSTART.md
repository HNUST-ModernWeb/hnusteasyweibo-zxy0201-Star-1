# 项目启动指南

## 项目概述

这是一个完整的社交帖子发布系统，包含：

- **后端**：Spring Boot + MyBatis-Plus + MySQL + JWT
- **前端**：Vue3 + Element Plus + Axios + Pinia

## 功能特性

✅ 用户注册、登录、JWT认证  
✅ 帖子发布、编辑、删除、浏览  
✅ 图片上传、评论系统  
✅ 点赞功能  
✅ 话题标签、分类筛选  
✅ 个人中心管理  

---

## 🚀 快速启动

### 1. 数据库设置

#### 步骤1：启动MySQL服务

```bash
net start mysql
```

#### 步骤2：创建数据库并导入数据

```bash
mysql -u root -p
```

执行以下SQL：

```sql
CREATE DATABASE IF NOT EXISTS social_post DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE social_post;
```

然后执行 `sql/database.sql` 文件：

```bash
mysql -u root -p social_post < sql/database.sql
```

### 2. 后端启动

#### 修改数据库配置

打开 `backend/src/main/resources/application.yml`，修改数据库连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/social_post?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root          # 改成你的MySQL用户名
    password: root           # 改成你的MySQL密码
```

#### 使用Maven启动

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

或者在IDE中直接运行 `SocialPostApplication.java`

### 3. 前端启动

#### 安装依赖

```bash
cd frontend
npm install
```

#### 启动开发服务器

```bash
npm run dev
```

启动成功后会看到：

```
VITE v5.x.x  ready in xxx ms

  ➜  Local:   http://localhost:3000/
```

### 4. 访问应用

打开浏览器访问：http://localhost:3000

---

## 📝 测试账号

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

- 检查上传目录是否存在（D:/social-post-uploads/）
- 检查目录权限

### 4. 前端无法连接后端

- 检查后端是否正常启动
- 检查CORS配置
- 清除浏览器缓存

---

## 📁 项目结构

```
├── sql/
│   └── database.sql              # 数据库建表SQL
├── backend/                      # Spring Boot后端
│   ├── src/main/java/com/social/post/
│   │   ├── controller/           # 控制器层
│   │   ├── service/             # 服务层
│   │   ├── mapper/              # 数据访问层
│   │   ├── entity/              # 实体类
│   │   ├── dto/                 # 数据传输对象
│   │   ├── config/              # 配置类
│   │   └── utils/               # 工具类
│   └── src/main/resources/
│       ├── application.yml
│       └── mapper/              # MyBatis XML映射文件
├── frontend/                     # Vue3前端
│   ├── src/
│   │   ├── api/                # API接口
│   │   ├── components/         # 公共组件
│   │   ├── views/              # 页面组件
│   │   ├── router/             # 路由配置
│   │   ├── store/              # 状态管理
│   │   └── utils/             # 工具函数
│   ├── package.json
│   └── vite.config.js
└── QUICKSTART.md               # 快速启动指南
```

---

## 🎉 恭喜

按照以上步骤，你应该能够成功运行整个项目了！

## 功能演示流程

### 基础功能（及格档）

1. **浏览首页** - 查看帖子列表、热门话题
2. **查看帖子详情** - 查看帖子内容、图片、评论
3. **注册账号** - 创建新用户
4. **登录账号** - 用户登录
5. **发布帖子** - 发布文字帖子（核心功能）
6. **管理我的帖子** - 编辑、删除自己的帖子

### 标准功能（良好档）

7. **评论功能** - 发布评论
8. **点赞功能** - 点赞帖子
9. **个人中心** - 查看和编辑个人信息
10. **图片上传** - 发布帖子时上传图片
11. **话题标签** - 选择话题标签

---

如有其他问题，请参考项目README.md文档。
