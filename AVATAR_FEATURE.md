# 🎯 更换头像功能实现指南

## ✅ 功能概述

用户可以在个人中心页面点击头像区域，选择图片文件上传更换头像。

## 🔧 后端实现

### 1. Service 层

**接口**: [UserService.java](file:///C:/Users/zxy/Desktop/java实验2/java zuoye2/backend/src/main/java/com/social/post/service/UserService.java)

```java
User updateAvatar(Long userId, String avatarUrl);
```

**实现**: [UserServiceImpl.java](file:///C:/Users/zxy/Desktop/java实验2/java zuoye2/backend/src/main/java/com/social/post/service/impl/UserServiceImpl.java)

```java
@Override
public User updateAvatar(Long userId, String avatarUrl) {
    User user = userMapper.selectById(userId);
    if (user == null) {
        throw new RuntimeException("用户不存在");
    }
    user.setAvatar(avatarUrl);
    userMapper.updateById(user);
    return userMapper.selectById(userId);
}
```

### 2. Controller 层

**文件**: [UserController.java](file:///C:/Users/zxy/Desktop/java实验2/java zuoye2/backend/src/main/java/com/social/post/controller/UserController.java)

```java
@PostMapping("/avatar")
public Result<Map<String, Object>> uploadAvatar(
        @RequestAttribute Long userId,
        @RequestParam("file") MultipartFile file) {
    // 1. 验证文件
    // 2. 生成唯一文件名
    // 3. 保存文件到服务器
    // 4. 更新用户头像
    // 5. 返回结果
}
```

### 3. API 接口

| 属性 | 值 |
|------|-----|
| **路径** | `/api/user/avatar` |
| **方法** | `POST` |
| **Content-Type** | `multipart/form-data` |
| **认证** | 需要登录 |

**请求参数**:

| 参数 | 类型 | 说明 |
|------|------|------|
| `file` | `MultipartFile` | 头像图片文件 |

**成功响应**:

```json
{
    "code": 200,
    "message": "success",
    "data": {
        "avatar": "http://localhost:8080/uploads/xxx.jpg",
        "user": {...}
    }
}
```

## 🎨 前端实现

### 1. API 模块

**文件**: [user.js](file:///C:/Users/zxy/Desktop/java实验2/java zuoye2/frontend/src/api/user.js)

```javascript
uploadAvatar(file) {
    const formData = new FormData()
    formData.append('file', file)
    return request.post('/user/avatar', formData, {
        headers: {
            'Content-Type': 'multipart/form-data'
        }
    })
}
```

### 2. Profile 页面

**文件**: [Profile.vue](file:///C:/Users/zxy/Desktop/java实验2/java zuoye2/frontend/src/views/Profile.vue)

**功能特点**:
- 点击头像区域触发文件选择
- 支持 jpg、jpeg、png、gif、webp 格式
- 上传成功后实时更新头像显示
- 更新 localStorage 中的用户信息

## 📁 修改的文件

### 后端

| 文件 | 修改内容 |
|------|----------|
| `UserService.java` | 添加 `updateAvatar` 方法 |
| `UserServiceImpl.java` | 实现头像更新逻辑 |
| `UserController.java` | 添加头像上传接口 |

### 前端

| 文件 | 修改内容 |
|------|----------|
| `user.js` | 添加 `uploadAvatar` API |
| `Profile.vue` | 添加头像上传功能和样式 |

## 🚀 使用方式

1. **登录系统**
2. **进入个人中心** → 点击右上角下拉菜单 → 选择"个人中心"
3. **点击头像区域** → 选择本地图片文件
4. **等待上传** → 头像自动更新

## ✅ 功能验证

### 测试步骤

1. 启动后端服务
2. 启动前端服务
3. 登录测试账号（testuser / 123456）
4. 进入个人中心
5. 点击头像上传图片
6. 验证：
   - ✅ 图片上传成功
   - ✅ 头像实时更新
   - ✅ localStorage 用户信息更新
   - ✅ 刷新页面头像保持不变

### 测试用例

| 场景 | 预期结果 |
|------|----------|
| 上传有效图片 | 上传成功，头像更新 |
| 上传非图片文件 | 提示"只支持图片格式" |
| 不上传文件直接提交 | 提示"请选择要上传的图片" |
| 上传超大图片 | 服务端限制（10MB） |

---

**功能状态**: ✅ 已实现  
**最后更新**: 2026年5月16日  
**作者**: 系统自动生成
