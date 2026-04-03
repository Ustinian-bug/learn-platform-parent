@echo off
chcp 65001 >nul

echo ========================================
echo   Learn Platform 快速部署脚本 ^(JAR 方式^)
echo ========================================
echo.

:: 获取脚本所在目录
cd /d "%~dp0"

:: 1. 检查环境
echo [步骤 1/5] 检查环境...
java -version >nul 2>&1
if errorlevel 1 (
    echo [错误] 未检测到 Java 环境
    pause
    exit /b 1
)

mvn -version >nul 2>&1
if errorlevel 1 (
    echo [错误] 未检测到 Maven 环境
    pause
    exit /b 1
)

echo [成功] Java 和 Maven 已就绪
echo.

:: 2. 停止所有服务
echo [步骤 2/5] 停止现有服务...
if exist "stop.bat" (
    call stop.bat >nul 2>&1
    timeout /t 3 /nobreak >nul
    echo [完成] 服务已停止
) else (
    echo [跳过] stop.bat 不存在
)
echo.

:: 3. 构建项目
echo [步骤 3/5] 构建项目...
call mvn clean package -DskipTests -q
if not errorlevel 1 (
    echo [成功] 项目构建完成
) else (
    echo [失败] 项目构建失败
    pause
    exit /b 1
)
echo.

:: 4. 复制 JAR 文件
echo [步骤 4/5] 复制 JAR 文件到 jars\ 目录...
if not exist "jars" mkdir jars

copy /Y auth-server\target\*.jar jars\auth-server.jar >nul && echo   [OK] auth-server.jar
copy /Y user-server\target\*.jar jars\user-server.jar >nul && echo   [OK] user-server.jar
copy /Y question-server\target\*.jar jars\question-server.jar >nul && echo   [OK] question-server.jar
copy /Y note-server\target\*.jar jars\note-server.jar >nul && echo   [OK] note-server.jar
copy /Y resource-server\target\*.jar jars\resource-server.jar >nul && echo   [OK] resource-server.jar
copy /Y gateway-server\target\*.jar jars\gateway-server.jar >nul && echo   [OK] gateway-server.jar

echo [成功] 所有 JAR 文件已复制
echo.

:: 5. 启动服务
echo [步骤 5/5] 启动所有服务...
set ENV=%1
if "%ENV%"=="" set ENV=dev

if exist "startup.bat" (
    call startup.bat %ENV%
) else (
    echo [错误] startup.bat 不存在
    pause
    exit /b 1
)

echo.
echo ========================================
echo   部署完成！
echo ========================================
echo.
echo 提示:
echo   - 查看日志：打开各服务窗口查看输出
echo   - 停止服务：运行 stop.bat
echo   - 健康检查：curl http://localhost:8800/actuator/health
echo.
pause
