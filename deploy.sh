#!/bin/bash

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

echo "========================================"
echo -e "  ${BLUE}Learn Platform 快速部署脚本${NC}"
echo "========================================"
echo ""

# 获取脚本所在目录
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
cd "${SCRIPT_DIR}"

# 1. 检查环境
echo -e "${YELLOW}[步骤 1/5] 检查环境...${NC}"
if ! command -v java &> /dev/null; then
    echo -e "${RED}[错误] 未检测到 Java 环境${NC}"
    exit 1
fi

if ! command -v mvn &> /dev/null; then
    echo -e "${RED}[错误] 未检测到 Maven 环境${NC}"
    exit 1
fi

echo -e "${GREEN}[成功] Java 和 Maven 已就绪${NC}"
echo ""

# 2. 停止所有服务
echo -e "${YELLOW}[步骤 2/5] 停止现有服务...${NC}"
if [ -f "./stop.sh" ]; then
    ./stop.sh > /dev/null 2>&1
    sleep 2
    echo -e "${GREEN}[完成] 服务已停止${NC}"
else
    echo "[跳过] stop.sh 不存在"
fi
echo ""

# 3. 构建项目
echo -e "${YELLOW}[步骤 3/5] 构建项目...${NC}"
mvn clean package -DskipTests -q
if [ $? -eq 0 ]; then
    echo -e "${GREEN}[成功] 项目构建完成${NC}"
else
    echo -e "${RED}[失败] 项目构建失败${NC}"
    exit 1
fi
echo ""

# 4. 复制 JAR 文件
echo -e "${YELLOW}[步骤 4/5] 复制 JAR 文件到 jars/ 目录...${NC}"
mkdir -p jars

cp auth-server/target/*.jar jars/auth-server.jar 2>/dev/null && echo "  ✓ auth-server.jar"
cp user-server/target/*.jar jars/user-server.jar 2>/dev/null && echo "  ✓ user-server.jar"
cp question-server/target/*.jar jars/question-server.jar 2>/dev/null && echo "  ✓ question-server.jar"
cp note-server/target/*.jar jars/note-server.jar 2>/dev/null && echo "  ✓ note-server.jar"
cp resource-server/target/*.jar jars/resource-server.jar 2>/dev/null && echo "  ✓ resource-server.jar"
cp gateway-server/target/*.jar jars/gateway-server.jar 2>/dev/null && echo "  ✓ gateway-server.jar"

echo -e "${GREEN}[成功] 所有 JAR 文件已复制${NC}"
echo ""

# 5. 启动服务
echo -e "${YELLOW}[步骤 5/5] 启动所有服务...${NC}"
ENV=${1:-dev}

if [ -f "./startup.sh" ]; then
    ./startup.sh ${ENV}
else
    echo -e "${RED}[错误] startup.sh 不存在${NC}"
    exit 1
fi

echo ""
echo "========================================"
echo -e "  ${GREEN}部署完成！${NC}"
echo "========================================"
echo ""
echo "提示:"
echo "  - 查看日志：tail -f logs/<service-name>.log"
echo "  - 停止服务：./stop.sh"
echo "  - 健康检查：curl http://localhost:8800/actuator/health"
echo ""
