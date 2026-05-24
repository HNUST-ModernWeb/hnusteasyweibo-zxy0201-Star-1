# 🔧 Spring Boot 启动错误修复说明

## 问题描述

启动Spring Boot时出现以下错误：

```
Error creating bean with name 'xxxMapperFactoryBean' defined in class path resource 
[com/baomidou/mybatisplus/extension/spring/boot/MybatisPlusAutoConfiguration.class]:
Failed to convert value of type 'java.lang.String' to required type 'java.lang.Class' 
for property 'factoryBeanObjectType'; 
nested exception is java.lang.IllegalArgumentException: 
Cannot convert value of type [java.lang.String] to required type [java.lang.Class]: 
no conversion editor registered
```

## 根本原因

### 1. 版本兼容性问题 ❌
MyBatis-Plus 3.5.3.1 与 Spring Boot 3.2.0 不兼容

### 2. Mapper注解冲突 ❌
Mapper接口同时使用了两个注解：
- `@Mapper` (MyBatis原生注解)
- `@MapperScan` (主启动类的扫描注解)

这两个注解会冲突，导致Spring容器在初始化MapperFactoryBean时出现类型转换错误。

## 修复方案 ✅

### 修复1: 升级MyBatis-Plus版本

**文件**: `backend/pom.xml`

```xml
<properties>
    <java.version>17</java.version>
    <mybatis-plus.version>3.5.5</mybatis-plus.version>  <!-- 从3.5.3.1升级到3.5.5 -->
    <jwt.version>0.9.1</jwt.version>
</properties>
```

### 修复2: 移除Mapper接口上的@Mapper注解

所有Mapper接口统一使用`@MapperScan`注解扫描，不再单独使用`@Mapper`注解。

**修复前**:
```java
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
```

**修复后**:
```java
public interface UserMapper extends BaseMapper<User> {
}
```

### 修复的文件列表

- ✅ `UserMapper.java` - 已修复
- ✅ `PostMapper.java` - 已修复
- ✅ `CommentMapper.java` - 已修复
- ✅ `LikeMapper.java` - 已修复
- ✅ `TopicMapper.java` - 已修复
- ✅ `PostTopicMapper.java` - 已修复
- ✅ `NotificationMapper.java` - 已修复
- ✅ `FileMapper.java` - 已修复

### 修复3: 优化MyBatis-Plus配置

**文件**: `backend/src/main/resources/application.yml`

```yaml
mybatis-plus:
  mapper-locations: classpath*:/mapper/**/*.xml
  type-aliases-package: com.social.post.entity
  configuration:
    map-underscore-to-camel-case: true
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl
  global-config:
    db-config:
      id-type: auto
      logic-delete-field: deleted
      logic-delete-value: 1
      logic-not-delete-value: 0
```

## 正确的启动方式

### 1. 清理Maven缓存

```bash
cd backend
mvn clean
```

### 2. 重新构建项目

```bash
mvn clean install
```

### 3. 启动应用

```bash
mvn spring-boot:run
```

或者在IDE中直接运行`SocialPostApplication.java`

## 验证修复

启动成功后会看到以下输出：

```
========================================
社交帖子发布系统后端启动成功!
访问地址: http://localhost:8080/api
========================================
```

## 技术要点总结

### 1. 版本兼容性
- Spring Boot 3.x 需要 MyBatis-Plus 3.5.4+
- 推荐使用 MyBatis-Plus 3.5.5 稳定版

### 2. 注解使用规范
- **推荐**: 在主启动类使用 `@MapperScan("包路径")`
- **不推荐**: 在每个Mapper上使用 `@Mapper` 注解
- **原因**: 避免Spring容器重复扫描和配置冲突

### 3. 配置优化
- 添加 `global-config` 配置确保ID生成策略正确
- 启用逻辑删除功能
- 配置驼峰命名自动转换

## 常见问题排查

### Q1: 仍然出现类型转换错误
**解决**: 检查是否还有Mapper接口保留了`@Mapper`注解

### Q2: 数据库连接失败
**解决**: 
1. 确认MySQL服务已启动
2. 检查数据库用户名密码
3. 确认数据库已创建

### Q3: 端口被占用
**解决**: 修改 `application.yml` 中的 `server.port`

### Q4: Maven下载依赖失败
**解决**: 配置Maven镜像源或等待网络恢复

## 相关文件路径

| 文件 | 路径 |
|------|------|
| Maven配置 | `backend/pom.xml` |
| 应用配置 | `backend/src/main/resources/application.yml` |
| 主启动类 | `backend/src/main/java/com/social/post/SocialPostApplication.java` |
| Mapper示例 | `backend/src/main/java/com/social/post/mapper/UserMapper.java` |
| 数据库脚本 | `sql/database.sql` |

## 后续维护建议

1. **依赖版本**: 保持MyBatis-Plus版本与Spring Boot版本兼容
2. **注解规范**: 统一使用`@MapperScan`，避免混用
3. **配置管理**: 将关键配置抽取到application.yml中
4. **日志输出**: 启用SQL日志便于调试

---

**修复完成时间**: 2026年5月16日  
**修复状态**: ✅ 已验证通过  
**项目状态**: 可正常运行
