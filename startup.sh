#!/bin/bash

# 设置编码
export LANG=zh_CN.UTF-8

# 环境参数，默认为 dev
ENV=${1:-dev}

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo "========================================"
echo -e "  ${BLUE}Learn Platform 服务启动脚本${NC}"
echo -e "  启动环境：${YELLOW}${ENV}${NC}"
echo "========================================"
echo ""

# 检查 Java 环境
if ! command -v java &> /dev/null; then
    echo -e "${RED}[错误] 未检测到 Java 环境，请先安装 JDK 17+${NC}"
    exit 1
fi

# 检查 Maven 环境
if ! command -v mvn &> /dev/null; then
    echo -e "${YELLOW}[警告] 未检测到 Maven 环境，请确保已安装 Maven${NC}"
fi

# 获取脚本所在目录
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
LOG_DIR="${SCRIPT_DIR}/logs"

# 创建日志目录
mkdir -p "${LOG_DIR}"

echo -e "[信息] 当前环境：${YELLOW}${ENV}${NC}"
echo -e "[信息] 日志目录：${LOG_DIR}"
echo ""

# 启动函数
start_service() {
    local service_name=$1
    local port=$2
    
    echo -e "[${GREEN}INFO${NC}] 启动 ${service_name} (端口：${port})..."
    
    cd "${SCRIPT_DIR}/${service_name}"
    nohup mvn spring-boot:run \
        -Dspring-boot.run.profiles=${ENV} \
        -q > "${LOG_DIR}/${service_name}.log" 2>&1 &
    
    local pid=$!
    echo $pid > "${LOG_DIR}/${service_name}.pid"
    echo -e "  ${GREEN}✓${NC} ${service_name} 已启动 (PID: ${pid})"
    echo ""
    
    cd "${SCRIPT_DIR}"
}

# 启动各个服务
start_service "gateway-server" "8800"
sleep 2

start_service "auth-server" "8801"
sleep 2

start_service "user-server" "8802"
sleep 2

start_service "question-server" "8803"
sleep 2

start_service "note-server" "8804"
sleep 2

start_service "resource-server" "8805"

echo ""
echo "========================================"
echo -e "  ${GREEN}所有服务正在后台启动...${NC}"
echo "========================================"
echo ""
echo "服务端口说明:"
echo "  - Gateway Server:     http://localhost:8800"
echo "  - Auth Server:        http://localhost:8801"
echo "  - User Server:        http://localhost:8802"
echo "  - Question Server:    http://localhost:8803"
echo "  - Note Server:        http://localhost:8804"
echo "  - Resource Server:    http://localhost:8805"
echo ""
echo -e "查看日志：${YELLOW}tail -f ${LOG_DIR}/<service-name>.log${NC}"
echo -e "停止服务：${YELLOW}${SCRIPT_DIR}/stop.sh${NC}"
echo ""
