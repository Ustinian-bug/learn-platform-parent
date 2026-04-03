# Learn Platform - JAR 方式启动说明

## ✅ 修改完成

已将 `startup.sh` 和 `startup.bat` 修改为使用 **JAR 包方式**运行，不再依赖 Maven。

---

## 📋 主要变更

### 1. startup.sh (Linux/Mac)
- ✅ 移除 Maven 命令，改用 `java -jar`
- ✅ 自动检查 JAR 文件是否存在
- ✅ 自动停止旧进程后再启动新进程
- ✅ PID 文件管理更完善
- ✅ 日志输出到统一目录

### 2. startup.bat (Windows)  
- ✅ 移除 Maven 命令，改用 `java -jar`
- ✅ 自动检查 JAR 文件是否存在
- ✅ 自动检测并停止旧进程
- ✅ 每个服务独立窗口显示
- ✅ 完善的错误提示和帮助信息

---

## 🚀 使用方法

### 方式一：一键部署（推荐⭐）

自动化完成构建、复制、启动全流程：

```bash
# Linux/Mac
chmod +x deploy.sh
./deploy.sh              # 开发环境
./deploy.sh prod         # 生产环境

# Windows
deploy.bat               # 开发环境
deploy.bat prod          # 生产环境
```

### 方式二：手动操作

#### 步骤 1: 构建项目
```bash
mvn clean package -DskipTests
```

#### 步骤 2: 复制 JAR 文件
```bash
mkdir jars
cp auth-server/target/*.jar jars/auth-server.jar
cp user-server/target/*.jar jars/user-server.jar
cp question-server/target/*.jar jars/question-server.jar
cp note-server/target/*.jar jars/note-server.jar
cp resource-server/target/*.jar jars/resource-server.jar
cp gateway-server/target/*.jar jars/gateway-server.jar
```

#### 步骤 3: 启动服务
```bash
# Linux/Mac
./startup.sh              # 开发环境
./startup.sh prod         # 生产环境

# Windows
startup.bat               # 开发环境
startup.bat prod          # 生产环境
```

---

## 📁 目录结构

```
learn-platform-parent/
├── jars/                      # JAR 文件目录
│   ├── gateway-server.jar
│   ├── auth-server.jar
│   ├── user-server.jar
│   ├── question-server.jar
│   ├── note-server.jar
│   └── resource-server.jar
├── logs/                      # 日志目录
│   ├── gateway-server.log
│   ├── gateway-server.pid
│   ├── auth-server.log
│   └── ...
├── deploy.sh                  # 一键部署脚本 (Linux/Mac)
├── deploy.bat                 # 一键部署脚本 (Windows)
├── startup.sh                 # 启动脚本 (Linux/Mac)
├── startup.bat                # 启动脚本 (Windows)
├── stop.sh                    # 停止脚本 (Linux/Mac)
└── stop.bat                   # 停止脚本 (Windows)
```

---

## 🔍 功能特性

### 1. JAR 文件检查
启动前自动检查所有 JAR 文件是否就绪，缺失时提供详细指引。

### 2. 旧进程清理
启动新服务前自动检测并停止同名旧进程，避免端口冲突。

### 3. PID 管理
每个服务启动后保存 PID 到 `logs/<service-name>.pid`，便于管理。

### 4. 日志集中管理
所有服务日志输出到 `logs/` 目录，便于查看和分析。

### 5. 环境切换
支持通过参数快速切换环境：
```bash
./startup.sh dev      # 开发环境
./startup.sh prod     # 生产环境
```

---

## ⚠️ 注意事项

### 1. JAR 文件命名
必须按照以下格式命名：
- `gateway-server.jar`
- `auth-server.jar`
- `user-server.jar`
- `question-server.jar`
- `note-server.jar`
- `resource-server.jar`

### 2. 首次使用
首次使用需要先构建项目：
```bash
mvn clean package -DskipTests
```

### 3. 环境变量（生产环境）
生产环境建议设置环境变量：
```bash
export DB_USERNAME=prod_user
export DB_PASSWORD=secure_password
export JWT_SECRET=super_secret_key
```

---

## 🛠️ 常用命令

### 启动相关
```bash
# 一键部署（推荐）
./deploy.sh

# 启动所有服务
./startup.sh

# 启动单个服务
java -jar jars/user-server.jar

# 生产环境启动
java -jar jars/user-server.jar --spring.profiles.active=prod
```

### 停止相关
```bash
# 一键停止
./stop.sh

# 手动停止（通过 PID）
kill $(cat logs/user-server.pid)

# 强制停止
pkill -f "user-server.jar"
```

### 查看相关
```bash
# 查看进程
ps aux | grep ".jar"

# 查看日志
tail -f logs/gateway-server.log

# 查看错误
grep ERROR logs/*.log
```

---

## 📖 对比说明

### JAR 方式 vs Maven 方式

| 特性 | JAR 方式 | Maven 方式 |
|------|---------|-----------|
| **启动速度** | ⚡ 快速 | 🐌 较慢 |
| **资源占用** | ✅ 低 | ❌ 高 |
| **生产环境** | ✅ 推荐 | ❌ 不推荐 |
| **部署要求** | 只需 JRE | 需要 Maven |
| **日志管理** | ✅ 集中 | ❌ 分散 |
| **适用场景** | 生产/测试 | 开发调试 |

---

## 🎯 最佳实践

### 开发环境
```bash
# 使用 IDEA 直接运行 Main 类进行调试
# 或使用 Maven 方式
mvn spring-boot:run -pl user-server
```

### 测试/生产环境
```bash
# 使用一键部署脚本
./deploy.sh prod

# 或手动操作
mvn clean package -DskipTests
./startup.sh prod
```

---

## 📚 相关文档

- [详细使用指南](JAR_STARTUP_GUIDE.md) - 完整的 JAR 方式使用说明
- [环境配置说明](ENVIRONMENT_SETUP.md) - 环境配置快速参考
- [配置指南](CONFIG_GUIDE.md) - 配置文件详细说明

---

**修改时间**: 2026-03-29  
**修改内容**: 将启动脚本改为 JAR 包方式，提升性能和可维护性
