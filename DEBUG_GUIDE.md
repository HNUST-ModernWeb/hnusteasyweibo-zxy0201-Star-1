# 🔍 DEBUG日志调试指南

## 问题描述

启动Spring Boot时出现 `factoryBeanObjectType` 类型转换错误。

## 调试步骤

### 1. 添加DEBUG日志配置

已在 `application.yml` 中添加以下配置：

```yaml
logging:
  level:
    com.social.post: debug
    org.springframework.beans.factory.support: DEBUG
    org.springframework.beans: DEBUG
    org.mybatis: DEBUG
```

### 2. 运行项目查看DEBUG日志

在项目根目录下执行：

```bash
cd backend
mvn clean
mvn spring-boot:run
```

### 3. 查看错误日志

启动失败后，日志中会打印出错的 **Bean名称**。日志格式类似：

```
Error creating bean with name 'xxxMapper' defined in class path resource [...]
```

找到 `[...]` 中的类路径，就是问题所在。

### 4. 常见问题定位

#### 如果是 MyBatis-Plus 的 Mapper

**错误日志示例**:
```
Error creating bean with name 'userMapper' defined in class path resource 
[com/baomidou/mybatisplus/extension/spring/boot/MybatisPlusAutoConfiguration.class]
```

**检查项**:
1. ✅ Mapper接口是否移除了 `@Mapper` 注解
2. ✅ 主启动类是否包含 `@MapperScan` 注解
3. ✅ MyBatis-Plus 版本是否与 Spring Boot 版本兼容

#### 如果是自定义 FactoryBean

**错误日志示例**:
```
Error creating bean with name 'xxxFactoryBean' defined in class path resource
[com/social/post/config/XXXConfig.class]
```

**检查项**:
1. 检查 `factoryBeanObjectType` 配置
2. 确保使用的是 `Class` 类型，不是字符串
3. 检查配置文件中的类型引用

### 5. 快速修复命令

如果确定是MyBatis-Plus问题，执行以下命令清理并重试：

```bash
mvn clean
mvn clean install -U
mvn spring-boot:run
```

### 6. 查看完整堆栈信息

启动时查看完整的异常堆栈，定位具体是哪一行代码出问题：

```
Caused by: org.springframework.beans.ConversionNotSupportedException:
Failed to convert value of type 'java.lang.String' to required type 'java.lang.Class'
for property 'factoryBeanObjectType'
```

### 7. 常见错误模式

#### 模式1: Mapper配置错误
```java
// 错误 ❌
@Mapper
public interface UserMapper { }

// 正确 ✅
public interface UserMapper { }  // 主启动类有 @MapperScan
```

#### 模式2: 配置文件类型错误
```yaml
# 错误 ❌
mybatis-plus:
  type-aliases-package: "com.social.post.entity"  # 字符串形式

# 正确 ✅
mybatis-plus:
  type-aliases-package: com.social.post.entity    # 直接引用
```

#### 模式3: FactoryBean类型设置错误
```java
// 错误 ❌
factoryBean.setFactoryBeanObjectType("com.xxx.Class");  // 字符串

// 正确 ✅
factoryBean.setFactoryBeanObjectType(com.xxx.Class);    // Class对象
```

## 快速排查清单

请按顺序检查：

- [ ] 1. MyBatis-Plus 版本是否 >= 3.5.5
- [ ] 2. 所有Mapper接口是否移除了 `@Mapper` 注解
- [ ] 3. 主启动类是否有 `@MapperScan("com.social.post.mapper")`
- [ ] 4. application.yml 配置是否正确
- [ ] 5. Maven依赖是否完整下载
- [ ] 6. 是否执行了 `mvn clean`

## 获取帮助

如果DEBUG日志显示的是其他Bean的错误，请将完整的错误日志复制到聊天中，我会帮你精确定位问题！

## 日志关键词搜索

在日志中搜索以下关键词快速定位：

```
- "factoryBeanObjectType"
- "Error creating bean"
- "Failed to convert"
- "BeanCreationException"
```

---
