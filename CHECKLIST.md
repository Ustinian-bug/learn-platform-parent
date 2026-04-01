# 快速启动检查清单 ✅

## 启动前检查

### 1. 数据库准备
- [ ] MySQL 服务已启动
- [ ] 已执行 `sql/init.sql` 初始化脚本
- [ ] 数据库连接信息正确（默认：root / Cmz123..）
- [ ] 数据库名：learn_platform

### 2. 后端微服务配置
所有服务的配置文件已更新，使用 `application-dev.yml` 本地开发配置。

**需要修改密码的情况：**
如果数据库密码不是 `Cmz123..`，需要修改以下文件中的密码：
- gateway-server/src/main/resources/application-dev.yml
- auth-server/src/main/resources/application-dev.yml
- user-server/src/main/resources/application-dev.yml
- question-server/src/main/resources/application-dev.yml
- note-server/src/main/resources/application-dev.yml
- resource-server/src/main/resources/application-dev.yml

### 3. 启动顺序（重要！）

```
第 1 步：auth-server (8801)     ← 先启动认证服务
第 2 步：user-server (8802)     ← 用户服务
第 3 步：question-server (8803) ← 题库服务
第 4 步：note-server (8804)     ← 知识库服务
第 5 步：resource-server (8805) ← 资源服务
第 6 步：gateway-server (8800)  ← 最后启动网关
```

### 4. 验证服务启动成功

检查每个服务的日志，确认出现以下信息：
```
Started Application in X.XXX seconds
Tomcat started on port(s): xxxx (http) with context path ''
```

### 5. 测试接口连通性

启动成功后，依次测试：

**Gateway 网关（统一入口）**
```bash
# 登录接口
POST http://localhost:8800/api/auth/login
{
  "username": "admin",
  "password": "admin123"
}

# 获取用户列表（需要 Token）
GET http://localhost:8800/api/user/list?pageNum=1&pageSize=10
Authorization: Bearer <your_token>
```

**直接访问微服务（绕过网关）**
```bash
GET http://localhost:8802/user/list
GET http://localhost:8803/question/list
GET http://localhost:8804/knowledge/list
GET http://localhost:8805/resource/list
```

### 6. 前端应用启动

**管理端**
```bash
cd admin
npm install
npm run dev
# 访问：http://localhost:5173
```

**小程序端**
- 使用 HBuilderX 打开 learn-platform-front
- 运行到微信开发者工具

## 常见问题排查

### ❌ Gateway 启动失败 - DataSource 错误
**原因：** Gateway 也需要数据库配置用于 JWT 验证
**解决：** 确保 gateway-server 的 application-dev.yml 包含正确的数据库配置

### ❌ 端口被占用
**解决：** 修改对应服务的 application-dev.yml 中的 server.port

### ❌ 无法连接数据库
**检查：**
1. MySQL 服务是否运行
2. 数据库密码是否正确
3. 数据库 learn_platform 是否存在
4. 防火墙是否阻止 3306 端口

### ❌ 微服务之间无法通信
**解决：**
1. 确保所有服务都已启动
2. 检查 Nacos 是否运行（如果使用）
3. 本地开发模式下，确保各服务能直接访问数据库

## 成功标志 ✅

所有服务正常启动后，你应该能看到：

1. ✅ 6 个微服务全部启动成功
2. ✅ Gateway 可以正常转发请求
3. ✅ 管理端可以登录并访问
4. ✅ 小程序端可以正常显示数据

---

**提示：** 建议按照推荐顺序启动服务，Gateway 一定要在其他服务都启动完成后再启动！
