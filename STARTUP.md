# 萃栈学习平台 - 本地开发启动指南

## 环境要求

- JDK 1.8+
- MySQL 5.7+ 或 8.0+
- Node.js 14+ (管理端)
- HBuilderX (小程序端)

## 数据库初始化

1. 创建数据库并执行初始化脚本：
```bash
mysql -u root -p < sql/init.sql
```

2. 确认数据库连接信息：
   - 数据库名：`learn_platform`
   - 用户名：`root`
   - 密码：`Cmz123..`（请根据实际情况修改）

## 后端微服务启动

所有微服务已配置 `dev` profile，无需 Nacos 即可本地运行。

### 启动顺序

1. **auth-server** (端口：8801) - 认证服务
2. **user-server** (端口：8802) - 用户服务
3. **question-server** (端口：8803) - 题库服务
4. **note-server** (端口：8804) - 知识库服务
5. **resource-server** (端口：8805) - 资源服务
6. **gateway-server** (端口：8800) - 网关服务（最后启动）

**注意：** Gateway 是 API 网关，负责路由转发和 JWT 认证，需要在其他服务启动后再启动。

### 修改数据库密码（如果需要）

如果数据库密码不是 `Cmz123..`，需要修改以下文件：

- `user-server/src/main/resources/application-dev.yml`
- `question-server/src/main/resources/application-dev.yml`
- `note-server/src/main/resources/application-dev.yml`
- `resource-server/src/main/resources/application-dev.yml`
- `auth-server/src/main/resources/application-dev.yml`

## 管理端启动

```bash
cd admin
npm install
npm run dev
```

访问地址：http://localhost:5173

默认管理员账号：
- 用户名：`admin`
- 密码：`admin123`

## 小程序端启动

使用 HBuilderX 打开 `learn-platform-front` 目录，运行到微信开发者工具。

## 常见问题

### 1. DataSource 配置错误
确保已执行数据库初始化脚本，并且数据库连接信息正确。

### 2. 端口被占用
如果端口被占用，可以在对应的 `application-dev.yml` 中修改端口号。

### 3. Java 编译错误
确保使用 JDK 1.8+ 版本编译项目。

## API 接口测试

启动成功后，可以通过以下地址测试接口：

- Gateway: http://localhost:8800
- User Server: http://localhost:8802
- Question Server: http://localhost:8803
- Note Server: http://localhost:8804
- Resource Server: http://localhost:8805
- Auth Server: http://localhost:8801
