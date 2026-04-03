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
echo -e "  ${BLUE}Learn Platform 服务启动脚本 (JAR 方式)${NC}"
echo -e "  启动环境：${YELLOW}${ENV}${NC}"
echo "========================================"
echo ""

# 检查 Java 环境
if ! command -v java &> /dev/null; then
    echo -e "${RED}[错误] 未检测到 Java 环境，请先安装 JDK 17+${NC}"
    exit 1
fi

# 获取脚本所在目录
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
LOG_DIR="${SCRIPT_DIR}/logs"
JAR_DIR="${SCRIPT_DIR}/jars"

# 创建日志目录和 jars 目录
mkdir -p "${LOG_DIR}"
mkdir -p "${JAR_DIR}"

echo -e "[信息] 当前环境：${YELLOW}${ENV}${NC}"
echo -e "[信息] 日志目录：${LOG_DIR}"
echo -e "[信息] JAR 目录：${JAR_DIR}"
echo ""

# 检查 JAR 文件是否存在
check_jar() {
    local service_name=$1
    local jar_file="${JAR_DIR}/${service_name}.jar"
    
    if [ ! -f "${jar_file}" ]; then
        echo -e "${RED}[错误] ${jar_file} 不存在${NC}"
        echo -e "${YELLOW}提示：请先构建项目并复制 JAR 文件到 jars/ 目录${NC}"
        echo ""
        echo "构建命令："
        echo "  mvn clean package -DskipTests"
        echo ""
        echo "复制 JAR 文件示例："
        echo "  cp auth-server/target/*.jar jars/auth-server.jar"
        echo "  cp user-server/target/*.jar jars/user-server.jar"
        echo "  cp question-server/target/*.jar jars/question-server.jar"
        echo "  cp note-server/target/*.jar jars/note-server.jar"
        echo "  cp resource-server/target/*.jar jars/resource-server.jar"
        echo "  cp gateway-server/target/*.jar jars/gateway-server.jar"
        echo ""
        return 1
    fi
    return 0
}

# 检查所有 JAR 文件
echo "检查 JAR 文件..."
all_jars_exist=true
for service in gateway-server auth-server user-server question-server note-server resource-server; do
    if ! check_jar "${service}"; then
        all_jars_exist=false
    fi
done

if [ "${all_jars_exist}" = false ]; then
    echo -e "${RED}[错误] 部分 JAR 文件缺失，请按照上述提示构建并复制文件${NC}"
    exit 1
fi

echo -e "${GREEN}[成功] 所有 JAR 文件已就绪${NC}"
echo ""

# 启动函数
start_service() {
    local service_name=$1
    local port=$2
    
    echo -e "[${GREEN}INFO${NC}] 启动 ${service_name} (端口：${port})..."
    
    local jar_file="${JAR_DIR}/${service_name}.jar"
    
    # 停止旧进程（如果存在）
    if [ -f "${LOG_DIR}/${service_name}.pid" ]; then
        local old_pid=$(cat "${LOG_DIR}/${service_name}.pid")
        if ps -p ${old_pid} > /dev/null 2>&1; then
            echo -e "  ${YELLOW}警告：发现旧进程 (PID: ${old_pid})，正在停止...${NC}"
            kill ${old_pid} > /dev/null 2>&1
            sleep 2
            if ps -p ${old_pid} > /dev/null 2>&1; then
                kill -9 ${old_pid} > /dev/null 2>&1
            fi
        fi
        rm -f "${LOG_DIR}/${service_name}.pid"
    fi
    
    # 启动新进程
    nohup java -jar ${jar_file} \
        --spring.profiles.active=${ENV} \
        > "${LOG_DIR}/${service_name}.log" 2>&1 &
    
    local pid=$!
    echo $pid > "${LOG_DIR}/${service_name}.pid"
    echo -e "  ${GREEN}✓${NC} ${service_name} 已启动 (PID: ${pid})"
    echo ""
}

# 启动各个服务
echo "开始启动服务..."
echo ""

start_service "gateway-server" "8800"
sleep 3

start_service "auth-server" "8801"
sleep 3

start_service "user-server" "8802"
sleep 3

start_service "question-server" "8803"
sleep 3

start_service "note-server" "8804"
sleep 3

start_service "resource-server" "8805"

echo ""
echo "========================================"
echo -e "  ${GREEN}所有服务已启动完成！${NC}"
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
echo -e "查看进程：${YELLOW}ps aux | grep spring-boot${NC}"
echo ""
