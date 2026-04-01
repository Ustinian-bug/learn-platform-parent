# Gateway 503 错误排查指南

## 已确认的条件
✅ Nacos 已启动
✅ 所有微服务已启动
❌ Gateway 报 503 Service Unavailable

## 可能的原因

### 原因 1：Gateway 未正确连接 Nacos（最可能）

**检查步骤：**

1. **查看 Gateway 启动日志**
   ```
   搜索关键字："nacos"、"discovery"、"registry"
   应该看到：
   - "Connected to nacos"
   - "register service: gateway-server"
   ```

2. **访问 Nacos 控制台**
   ```
   地址：http://localhost:8848/nacos
   用户名：nacos
   密码：nacos
   
   查看「服务管理」→「服务列表」
   应该能看到：
   - auth-server
   - user-server
   - question-server
   - note-server
   - resource-server
   - gateway-server
   ```

3. **检查 Gateway 的 pom.xml**
   Gateway 需要 bootstrap 依赖才能读取 bootstrap.yaml：
   ```xml
   <dependency>
       <groupId>org.springframework.cloud</groupId>
       <artifactId>spring-cloud-starter-bootstrap</artifactId>
   </dependency>
   ```

### 原因 2：微服务未注册到 Nacos

**检查步骤：**

1. **查看各微服务启动日志**
   ```
   应该看到：
   - "Connected to nacos server: 127.0.0.1:8848"
   - "register service: xxx-server successfully"
   ```

2. **检查 Nacos 配置**
   确保 application.yaml 或 bootstrap.yaml 中配置正确：
   ```yaml
   spring:
     cloud:
       nacos:
         discovery:
           server-addr: 127.0.0.1:8848
           username: nacos
           password: nacos
   ```

### 原因 3：Gateway 路由配置问题

**检查 Gateway 日志：**
```
搜索关键字："route"、"mapping"
查看是否有路由加载成功的日志
```

**检查路由配置：**
```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: auth-server
          uri: lb://auth-server  # 确保服务名正确
          predicates:
            - Path=/api/auth/**
```

### 原因 4：Nacos 命名空间或分组不匹配

**检查配置：**
```yaml
spring:
  cloud:
    nacos:
      discovery:
        namespace: public  # 确保命名空间一致
        group: DEFAULT_GROUP  # 确保分组一致
```

## 快速解决方案

### 方案 A：添加 bootstrap 依赖（推荐）

修改 `gateway-server/pom.xml`：

```xml
<dependencies>
    <!-- 添加这个依赖 -->
    <dependency>
        <groupId>org.springframework.cloud</groupId>
        <artifactId>spring-cloud-starter-bootstrap</artifactId>
    </dependency>
    
    <!-- 其他依赖保持不变 -->
</dependencies>
```

然后重启 Gateway。

### 方案 B：合并配置文件

将 `bootstrap.yaml` 的内容合并到 `application-dev.yml`：

```yaml
server:
  port: 8800

spring:
  application:
    name: gateway-server
  cloud:
    nacos:
      discovery:
        server-addr: 127.0.0.1:8848
        username: nacos
        password: nacos
      config:
        server-addr: 127.0.0.1:8848
        username: nacos
        password: nacos
        file-extension: yml
        group: DEFAULT_GROUP
    # ... 其他配置
```

### 方案 C：临时绕过网关（开发环境）

直接使用小程序访问微服务，参考 `README_DEV.md`

## 验证步骤

### 1. 检查 Nacos 控制台

访问：http://localhost:8848/nacos

路径：服务管理 → 服务列表

应该看到以下服务：
- ✅ auth-server (健康实例数：1)
- ✅ user-server (健康实例数：1)
- ✅ question-server (健康实例数：1)
- ✅ note-server (健康实例数：1)
- ✅ resource-server (健康实例数：1)

### 2. 测试 Gateway 健康检查

```bash
curl http://localhost:8800/actuator/health
```

应该返回：
```json
{"status":"UP"}
```

### 3. 测试服务发现

```bash
curl http://localhost:8800/actuator/discoveryInstances/auth-server
```

应该返回 auth-server 的实例信息。

### 4. 测试登录接口

```bash
# 通过 Gateway 调用
curl -X POST http://localhost:8800/api/auth/wxLogin \
  -H "Content-Type: application/json" \
  -d '{"code":"test","nickName":"test","avatarUrl":"test"}'
```

如果还是 503，说明 Gateway 确实找不到 auth-server。

## 常见错误日志

### 错误 1：No servers available for service: auth-server
```
原因：Nacos 中没有找到 auth-server 实例
解决：检查 auth-server 是否启动并连接到 Nacos
```

### 错误 2：Connection refused to Nacos
```
原因：Nacos 未启动或地址配置错误
解决：检查 Nacos 是否运行，server-addr 是否正确
```

### 错误 3：Bootstrap configuration not found
```
原因：缺少 spring-cloud-starter-bootstrap 依赖
解决：添加该依赖或将配置移到 application.yaml
```

## 完整检查清单

- [ ] Nacos 已启动并可访问
- [ ] 所有微服务已启动
- [ ] Gateway 已启动
- [ ] Nacos 控制台能看到所有服务
- [ ] Gateway 添加了 bootstrap 依赖
- [ ] 配置文件中的 Nacos 地址正确
- [ ] 没有端口冲突
- [ ] 防火墙允许访问相关端口

## 如果以上都无效

可以暂时使用直接访问微服务的方式（开发环境）：

修改 `utils/request.js`：
```javascript
const BASE_URL = 'http://localhost:8801' // 直接访问 auth-server
```

这样可以先让小程序跑起来，再慢慢排查 Gateway 的问题。
