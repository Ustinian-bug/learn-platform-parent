# Learn Platform 环境配置快速参考

## 📋 配置文件结构

每个服务现在包含 3 个配置文件：

```
src/main/resources/
├── application.yaml          # 主配置（固定不变）
├── application-dev.yml       # 开发环境配置
└── application-prod.yml      # 生产环境配置
```

## 🚀 一键启动

### Windows
```batch
# 开发环境（默认）
startup.bat

# 生产环境
startup.bat prod
```

### Linux/Mac
```bash
# 开发环境（默认）
chmod +x startup.sh
./startup.sh

# 生产环境
./startup.sh prod
```

## 🔧 手动切换环境

### 方法 1: Maven 命令
```bash
# 开发环境
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# 生产环境
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

### 方法 2: Jar 包运行
```bash
# 开发环境
java -jar target/xxx-server.jar

# 生产环境
java -jar target/xxx-server.jar --spring.profiles.active=prod
```

### 方法 3: IDEA 配置
在 Run Configuration 的 VM Options 中添加：
```
-Dspring.profiles.active=prod
```

## 📝 环境差异对比

| 配置项 | 开发环境 (dev) | 生产环境 (prod) |
|--------|---------------|----------------|
| **SQL 日志** | ✅ 开启 (StdOutImpl) | ❌ 关闭 (NoLoggingImpl) |
| **数据库连接** | localhost:3306 | 可配置环境变量 |
| **Nacos** | 本地/可选禁用 | 生产服务器地址 |
| **JWT Secret** | 固定值 | 环境变量优先 |
| **微信配置** | 测试账号 | 生产账号（环境变量） |
| **ID 生成策略** | auto | assign_id |

## 🔐 生产环境变量设置

### Linux/Mac
```bash
export DB_USERNAME=prod_user
export DB_PASSWORD=prod_password_123
export NACOS_SERVER_ADDR=nacos.prod.com:8848
export JWT_SECRET=your-super-secret-key-2026
export WX_MINIAPP_APPID=wx_production_appid
export WX_MINIAPP_SECRET=production_secret
```

### Windows
```batch
set DB_USERNAME=prod_user
set DB_PASSWORD=prod_password_123
set NACOS_SERVER_ADDR=nacos.prod.com:8848
set JWT_SECRET=your-super-secret-key-2026
set WX_MINIAPP_APPID=wx_production_appid
set WX_MINIAPP_SECRET=production_secret
```

## 🏷️ 服务端口列表

| 服务 | 端口 | 说明 |
|------|------|------|
| **gateway-server** | 8800 | API 网关（统一入口） |
| **auth-server** | 8801 | 认证授权服务 |
| **user-server** | 8802 | 用户管理服务 |
| **question-server** | 8803 | 题目管理服务 |
| **note-server** | 8804 | 笔记/知识管理 |
| **resource-server** | 8805 | 资源文件管理 |

## 🛠️ 常用命令

### 启动所有服务（开发环境）
```bash
# Windows
startup.bat

# Linux/Mac
./startup.sh
```

### 停止所有服务
```bash
# Windows
stop.bat

# Linux/Mac
./stop.sh
```

### 查看服务状态
```bash
# Windows
tasklist | findstr "Server"

# Linux/Mac
ps aux | grep spring-boot
```

### 查看日志
```bash
# 实时查看某个服务日志
tail -f logs/gateway-server.log

# 查看所有错误日志
grep ERROR logs/*.log
```

## ⚠️ 注意事项

1. **数据库密码修改**: 
   - 开发环境默认密码：`Cmz123..`
   - 生产环境请使用环境变量

2. **Nacos 配置**:
   - 开发环境可以禁用 Nacos
   - 生产环境必须配置正确的 Nacos 地址

3. **敏感配置**:
   - 生产环境不要使用默认的 JWT Secret
   - 微信小程序的 appid 和 secret 要通过环境变量设置

4. **日志管理**:
   - 生产环境建议定期清理日志目录
   - 可以配置日志轮转策略

## 📖 配置示例

### application.yaml（主配置 - 以 user-server 为例）
```yaml
server:
  port: 8802

spring:
  profiles:
    active: dev  # 默认环境
  application:
    name: user-server

mybatis-plus:
  mapper-locations: classpath:mapper/*.xml
  type-aliases-package: com.mzstarter.userserver.entity

spring:
  jackson:
    date-format: yyyy-MM-dd HH:mm:ss
    time-zone: Asia/Shanghai
```

### application-dev.yml（开发环境）
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/learn_platform?...
    username: root
    password: Cmz123..
    
mybatis-plus:
  configuration:
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl
```

### application-prod.yml（生产环境）
```yaml
spring:
  datasource:
    url: jdbc:mysql://prod-db:3306/learn_platform?...
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
    
mybatis-plus:
  configuration:
    log-impl: org.apache.ibatis.logging.nologging.NoLoggingImpl
```

## 🎯 验证配置

启动后检查日志确认环境：
```
The following profiles are active: dev
```

访问健康检查接口：
```bash
curl http://localhost:8800/actuator/health
```

---

**提示**: 更多详细说明请查看 [CONFIG_GUIDE.md](CONFIG_GUIDE.md)
