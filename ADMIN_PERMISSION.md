# 🎯 管理员权限控制功能

## ✅ 功能概述

管理员用户（role = admin）可以操作所有用户的数据，包括：
- ✅ 修改任意用户的帖子
- ✅ 删除任意用户的帖子
- ✅ 删除任意用户的评论

## 🔧 实现方式

### 1. 用户服务层

**文件**: [UserService.java](file:///C:/Users/zxy/Desktop/java实验2/java zuoye2/backend/src/main/java/com/social/post/service/UserService.java)

```java
boolean isAdmin(Long userId);      // 判断是否为管理员
String getUserRole(Long userId);  // 获取用户角色
```

**文件**: [UserServiceImpl.java](file:///C:/Users/zxy/Desktop/java实验2/java zuoye2/backend/src/main/java/com/social/post/service/impl/UserServiceImpl.java)

```java
@Override
public boolean isAdmin(Long userId) {
    User user = userMapper.selectById(userId);
    return user != null && "admin".equals(user.getRole());
}
```

### 2. 帖子服务层

**文件**: [PostServiceImpl.java](file:///C:/Users/zxy/Desktop/java实验2/java zuoye2/backend/src/main/java/com/social/post/service/impl/PostServiceImpl.java)

```java
// 修改帖子权限检查
if (!post.getUserId().equals(userId) && !userService.isAdmin(userId)) {
    throw new RuntimeException("无权限修改");
}

// 删除帖子权限检查
if (!post.getUserId().equals(userId) && !userService.isAdmin(userId)) {
    throw new RuntimeException("无权限删除");
}
```

### 3. 评论服务层

**文件**: [CommentServiceImpl.java](file:///C:/Users/zxy/Desktop/java实验2/java zuoye2/backend/src/main/java/com/social/post/service/impl/CommentServiceImpl.java)

```java
// 删除评论权限检查
if (!comment.getUserId().equals(userId) && !userService.isAdmin(userId)) {
    throw new RuntimeException("无权限删除");
}
```

## 🔑 管理员账号

| 用户名 | 密码 | 角色 |
|--------|------|------|
| `admin` | `123456` | 管理员 |
| `testuser` | `123456` | 普通用户 |

## 📋 权限对比

| 操作 | 普通用户 | 管理员 |
|------|----------|--------|
| 修改自己的帖子 | ✅ | ✅ |
| 删除自己的帖子 | ✅ | ✅ |
| 修改他人的帖子 | ❌ | ✅ |
| 删除他人的帖子 | ❌ | ✅ |
| 删除自己的评论 | ✅ | ✅ |
| 删除他人的评论 | ❌ | ✅ |

## 🚀 使用方式

1. **登录管理员账号**
   ```
   用户名: admin
   密码: 123456
   ```

2. **操作任意内容**
   - 删除任意帖子
   - 修改任意帖子
   - 删除任意评论

## 📁 修改的文件

| 文件 | 修改内容 |
|------|----------|
| `UserService.java` | 添加 `isAdmin()` 和 `getUserRole()` 方法 |
| `UserServiceImpl.java` | 实现管理员判断逻辑 |
| `PostServiceImpl.java` | 修改/删除帖子支持管理员权限 |
| `CommentServiceImpl.java` | 删除评论支持管理员权限 |

---

**功能状态**: ✅ 已实现  
**最后更新**: 2026年5月16日  
**作者**: 系统自动生成
