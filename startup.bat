@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion

:: 设置环境参数，默认为 dev
set ENV=%1
if "%ENV%"=="" set ENV=dev

echo ========================================
echo   Learn Platform 服务启动脚本
echo   启动环境：%ENV%
echo ========================================
echo.

:: 检查 Java 环境
java -version >nul 2>&1
if errorlevel 1 (
    echo [错误] 未检测到 Java 环境，请先安装 JDK 17+
    pause
    exit /b 1
)

:: 检查 Maven 环境
mvn -version >nul 2>&1
if errorlevel 1 (
    echo [警告] 未检测到 Maven 环境，请确保已安装 Maven
)

echo [信息] 当前环境：%ENV%
echo [信息] 日志目录：%CD%\logs
echo.

:: 创建日志目录
if not exist "logs" mkdir logs

:: 启动各个服务（按顺序）
echo [1/6] 启动 Gateway Server (端口：8800)...
cd gateway-server
start "Gateway-Server-%ENV%" cmd /k "title Gateway Server && echo Starting Gateway Server... && mvn spring-boot:run -Dspring-boot.run.profiles=%ENV% -q"
cd ..

echo [2/6] 启动 Auth Server (端口：8801)...
cd auth-server
start "Auth-Server-%ENV%" cmd /k "title Auth Server && echo Starting Auth Server... && mvn spring-boot:run -Dspring-boot.run.profiles=%ENV% -q"
cd ..

echo [3/6] 启动 User Server (端口：8802)...
cd user-server
start "User-Server-%ENV%" cmd /k "title User Server && echo Starting User Server... && mvn spring-boot:run -Dspring-boot.run.profiles=%ENV% -q"
cd ..

echo [4/6] 启动 Question Server (端口：8803)...
cd question-server
start "Question-Server-%ENV%" cmd /k "title Question Server && echo Starting Question Server... && mvn spring-boot:run -Dspring-boot.run.profiles=%ENV% -q"
cd ..

echo [5/6] 启动 Note Server (端口：8804)...
cd note-server
start "Note-Server-%ENV%" cmd /k "title Note Server && echo Starting Note Server... && mvn spring-boot:run -Dspring-boot.run.profiles=%ENV% -q"
cd ..

echo [6/6] 启动 Resource Server (端口：8805)...
cd resource-server
start "Resource-Server-%ENV%" cmd /k "title Resource Server && echo Starting Resource Server... && mvn spring-boot:run -Dspring-boot.run.profiles=%ENV% -q"
cd ..

echo.
echo ========================================
echo   所有服务正在启动...
echo   请查看各个服务窗口确认启动状态
echo ========================================
echo.
echo 服务端口说明:
echo   - Gateway Server:     http://localhost:8800
echo   - Auth Server:        http://localhost:8801
echo   - User Server:        http://localhost:8802
echo   - Question Server:    http://localhost:8803
echo   - Note Server:        http://localhost:8804
echo   - Resource Server:    http://localhost:8805
echo.
echo 提示：可以使用以下命令停止所有服务
echo   taskkill /FI "WINDOWTITLE eq *-Server-%ENV%" /T /F
echo.
pause
