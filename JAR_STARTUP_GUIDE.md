# Learn Platform - JAR 方式启动说明

## 📦 使用 JAR 包方式启动服务

### 🎯 优势对比

| 特性 | Maven 方式 | JAR 方式 |
|------|-----------|---------|
| **启动速度** | 较慢（需要加载 Maven） | 快速直接启动 |
| **资源占用** | 较高（Maven+Java） | 较低（仅 Java） |
| **生产环境** | ❌ 不推荐 | ✅ 推荐方式 |
| **部署便捷** | 需要 Maven 环境 | 只需 JRE |
| **日志管理** | 分散 | 集中管理 |

---

## 🚀 使用步骤

### 1️⃣ 构建项目

首先需要构建项目生成 JAR 文件：

```bash
# 在项目根目录执行
mvn clean package -DskipTests
```

或者单独构建某个模块：

```bash
mvn clean package -DskipTests -pl user-server
```

### 2️⃣ 复制 JAR 文件到 jars 目录

创建 `jars/` 目录并复制所有 JAR 文件：

```bash
# 创建目录
mkdir jars

# 复制所有 JAR 文件
cp auth-server/target/*.jar jars/auth-server.jar
cp user-server/target/*.jar jars/user-server.jar
cp question-server/target/*.jar jars/question-server.jar
cp note-server/target/*.jar jars/note-server.jar
cp resource-server/target/*.jar jars/resource-server.jar
cp gateway-server/target/*.jar jars/gateway-server.jar
```

**Windows PowerShell:**
```powershell
mkdir jars
Copy-Item auth-server\target\*.jar jars\auth-server.jar
Copy-Item user-server\target\*.jar jars\user-server.jar
Copy-Item question-server\target\*.jar jars\question-server.jar
Copy-Item note-server\target\*.jar jars\note-server.jar
Copy-Item resource-server\target\*.jar jars\resource-server.jar
Copy-Item gateway-server\target\*.jar jars\gateway-server.jar
```

**Windows CMD:**
```cmd
mkdir jars
copy auth-server\target\*.jar jars\auth-server.jar
copy user-server\target\*.jar jars\user-server.jar
copy question-server\target\*.jar jars\question-server.jar
copy note-server\target\*.jar jars\note-server.jar
copy resource-server\target\*.jar jars\resource-server.jar
copy gateway-server\target\*.jar jars\gateway-server.jar
```

### 3️⃣ 一键启动服务

#### Linux/Mac:
```bash
# 开发环境
./startup.sh

# 生产环境
./startup.sh prod
```

#### Windows:
```cmd
REM 开发环境
startup.bat

REM 生产环境
startup.bat prod
```

---

## 📝 手动启动单个服务

如果需要手动启动某个服务：

```bash
# 基本语法
java -jar jars/<service-name>.jar --spring.profiles.active=<env>

# 示例：启动用户服务（开发环境）
java -jar jars/user-server.jar --spring.profiles.active=dev

# 示例：启动网关服务（生产环境）
java -jar jars/gateway-server.jar --spring.profiles.active=prod
```

---

## 🔧 环境变量设置（生产环境）

生产环境建议通过环境变量配置敏感信息：

### Linux/Mac:
```bash
export DB_USERNAME=prod_user
export DB_PASSWORD=secure_password
export NACOS_SERVER_ADDR=nacos.prod.com:8848
export JWT_SECRET=super_secret_key_2026
export WX_MINIAPP_APPID=wx_prod_appid
export WX_MINIAPP_SECRET=wx_prod_secret

# 然后启动
./startup.sh prod
```

### Windows:
```cmd
set DB_USERNAME=prod_user
set DB_PASSWORD=secure_password
set NACOS_SERVER_ADDR=nacos.prod.com:8848
set JWT_SECRET=super_secret_key_2026

REM 然后启动
startup.bat prod
```

---

## 🛠️ 常用命令

### 启动服务
```bash
# 一键启动所有服务
./startup.sh              # Linux/Mac 开发环境
./startup.sh prod         # Linux/Mac 生产环境
startup.bat               # Windows 开发环境
startup.bat prod          # Windows 生产环境

# 手动启动单个服务
java -jar jars/user-server.jar
java -jar jars/user-server.jar --spring.profiles.active=prod
```

### 停止服务
```bash
# 一键停止所有服务
./stop.sh                 # Linux/Mac
stop.bat                  # Windows

# 手动停止（通过 PID）
kill $(cat logs/user-server.pid)

# 强制停止（通过进程名）
pkill -f "user-server.jar"
```

### 查看状态
```bash
# 查看进程
ps aux | grep spring-boot
ps aux | grep ".jar"

# 查看日志
tail -f logs/gateway-server.log
tail -f logs/user-server.log

# 查看错误日志
grep ERROR logs/*.log
grep "Exception" logs/*.log
```

### 查看服务健康状态
```bash
# Gateway
curl http://localhost:8800/actuator/health

# Auth Server
curl http://localhost:8801/actuator/health

# User Server
curl http://localhost:8802/actuator/health
```

---

## 📊 目录结构

```
learn-platform-parent/
├── jars/                      # JAR 文件目录（需创建）
│   ├── gateway-server.jar
│   ├── auth-server.jar
│   ├── user-server.jar
│   ├── question-server.jar
│   ├── note-server.jar
│   └── resource-server.jar
├── logs/                      # 日志目录（自动创建）
│   ├── gateway-server.log
│   ├── gateway-server.pid
│   ├── auth-server.log
│   └── ...
├── startup.sh                 # Linux/Mac启动脚本
├── startup.bat                # Windows 启动脚本
├── stop.sh                    # Linux/Mac停止脚本
└── stop.bat                   # Windows 停止脚本
```

---

## ⚠️ 注意事项

### 1. JAR 文件命名
确保 JAR 文件按照以下格式命名：
- `gateway-server.jar`
- `auth-server.jar`
- `user-server.jar`
- `question-server.jar`
- `note-server.jar`
- `resource-server.jar`

### 2. 旧进程清理
脚本会自动检测并停止旧进程，但如果遇到问题可以手动清理：

```bash
# Linux/Mac
ps aux | grep java | grep ".jar"
kill -9 <PID>

# Windows
tasklist | findstr "java.exe"
taskkill /PID <PID> /F
```

### 3. 端口占用
如果端口被占用，可以先停止所有服务再启动：

```bash
# 查看端口占用
netstat -ano | findstr :8800
netstat -ano | findstr :8801

# 停止占用端口的进程（Windows）
taskkill /PID <PID> /F
```

### 4. 内存配置
生产环境可以在启动时配置 JVM 参数：

```bash
java -Xms512m -Xmx1g -jar jars/user-server.jar --spring.profiles.active=prod
```

---

## 🔄 自动化部署脚本示例

### 完整的部署流程：

```bash
#!/bin/bash

echo "========================================"
echo "  Learn Platform 自动化部署脚本"
echo "========================================"

# 1. 拉取最新代码
git pull origin main

# 2. 停止所有服务
./stop.sh

# 3. 构建项目
mvn clean package -DskipTests

# 4. 备份旧 JAR
mkdir -p backup/jars
cp jars/*.jar backup/jars/ 2>/dev/null

# 5. 复制新 JAR
cp auth-server/target/*.jar jars/auth-server.jar
cp user-server/target/*.jar jars/user-server.jar
cp question-server/target/*.jar jars/question-server.jar
cp note-server/target/*.jar jars/note-server.jar
cp resource-server/target/*.jar jars/resource-server.jar
cp gateway-server/target/*.jar jars/gateway-server.jar

# 6. 启动服务
./startup.sh prod

# 7. 检查服务状态
sleep 10
curl http://localhost:8800/actuator/health

echo "部署完成！"
```

---

## 📖 相关文档

- [环境配置说明](ENVIRONMENT_SETUP.md) - 快速开始指南
- [配置指南](CONFIG_GUIDE.md) - 详细配置文档
- [快速参考](QUICK_REFERENCE.md) - 常用命令手册

---

**提示**: JAR 方式是生产环境的标准部署方式，推荐使用！
