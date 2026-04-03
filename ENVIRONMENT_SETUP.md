# Learn Platform - 环境配置说明

## 🎯 快速开始

### 方式一：JAR 包方式（推荐⭐）

**生产环境和正式部署的标准方式**

#### 1. 构建项目
```bash
mvn clean package -DskipTests
```

#### 2. 复制 JAR 文件
```bash
mkdir jars
cp auth-server/target/*.jar jars/auth-server.jar
cp user-server/target/*.jar jars/user-server.jar
cp question-server/target/*.jar jars/question-server.jar
cp note-server/target/*.jar jars/note-server.jar
cp resource-server/target/*.jar jars/resource-server.jar
cp gateway-server/target/*.jar jars/gateway-server.jar
```

#### 3. 一键启动
```bash
# Linux/Mac
chmod +x startup.sh
./startup.sh              # 开发环境
./startup.sh prod         # 生产环境

# Windows
startup.bat               # 开发环境
startup.bat prod          # 生产环境
```

📖 **详细文档**: [JAR 包启动指南](JAR_STARTUP_GUIDE.md)

---

### 方式二：Maven 方式（开发调试）

**适合本地开发和快速测试**

```bash
# 开发环境
mvn spring-boot:run -pl user-server

# 生产环境
mvn spring-boot:run -pl user-server -Dspring-boot.run.profiles=prod
```

或者在 IDEA 中直接运行各个服务的 Main 类。

## 📁 配置文件结构

每个服务包含三个配置文件：

```
src/main/resources/
├── application.yaml          # 主配置（端口、包名等）
├── application-dev.yml       # 开发环境配置
└── application-prod.yml      # 生产环境配置
```

## 🌍 环境说明

### 开发环境 (dev)
- ✅ SQL 日志输出到控制台
- ✅ 连接本地数据库
- ✅ 使用测试配置
- ✅ 适合本地开发和调试

### 生产环境 (prod)
- ✅ 关闭 SQL 日志（提升性能）
- ✅ 支持环境变量配置
- ✅ 使用生产服务器地址
- ✅ 适合部署到服务器

## 🔐 生产环境配置

### 1. 设置环境变量

**Linux/Mac:**
```bash
export DB_USERNAME=prod_user
export DB_PASSWORD=your_secure_password
export NACOS_SERVER_ADDR=nacos.your-domain.com:8848
export JWT_SECRET=your_jwt_secret_key
export WX_MINIAPP_APPID=wx_your_appid
export WX_MINIAPP_SECRET=wx_your_secret
```

**Windows:**
```batch
set DB_USERNAME=prod_user
set DB_PASSWORD=your_secure_password
set NACOS_SERVER_ADDR=nacos.your-domain.com:8848
set JWT_SECRET=your_jwt_secret_key
set WX_MINIAPP_APPID=wx_your_appid
set WX_MINIAPP_SECRET=wx_your_secret
```

### 2. 启动服务

```bash
./startup.sh prod
```

### 3. 验证

```bash
# 查看日志
tail -f logs/gateway-server.log

# 健康检查
curl http://localhost:8800/actuator/health
```

## 🏷️ 服务端口

| 服务 | 端口 | 说明 |
|------|------|------|
| gateway-server | 8800 | API 网关 |
| auth-server | 8801 | 认证服务 |
| user-server | 8802 | 用户服务 |
| question-server | 8803 | 题目服务 |
| note-server | 8804 | 笔记服务 |
| resource-server | 8805 | 资源服务 |

## 🛠️ 常用命令

### 启动/停止

```bash
# 启动所有服务
./startup.sh              # 开发环境
./startup.sh prod         # 生产环境

# 停止所有服务
./stop.sh
```

### 查看状态

```bash
# 查看进程
ps aux | grep spring-boot

# 查看日志
tail -f logs/gateway-server.log
grep ERROR logs/*.log
```

### IDE 中切换环境

在 IDEA 的 Run Configuration → VM Options 中添加：
```
-Dspring.profiles.active=prod
```

## 📖 详细文档

- **[CONFIG_GUIDE.md](CONFIG_GUIDE.md)** - 完整配置指南
- **[QUICK_REFERENCE.md](QUICK_REFERENCE.md)** - 快速参考手册
- **[CONFIGURATION_CHANGES.md](CONFIGURATION_CHANGES.md)** - 配置变更说明

## ⚠️ 注意事项

1. **数据库密码**: 生产环境必须修改默认密码
2. **JWT Secret**: 生产环境务必使用强密钥
3. **微信配置**: 不要将生产密钥提交到代码仓库
4. **日志管理**: 定期清理 logs 目录下的日志文件

## 🆘 常见问题

### Q1: 如何验证当前使用的配置？
查看启动日志中的这行：
```
The following profiles are active: dev
```

### Q2: 如何在 IDEA 中配置环境变量？
Run Configuration → Environment variables:
```
DB_USERNAME=prod_user;DB_PASSWORD=secure_pass
```

### Q3: 服务启动失败怎么办？
1. 检查端口是否被占用
2. 查看日志文件 `logs/*.log`
3. 确认数据库连接正常
4. 验证环境变量是否正确设置

### Q4: 如何添加新的环境？
复制 `application-dev.yml` 为 `application-test.yml`，修改相应配置即可。

---

**提示**: 更多详细信息请查看 [CONFIG_GUIDE.md](CONFIG_GUIDE.md)
