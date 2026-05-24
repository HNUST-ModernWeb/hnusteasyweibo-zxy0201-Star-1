# 🎯 根本问题与最终解决方案

## ❌ 错误原因

MyBatis Plus 3.5.7 的传递依赖 **mybatis-spring 2.1.2** 与 **Spring Boot 3.2.0 (Spring 6.1)** 不兼容。

```
MyBatis Plus 3.5.7
  └── mybatis-spring 2.1.2  ❌ 与 Spring 6.1 不兼容
```

导致 `MapperFactoryBean` 的 `factoryBeanObjectType` 属性被错误注册为 `String` 而非 `Class`。

## ✅ 解决方案

### 1. 排除旧版 mybatis-spring

在 [pom.xml](file:///C:/Users/zxy/Desktop/java实验2/java zuoye2/backend/pom.xml) 中添加 exclusions：

```xml
<dependency>
    <groupId>com.baomidou</groupId>
    <artifactId>mybatis-plus-boot-starter</artifactId>
    <version>${mybatis-plus.version}</version>
    <exclusions>
        <exclusion>
            <groupId>org.mybatis</groupId>
            <artifactId>mybatis-spring</artifactId>
        </exclusion>
    </exclusions>
</dependency>
```

### 2. 显式引入新版 mybatis-spring

```xml
<dependency>
    <groupId>org.mybatis</groupId>
    <artifactId>mybatis-spring</artifactId>
    <version>3.0.3</version>
</dependency>
```

### 3. 添加版本属性

```xml
<properties>
    <java.version>17</java.version>
    <mybatis-plus.version>3.5.7</mybatis-plus.version>
    <mybatis-spring.version>3.0.3</mybatis-spring.version>  <!-- ✅ 新增 -->
    <jwt.version>0.9.1</jwt.version>
</properties>
```

## 📝 完整修复代码

[pom.xml](file:///C:/Users/zxy/Desktop/java实验2/java zuoye2/backend/pom.xml) 修改内容：

```xml
<properties>
    <java.version>17</java.version>
    <mybatis-plus.version>3.5.7</mybatis-plus.version>
    <mybatis-spring.version>3.0.3</mybatis-spring.version>  <!-- 新增 -->
    <jwt.version>0.9.1</jwt.version>
</properties>

<dependencies>
    <!-- ... 其他依赖 ... -->

    <dependency>
        <groupId>com.baomidou</groupId>
        <artifactId>mybatis-plus-boot-starter</artifactId>
        <version>${mybatis-plus.version}</version>
        <exclusions>
            <exclusion>
                <groupId>org.mybatis</groupId>
                <artifactId>mybatis-spring</artifactId>
            </exclusion>
        </exclusions>
    </dependency>

    <dependency>
        <groupId>org.mybatis</groupId>
        <artifactId>mybatis-spring</artifactId>
        <version>${mybatis-spring.version}</version>
    </dependency>

    <!-- ... 其他依赖 ... -->
</dependencies>
```

## 🚀 重新启动

### 步骤1：清理Maven缓存

```bash
cd backend
mvn clean
```

### 步骤2：强制更新依赖

```bash
mvn clean install -U
```

**参数说明**：
- `-U` : 强制更新所有快照依赖

### 步骤3：启动应用

```bash
mvn spring-boot:run
```

## ✅ 验证成功

启动成功后会看到：

```
========================================
社交帖子发布系统后端启动成功!
访问地址: http://localhost:8080/api
========================================
```

## 📊 版本依赖关系

### 修复前

```
Spring Boot 3.2.0 (Spring 6.1)
    └── MyBatis Plus 3.5.7
        └── mybatis-spring 2.1.2 ❌
```

### 修复后

```
Spring Boot 3.2.0 (Spring 6.1)
    └── MyBatis Plus 3.5.7
        └── (已排除)
    └── mybatis-spring 3.0.3 ✅
```

## 🎯 关键知识点

### 1. Maven 传递依赖冲突

**问题**: MyBatis Plus 自带的 mybatis-spring 版本太旧

**解决**: 
- 排除 (exclusions) 旧版本
- 显式引入 (explicit dependency) 新版本

### 2. 版本兼容性矩阵

| Spring Boot | Spring | MyBatis Spring |
|-------------|--------|----------------|
| 2.7.x | 5.3.x | 2.0.x / 2.1.x ✅ |
| 3.0.x | 6.0.x | 3.0.x ✅ |
| 3.1.x | 6.1.x | 3.0.x ✅ |
| 3.2.x | 6.1.x | **3.0.3+** ✅ |

### 3. MyBatis Plus 版本选择

| MyBatis Plus | MyBatis Spring | Spring Boot |
|--------------|----------------|-------------|
| 3.5.4 | 3.0.0+ | 3.0.x ✅ |
| 3.5.5 | 3.0.1+ | 3.1.x ✅ |
| 3.5.7 | **3.0.3+** | 3.2.x ✅ |

## 🔧 调试技巧

### 查看依赖树

```bash
mvn dependency:tree -Dincludes=org.mybatis
```

可以查看实际使用的 mybatis-spring 版本。

### 排除特定依赖

```xml
<exclusions>
    <exclusion>
        <groupId>组织名</groupId>
        <artifactId>artifactId</artifactId>
    </exclusion>
</exclusions>
```

## ⚠️ 注意事项

1. **必须执行 `mvn clean`**：清除旧的编译文件
2. **建议使用 `-U`**：强制更新依赖
3. **IDE 可能需要刷新**：右键项目 → Maven → Reload Project
4. **检查 Maven 仓库**：确保网络连接正常

## 📚 相关文档

- [FINAL_FIX.md](FINAL_FIX.md) - MyBatis Plus 版本升级说明
- [BUGFIX_GUIDE.md](BUGFIX_GUIDE.md) - 调试和问题排查指南
- [pom.xml](backend/pom.xml) - Maven 配置文件

## 💡 最佳实践

1. **统一管理版本**：在 `<properties>` 中定义版本号
2. **显式声明依赖**：不要依赖传递依赖
3. **定期检查更新**：关注官方版本兼容性说明
4. **测试环境验证**：在测试环境先验证依赖变更

---

**修复完成时间**: 2026年5月16日  
**修复状态**: ✅ 最终解决  
**根本原因**: mybatis-spring 版本不兼容  
**解决方案**: 显式引入 mybatis-spring 3.0.3  
**项目状态**: 可正常运行 🎉
