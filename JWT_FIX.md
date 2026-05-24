# 🎯 jjwt 版本升级修复指南

## ❌ 问题描述

```
登录失败：NoClassDefFoundError: javax/xml/bind/DatatypeConverter
```

**原因**：jjwt 0.9.1 依赖 JAXB API，Java 9+ 已移除该模块。

## ✅ 解决方案

### 1. 升级 jjwt 版本

在 [pom.xml](file:///C:/Users/zxy/Desktop/java实验2/java zuoye2/backend/pom.xml) 中：

```xml
<properties>
    <jwt.version>0.12.5</jwt.version>  <!-- 从 0.9.1 升级到 0.12.5 -->
</properties>
```

### 2. 更新依赖配置

jjwt 0.12.x 拆分成了多个模块：

```xml
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-api</artifactId>
    <version>${jwt.version}</version>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-impl</artifactId>
    <version>${jwt.version}</version>
    <scope>runtime</scope>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-jackson</artifactId>
    <version>${jwt.version}</version>
    <scope>runtime</scope>
</dependency>
```

### 3. 更新 JwtUtil 类

适配 jjwt 0.12.x 的新 API：

```java
private SecretKey getSigningKey() {
    byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
    return Keys.hmacShaKeyFor(keyBytes);
}

public String createToken(Map<String, Object> claims, String subject) {
    return Jwts.builder()
            .claims(claims)           // 替代 setClaims()
            .subject(subject)         // 替代 setSubject()
            .issuedAt(now)
            .expiration(expirationDate)
            .signWith(getSigningKey()) // 替代 signWith(SignatureAlgorithm, secret)
            .compact();
}

public Claims getClaimsFromToken(String token) {
    return Jwts.parser()
            .verifyWith(getSigningKey())  // 替代 setSigningKey()
            .build()
            .parseSignedClaims(token)     // 替代 parseClaimsJws()
            .getPayload();                // 替代 getBody()
}
```

## 📝 API 变更对比

| jjwt 0.9.x | jjwt 0.12.x |
|------------|-------------|
| `Jwts.builder().setClaims()` | `Jwts.builder().claims()` |
| `Jwts.builder().setSubject()` | `Jwts.builder().subject()` |
| `Jwts.builder().signWith(SignatureAlgorithm, secret)` | `Jwts.builder().signWith(SecretKey)` |
| `Jwts.parser().setSigningKey()` | `Jwts.parser().verifyWith(SecretKey)` |
| `Jwts.parser().parseClaimsJws(token).getBody()` | `Jwts.parser().build().parseSignedClaims(token).getPayload()` |

## 🚀 重新启动

```bash
cd backend
mvn clean install -U
mvn spring-boot:run
```

## ✅ 验证

启动后测试登录接口：

```bash
curl -X POST http://localhost:8080/api/user/login \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"123456"}'
```

成功响应：
```json
{
    "code": 200,
    "message": "success",
    "data": {
        "token": "eyJhbGciOiJIUzUxMiJ9...",
        "userInfo": {...}
    }
}
```

## 📁 修改的文件

| 文件 | 修改内容 |
|------|----------|
| [pom.xml](file:///C:/Users/zxy/Desktop/java实验2/java zuoye2/backend/pom.xml) | 升级 jjwt 版本到 0.12.5 |
| [JwtUtil.java](file:///C:/Users/zxy/Desktop/java实验2/java zuoye2/backend/src/main/java/com/social/post/utils/JwtUtil.java) | 更新 API 调用方式 |

---

**修复完成时间**: 2026年5月16日  
**修复状态**: ✅ 已解决  
**问题原因**: jjwt 0.9.1 与 Java 9+ 不兼容  
**解决方案**: 升级到 jjwt 0.12.5 并更新 API 调用
