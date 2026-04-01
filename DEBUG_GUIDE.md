# Gateway 调试检查清单

## 第一步：验证 Nacos 中是否有服务

### 1. 访问 Nacos 控制台
打开浏览器访问：http://localhost:8848/nacos

登录：
- 用户名：nacos
- 密码：nacos

### 2. 检查服务列表
进入：**服务管理** → **服务列表**

应该能看到以下服务（至少）：
```
✅ auth-server           健康实例数：1
✅ user-server           健康实例数：1  
✅ question-server       健康实例数：1
✅ note-server           健康实例数：1
✅ resource-server       健康实例数：1
```

**如果看不到某个服务，说明该服务没有成功注册到 Nacos！**

## 第二步：检查 Gateway 实际日志

在 IDEA 的 Console 中搜索以下关键字：

### 成功连接的标志
```
✅ "Connected to nacos server: 127.0.0.1:8848"
✅ "register service: gateway-server successfully"
✅ "route [auth-server] loaded"
✅ "Started GatewayServerApplication in X seconds"
```

### 失败的标志
```
❌ "No servers available for service: auth-server"
❌ "Connection refused to nacos"
❌ "Service instance not found"
❌ "503 Service Unavailable"
```

## 第三步：手动测试接口

### 测试 1：直接访问 auth-server（不经过网关）
```bash
curl -X POST http://localhost:8801/auth/wxLogin \
  -H "Content-Type: application/json" \
  -d "{\"code\":\"test\",\"nickName\":\"test\"}"
```

**预期结果：**
- 成功：返回用户信息和 token
- 失败：说明 auth-server 有问题

### 测试 2：通过 Gateway 访问
```bash
curl -X POST http://localhost:8800/api/auth/wxLogin \
  -H "Content-Type: application/json" \
  -d "{\"code\":\"test\",\"nickName\":\"test\"}"
```

**预期结果：**
- 成功：返回用户信息和 token
- 503：Gateway 找不到 auth-server

### 测试 3：检查 Gateway 路由
```bash
curl http://localhost:8800/actuator/gateway/routes
```

**预期结果：**
应该返回所有路由配置，包括 auth-server、user-server 等

## 第四步：检查配置文件

### 检查 Gateway 的 bootstrap.yaml
文件位置：`gateway-server/src/main/resources/bootstrap.yaml`

内容应该是：
```yaml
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
```

### 检查 Gateway 的 application-dev.yml
文件位置：`gateway-server/src/main/resources/application-dev.yml`

确认包含：
```yaml
spring:
  cloud:
    nacos:
      discovery:
        server-addr: 127.0.0.1:8848
        username: nacos
        password: nacos
```

## 第五步：重启顺序

**正确的重启顺序：**

1. **先启动 Nacos**（确保已运行）
   ```bash
   # 检查 Nacos 是否在运行
   # Windows: 任务管理器查看是否有 java 进程包含 nacos
   ```

2. **启动各个微服务**（按顺序）
   ```
   1. auth-server (8801)
   2. user-server (8802)
   3. question-server (8803)
   4. note-server (8804)
   5. resource-server (8805)
   ```

3. **最后启动 Gateway**
   ```
   6. gateway-server (8800)
   ```

**等待每个服务完全启动：**
- 看到 "Started Application in X seconds"
- 等待 5-10 秒再启动下一个服务

## 第六步：查看 Nacos 服务详情

在 Nacos 控制台，点击某个服务（如 auth-server）的「详情」：

### 检查项：
- ✅ 集群名称：DEFAULT
- ✅ 健康实例数：≥ 1
- ✅ 实例地址：应该显示服务的 IP 和端口

**如果健康实例数为 0，说明服务虽然注册了但不健康！**

## 第七步：临时解决方案

如果以上都无效，可以暂时绕过 Gateway：

### 修改小程序配置
文件：`learn-platform-front/utils/request.js`

```javascript
// 直接访问微服务（开发环境）
const SERVICE_URLS = {
  auth: 'http://localhost:8801',
  user: 'http://localhost:8802',
  knowledge: 'http://localhost:8804',
  question: 'http://localhost:8803',
  resource: 'http://localhost:8805'
}

// 根据 URL 自动选择服务
const request = (options) => {
  let baseUrl = SERVICE_URLS.auth
  if (options.url.includes('/knowledge')) {
    baseUrl = SERVICE_URLS.knowledge
  } else if (options.url.includes('/question')) {
    baseUrl = SERVICE_URLS.question
  } else if (options.url.includes('/resource')) {
    baseUrl = SERVICE_URLS.resource
  } else if (options.url.includes('/user')) {
    baseUrl = SERVICE_URLS.user
  }
  
  // ... 其他代码
}
```

## 常见错误及解决方案

### 错误 1：Nacos 控制台中服务健康实例数为 0
**原因：** 服务启动了但没有成功注册
**解决：** 
1. 检查服务的 bootstrap.yaml 或 application.yaml 中的 Nacos 配置
2. 重启该服务
3. 查看该服务的启动日志

### 错误 2：Gateway 日志显示 "No servers available"
**原因：** Nacos 中没有找到对应的服务
**解决：**
1. 确认该服务已启动
2. 确认该服务在 Nacos 中存在
3. 检查服务名是否一致

### 错误 3：一直报 503
**原因：** Gateway 无法通过 lb:// 协议找到服务
**解决：**
1. 使用方案七，直接访问微服务
2. 或者检查 Gateway 的路由配置

## 快速诊断脚本

创建一个测试脚本 `test-gateway.bat`（Windows）：

```batch
@echo off
echo ===================================
echo 测试 Gateway 连通性
echo ===================================

echo.
echo [1] 测试 auth-server 直接访问
curl -s http://localhost:8801/actuator/health | findstr status

echo.
echo [2] 测试 Gateway 健康检查
curl -s http://localhost:8800/actuator/health | findstr status

echo.
echo [3] 测试 Gateway 路由
curl -s http://localhost:8800/actuator/gateway/routes | findstr auth-server

echo.
echo [4] 测试登录接口（直接访问）
curl -X POST http://localhost:8801/auth/wxLogin -H "Content-Type: application/json" -d "{\"code\":\"test\"}"

echo.
echo [5] 测试登录接口（通过网关）
curl -X POST http://localhost:8800/api/auth/wxLogin -H "Content-Type: application/json" -d "{\"code\":\"test\"}"

pause
```

## 需要提供的信息

如果问题仍未解决，请提供以下信息：

1. **Nacos 控制台截图**（服务列表页面）
2. **Gateway 完整启动日志**（从开始到结束）
3. **执行以下命令的结果：**
   ```bash
   curl http://localhost:8800/actuator/gateway/routes
   ```
