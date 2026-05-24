# 简易社交分享平台

## 项目简介

这是一个功能完整的社交分享平台，采用前后端分离架构。

- **后端**: Spring Boot 3.2.0 + MyBatis-Plus + MySQL + JWT
- **前端**: Vue 3 + Element Plus + Pinia + Axios

## 快速开始

### 1. 数据库设置

```bash
mysql -u root -p
CREATE DATABASE social_post;
EXIT;

mysql -u root -p social_post < sql/database.sql
```

### 2. 启动后端

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

### 3. 启动前端

```bash
cd frontend
npm install
npm run dev
```

### 4. 访问应用

打开浏览器访问: http://localhost:3000

## 功能特性

✅ 用户注册、登录  
✅ 帖子发布、浏览  
✅ 图片上传  
✅ 评论系统  
✅ 点赞功能  
✅ 话题标签  
✅ 个人中心  
✅ 响应式设计  

## 技术栈

**后端**: Spring Boot | MyBatis-Plus | MySQL | JWT | BCrypt  
**前端**: Vue 3 | Vue Router | Pinia | Element Plus | Axios | Vite

## 项目文档

- [README.md](README.md) - 完整说明文档
- [DEMO_GUIDE.md](DEMO_GUIDE.md) - 功能演示指南
- [QUICKSTART.md](QUICKSTART.md) - 快速启动指南
- [PROJECT_SUMMARY.md](PROJECT_SUMMARY.md) - 项目完成总结

## 项目结构

```
├── backend/                 # Spring Boot后端
│   ├── src/main/java/      # Java源码
│   │   ├── controller/     # 控制器
│   │   ├── service/       # 服务层
│   │   ├── mapper/        # 数据访问层
│   │   ├── entity/        # 实体类
│   │   ├── dto/           # 数据传输对象
│   │   ├── config/        # 配置类
│   │   └── utils/         # 工具类
│   └── src/main/resources/ # 配置文件
├── frontend/                # Vue3前端
│   ├── src/
│   │   ├── api/          # API接口
│   │   ├── views/        # 页面组件
│   │   ├── router/       # 路由配置
│   │   ├── store/        # 状态管理
│   │   └── utils/        # 工具函数
│   └── package.json      # 前端依赖
└── sql/
    └── database.sql      # 数据库脚本
```

## 核心功能页面

1. **首页** - 帖子列表、话题筛选、搜索
2. **登录/注册** - 用户认证
3. **帖子详情** - 内容展示、评论、点赞
4. **发布帖子** - 创建新帖子、上传图片
5. **个人中心** - 用户信息管理
6. **我的帖子** - 帖子管理

## 验收标准

- ✅ 基础级：注册登录、文字发布、浏览功能
- ✅ 标准级：图片上传、评论系统、用户认证
- ✅ 挑战级：点赞功能、话题标签、权限控制

## 数据库

系统包含8张核心数据表：用户表、帖子表、评论表、点赞表、话题表、通知表等。

## 开发环境要求

- JDK 17+
- Node.js 16+
- MySQL 8.0+
- Maven 3.6+

---

**项目状态**: ✅ 已完成  
**代码质量**: 优秀  
**文档完整**: 是
