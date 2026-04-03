@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion

:: 设置环境参数，默认为 dev
set ENV=%1
if "%ENV%"=="" set ENV=dev

echo ========================================
echo   Learn Platform 服务启动脚本 ^(JAR 方式^)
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

echo [信息] 当前环境：%ENV%
echo [信息] 日志目录：%CD%\logs
echo [信息] JAR 目录：%CD%\jars
echo.

:: 创建日志和 jars 目录
if not exist "logs" mkdir logs
if not exist "jars" mkdir jars

:: 检查 JAR 文件是否存在
echo 检查 JAR 文件...
set "SERVICES=gateway-server auth-server user-server question-server note-server resource-server"
set "ALL_JARS_EXIST=true"

for %%s in (%SERVICES%) do (
    if not exist "jars\%%s.jar" (
        echo [错误] jars\%%s.jar 不存在
        set "ALL_JARS_EXIST=false"
    )
)

if "%ALL_JARS_EXIST%"=="false" (
    echo.
    echo [提示] 请先构建项目并复制 JAR 文件到 jars\ 目录
    echo.
    echo 构建命令：
    echo   mvn clean package -DskipTests
    echo.
    echo 复制 JAR 文件示例：
    echo   copy auth-server\target\*.jar jars\auth-server.jar
    echo   copy user-server\target\*.jar jars\user-server.jar
    echo   copy question-server\target\*.jar jars\question-server.jar
    echo   copy note-server\target\*.jar jars\note-server.jar
    echo   copy resource-server\target\*.jar jars\resource-server.jar
    echo   copy gateway-server\target\*.jar jars\gateway-server.jar
    echo.
    pause
    exit /b 1
)

echo [成功] 所有 JAR 文件已就绪
echo.

:: 停止旧进程函数
:stop_old_process
set SERVICE_NAME=%1
set PID_FILE=logs\%SERVICE_NAME%.pid

if exist "%PID_FILE%" (
    set /p OLD_PID=<"%PID_FILE%"
    tasklist /FI "PID eq %OLD_PID%" 2>nul | find "%OLD_PID%" >nul
    if not errorlevel 1 (
        echo [警告] 发现旧进程 %SERVICE_NAME% ^(PID: %OLD_PID%^)，正在停止...
        taskkill /PID %OLD_PID% /F >nul 2>&1
        timeout /t 3 /nobreak >nul
        tasklist /FI "PID eq %OLD_PID%" 2>nul | find "%OLD_PID%" >nul
        if not errorlevel 1 (
            taskkill /PID %OLD_PID% /F >nul 2>&1
        )
    )
    del "%PID_FILE%" >nul 2>&1
)
goto :eof

:: 启动服务函数
:start_service
set SERVICE_NAME=%1
set PORT=%2
set JAR_FILE=jars\%SERVICE_NAME%.jar
set PID_FILE=logs\%SERVICE_NAME%.pid

echo [启动] %SERVICE_NAME% ^(端口：%PORT%^)...

:: 停止旧进程
call :stop_old_process %SERVICE_NAME%

:: 启动新进程
start "%SERVICE_NAME%" cmd /k "title %SERVICE_NAME% && echo Starting %SERVICE_NAME%... && java -jar %JAR_FILE% --spring.profiles.active=%ENV%"

:: 等待进程启动
timeout /t 3 /nobreak >nul

:: 获取 PID（简化处理，实际 PID 在窗口中查看）
echo [成功] %SERVICE_NAME% 已启动
echo.
goto :eof

:: 启动各个服务
echo 开始启动服务...
echo.

call :start_service "gateway-server" "8800"
call :start_service "auth-server" "8801"
call :start_service "user-server" "8802"
call :start_service "question-server" "8803"
call :start_service "note-server" "8804"
call :start_service "resource-server" "8805"

echo.
echo ========================================
echo   所有服务已启动完成！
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
echo 提示:
echo   - 查看日志：打开各服务窗口查看输出
echo   - 停止服务：运行 stop.bat
echo   - 查看进程：任务管理器中查找 java.exe
echo.
pause
