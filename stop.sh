#!/bin/bash

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
LOG_DIR="${SCRIPT_DIR}/logs"

echo "========================================"
echo -e "  ${YELLOW}Learn Platform 服务停止脚本${NC}"
echo "========================================"
echo ""

# 停止函数
stop_service() {
    local service_name=$1
    
    if [ -f "${LOG_DIR}/${service_name}.pid" ]; then
        local pid=$(cat "${LOG_DIR}/${service_name}.pid")
        if ps -p ${pid} > /dev/null 2>&1; then
            echo -n "  停止 ${service_name} (PID: ${pid})... "
            kill ${pid} > /dev/null 2>&1
            sleep 2
            # 如果还在运行，强制停止
            if ps -p ${pid} > /dev/null 2>&1; then
                kill -9 ${pid} > /dev/null 2>&1
                echo -e "${RED}强制停止${NC}"
            else
                echo -e "${GREEN}✓ 已停止${NC}"
            fi
        else
            echo "  ${service_name} 未运行"
        fi
        rm -f "${LOG_DIR}/${service_name}.pid"
    else
        echo "  ${service_name} PID 文件不存在"
    fi
}

# 停止各个服务
stop_service "gateway-server"
stop_service "auth-server"
stop_service "user-server"
stop_service "question-server"
stop_service "note-server"
stop_service "resource-server"

echo ""
echo "========================================"
echo -e "  ${GREEN}所有服务已停止${NC}"
echo "========================================"
echo ""
