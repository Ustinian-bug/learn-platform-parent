# Learn Platform 配置说明

## 📁 配置文件结构

每个服务模块包含以下配置文件：

```
src/main/resources/
├── application.yaml          # 主配置文件（包含端口、包名等固定配置）
├── application-dev.yml       # 开发环境配置
└── application-prod.yml      # 生产环境配置
```

## 🚀 快速启动

### 1. 开发环境启动（默认）

直接启动即可，默认使用 `application-dev.yml` 配置：

```bash
# Windows
mvn spring-boot:run

# 或者直接运行 jar
java -jar target/xxx-server.jar
```

### 2. 生产环境启动

通过命令行参数指定环境：

```bash
# Maven 方式
mvn spring-boot:run -Dspring-boot.run.profiles=prod

# Jar 包方式
java -jar target/xxx-server.jar --spring.profiles.active=prod
```

## ⚙️ 配置说明

### application.yaml（主配置）
- **server.port**: 服务端口
- **spring.application.name**: 服务名称
- **mybatis-plus.mapper-locations**: MyBatis Mapper 位置
- **spring.jackson**: 日期时间格式化

### application-dev.yml（开发环境）
- ✅ 开启 SQL 日志输出
- ✅ 使用本地数据库
- ✅ 使用本地 Nacos（可选）
- ✅ 开发环境的 JWT 和微信配置

### application-prod.yml（生产环境）
- ✅ 关闭 SQL 日志
- ✅ 支持环境变量覆盖配置
- ✅ 生产环境的数据库、Nacos 地址
- ✅ 生产环境的密钥配置

## 🔐 生产环境变量

可以通过环境变量覆盖生产环境配置：

```bash
# 数据库配置
export DB_USERNAME=your_db_user
export DB_PASSWORD=your_db_password

# Nacos 配置
export NACOS_SERVER_ADDR=your-nacos-host:8848
export NACOS_USERNAME=nacos
export NACOS_PASSWORD=nacos

# JWT 配置
export JWT_SECRET=your-jwt-secret-key

# 微信小程序配置
export WX_MINIAPP_APPID=your-appid
export WX_MINIAPP_SECRET=your-secret
```

## 📝 各服务端口

| 服务名称 | 端口号 | 说明 |
|---------|--------|------|
| gateway-server | 8800 | API 网关 |
| auth-server | 8801 | 认证服务 |
| user-server | 8802 | 用户服务 |
| question-server | 8803 | 题目服务 |
| note-server | 8804 | 笔记服务 |
| resource-server | 8805 | 资源服务 |

## 🎯 一键切换环境脚本

### Windows (startup.bat)
```batch
@echo off
set ENV=%1
if "%ENV%"=="" set ENV=dev

echo 启动环境：%ENV%
echo ====================

cd gateway-server
start "Gateway Server" cmd /k "mvn spring-boot:run -Dspring-boot.run.profiles=%ENV%"

cd ..\auth-server
start "Auth Server" cmd /k "mvn spring-boot:run -Dspring-boot.run.profiles=%ENV%"

cd ..\user-server
start "User Server" cmd /k "mvn spring-boot:run -Dspring-boot.run.profiles=%ENV%"

cd ..\question-server
start "Question Server" cmd /k "mvn spring-boot:run -Dspring-boot.run.profiles=%ENV%"

cd ..\note-server
start "Note Server" cmd /k "mvn spring-boot:run -Dspring-boot.run.profiles=%ENV%"

cd ..\resource-server
start "Resource Server" cmd /k "mvn spring-boot:run -Dspring-boot.run.profiles=%ENV%"

echo 所有服务已启动！
pause
```

### Linux/Mac (startup.sh)
```bash
#!/bin/bash

ENV=${1:-dev}

echo "启动环境：$ENV"
echo "===================="

cd gateway-server
nohup mvn spring-boot:run -Dspring-boot.run.profiles=$ENV > ../logs/gateway.log 2>&1 &
echo "Gateway Server 已启动"

cd ../auth-server
nohup mvn spring-boot:run -Dspring-boot.run.profiles=$ENV > ../logs/auth.log 2>&1 &
echo "Auth Server 已启动"

cd ../user-server
nohup mvn spring-boot:run -Dspring-boot.run.profiles=$ENV > ../logs/user.log 2>&1 &
echo "User Server 已启动"

cd ../question-server
nohup mvn spring-boot:run -Dspring-boot.run.profiles=$ENV > ../logs/question.log 2>&1 &
echo "Question Server 已启动"

cd ../note-server
nohup mvn spring-boot:run -Dspring-boot.run.profiles=$ENV > ../logs/note.log 2>&1 &
echo "Note Server 已启动"

cd ../resource-server
nohup mvn spring-boot:run -Dspring-boot.run.profiles=$ENV > ../logs/resource.log 2>&1 &
echo "Resource Server 已启动"

echo ""
echo "所有服务已启动！日志文件在 logs/ 目录下"
```

## 🛠️ 常见问题

### Q1: 如何在 IDE 中切换环境？
**A:** 在 IDEA 的 Run Configuration 中添加 VM Options:
```
-Dspring.profiles.active=prod
```

### Q2: 为什么要分开配置？
**A:** 
- 开发环境和生产环境隔离
- 避免敏感配置泄露
- 方便 CI/CD 自动化部署

### Q3: 如何验证当前使用的配置？
**A:** 查看启动日志中的这行：
```
The following profiles are active: dev
```
