@echo off
chcp 65001 >nul
echo ====================================
echo 萃栈平台 - Gateway 连通性测试
echo ====================================
echo.

echo [测试 1] 检查 Nacos 是否运行...
curl -s http://localhost:8848/nacos/ >nul 2>&1
if %errorlevel% equ 0 (
    echo ✅ Nacos 可访问
) else (
    echo ❌ Nacos 无法访问，请先启动 Nacos
    goto :end
)

echo.
echo [测试 2] 检查 auth-server...
curl -s http://localhost:8801/actuator/health | findstr "status" >nul 2>&1
if %errorlevel% equ 0 (
    echo ✅ auth-server 运行正常
) else (
    echo ❌ auth-server 未运行或异常
)

echo.
echo [测试 3] 检查 Gateway...
curl -s http://localhost:8800/actuator/health | findstr "status" >nul 2>&1
if %errorlevel% equ 0 (
    echo ✅ Gateway 运行正常
) else (
    echo ❌ Gateway 未运行或异常
)

echo.
echo [测试 4] 直接调用 auth-server（不经过网关）...
curl -X POST http://localhost:8801/auth/wxLogin -H "Content-Type: application/json" -d "{\"code\":\"test\",\"nickName\":\"test\"}" 2>nul
echo.

echo.
echo [测试 5] 通过 Gateway 调用...
curl -X POST http://localhost:8800/api/auth/wxLogin -H "Content-Type: application/json" -d "{\"code\":\"test\",\"nickName\":\"test\"}" 2>nul
echo.

echo.
echo [测试 6] 查看 Gateway 路由...
curl -s http://localhost:8800/actuator/gateway/routes 2>nul | findstr "auth-server" >nul
if %errorlevel% equ 0 (
    echo ✅ Gateway 已加载 auth-server 路由
) else (
    echo ❌ Gateway 未找到 auth-server 路由
)

:end
echo.
echo ====================================
echo 测试完成
echo ====================================
pause
