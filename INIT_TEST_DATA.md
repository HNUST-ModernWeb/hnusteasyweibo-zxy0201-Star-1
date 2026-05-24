# 📝 测试数据初始化指南

## ❌ 问题原因

数据库初始化脚本中的密码哈希可能不是有效的BCrypt格式。新注册的账号可以正常登录，说明注册流程没问题。

## ✅ 解决方案

### 方法1：使用注册功能创建账号（推荐）

1. 访问注册页面：http://localhost:3000/register
2. 注册新账号（用户名、密码至少6位）
3. 登录使用

### 方法2：重新导入数据库（使用正确的密码）

```sql
-- 登录MySQL
mysql -u root -p

-- 使用数据库
USE social_post;

-- 删除旧的测试用户
DELETE FROM sys_user WHERE username IN ('admin', 'testuser');

-- 插入新用户（密码字段留空或使用明文，首次登录后系统会自动加密）
INSERT INTO `sys_user` (`username`, `password`, `nickname`, `role`, `status`) VALUES
('admin', '123456', '系统管理员', 'admin', 1),
('testuser', '123456', '测试用户', 'user', 1);
```

### 方法3：使用后端API初始化（推荐）

创建一个初始化接口来生成正确的BCrypt密码：

```java
// 在 UserController.java 中添加
@PostMapping("/init-test-users")
public Result<Void> initTestUsers() {
    // 检查是否已存在
    User existAdmin = userService.getUserByUsername("admin");
    if (existAdmin != null) {
        return Result.error("测试用户已存在");
    }
    
    // 创建管理员
    User admin = new User();
    admin.setUsername("admin");
    admin.setPassword(BCrypt.hashpw("123456", BCrypt.gensalt()));
    admin.setNickname("系统管理员");
    admin.setRole("admin");
    admin.setStatus(1);
    userMapper.insert(admin);
    
    // 创建测试用户
    User testuser = new User();
    testuser.setUsername("testuser");
    testuser.setPassword(BCrypt.hashpw("123456", BCrypt.gensalt()));
    testuser.setNickname("测试用户");
    testuser.setRole("user");
    testuser.setStatus(1);
    userMapper.insert(testuser);
    
    return Result.success();
}
```

## 🚀 推荐步骤

```bash
# 1. 启动后端
cd backend
mvn spring-boot:run

# 2. 调用初始化接口（使用curl或Postman）
curl -X POST http://localhost:8080/api/user/init-test-users

# 3. 登录测试
# 用户名: admin 密码: 123456
# 用户名: testuser 密码: 123456
```

## 🔑 测试账号

| 用户名 | 密码 | 角色 |
|--------|------|------|
| `admin` | `123456` | 管理员 |
| `testuser` | `123456` | 普通用户 |

## 📋 验证方法

```sql
-- 检查用户表数据
USE social_post;
SELECT username, password, nickname FROM sys_user;

-- 密码字段应该以 $2a$ 开头（BCrypt格式）
-- 例如: $2a$10$xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
```

---

**说明**: 新注册的账号可以正常登录，说明密码验证逻辑是正确的。问题仅在于初始化数据中的密码哈希格式不正确。使用上述方法重新初始化即可。
