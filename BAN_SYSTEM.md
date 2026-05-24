# 🎯 账号封禁系统

## ✅ 功能概述

管理员可以封禁/解封普通用户账号，被封禁的用户将无法登录系统。

## 🔧 API接口

### 1. 获取用户列表（管理员专用）

**请求**: `GET /api/user/list`

**响应**:
```json
{
    "code": 200,
    "message": "success",
    "data": [
        {
            "id": 1,
            "username": "admin",
            "nickname": "系统管理员",
            "role": "admin",
            "status": 1,
            "avatar": null
        },
        {
            "id": 2,
            "username": "testuser",
            "nickname": "测试用户",
            "role": "user",
            "status": 1,
            "avatar": null
        }
    ]
}
```

### 2. 封禁用户

**请求**: `POST /api/user/ban/{userId}`

**响应**:
```json
{
    "code": 200,
    "message": "success",
    "data": {
        "id": 2,
        "username": "testuser",
        "status": 0
    }
}
```

### 3. 解封用户

**请求**: `POST /api/user/unban/{userId}`

**响应**:
```json
{
    "code": 200,
    "message": "success",
    "data": {
        "id": 2,
        "username": "testuser",
        "status": 1
    }
}
```

## 🔒 权限控制

| 操作 | 普通用户 | 管理员 |
|------|----------|--------|
| 获取用户列表 | ❌ | ✅ |
| 封禁用户 | ❌ | ✅ |
| 解封用户 | ❌ | ✅ |
| 封禁管理员 | ❌ | ❌ |

## 📋 封禁规则

1. **只有管理员可以封禁用户**
2. **不能封禁其他管理员账号**（防止误操作）
3. **封禁后用户状态变为0**（status=0）
4. **被封禁用户无法登录**（登录时提示"用户已被禁用"）
5. **管理员可以随时解封用户**

## 📁 修改的文件

| 文件 | 修改内容 |
|------|----------|
| `UserService.java` | 添加 `banUser()`, `unbanUser()`, `getAllUsers()` |
| `UserServiceImpl.java` | 实现封禁逻辑 |
| `UserController.java` | 添加封禁/解封API接口 |

## 🔑 管理员账号

| 用户名 | 密码 |
|--------|------|
| `admin` | `123456` |

## 🚀 使用示例

```bash
# 获取用户列表
curl -X GET http://localhost:8080/api/user/list \
  -H "Authorization: Bearer <token>"

# 封禁用户（userId=2）
curl -X POST http://localhost:8080/api/user/ban/2 \
  -H "Authorization: Bearer <token>"

# 解封用户（userId=2）
curl -X POST http://localhost:8080/api/user/unban/2 \
  -H "Authorization: Bearer <token>"
```

---

**功能状态**: ✅ 已实现  
**最后更新**: 2026年5月16日  
**作者**: 系统自动生成
