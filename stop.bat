@echo off
chcp 65001 >nul

echo ========================================
echo   Learn Platform 服务停止脚本
echo ========================================
echo.

:: 停止所有 Java 进程（针对当前项目）
echo [信息] 正在停止所有服务...
echo.

:: 使用 taskkill 停止相关进程
taskkill /FI "WINDOWTITLE eq Gateway-Server-*" /T /F >nul 2>&1
if not errorlevel 1 echo [成功] Gateway Server 已停止

taskkill /FI "WINDOWTITLE eq Auth-Server-*" /T /F >nul 2>&1
if not errorlevel 1 echo [成功] Auth Server 已停止

taskkill /FI "WINDOWTITLE eq User-Server-*" /T /F >nul 2>&1
if not errorlevel 1 echo [成功] User Server 已停止

taskkill /FI "WINDOWTITLE eq Question-Server-*" /T /F >nul 2>&1
if not errorlevel 1 echo [成功] Question Server 已停止

taskkill /FI "WINDOWTITLE eq Note-Server-*" /T /F >nul 2>&1
if not errorlevel 1 echo [成功] Note Server 已停止

taskkill /FI "WINDOWTITLE eq Resource-Server-*" /T /F >nul 2>&1
if not errorlevel 1 echo [成功] Resource Server 已停止

echo.
echo ========================================
echo   所有服务已停止
echo ========================================
echo.
pause
