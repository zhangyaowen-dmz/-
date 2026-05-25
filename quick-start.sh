#!/bin/bash

# AI项目模板 - 一键启动脚本
# 支持多种启动模式：full、dev、min

set -e

PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$PROJECT_DIR"

echo "=========================================="
echo "   AI项目模板 - 一键启动工具"
echo "=========================================="
echo ""

# 默认模式
MODE=${1:-dev}

# 显示帮助
show_help() {
    echo "使用方式:"
    echo "  $0 [mode]"
    echo ""
    echo "支持的模式:"
    echo "  full  - 完整模式（含Nacos配置中心）"
    echo "  dev   - 开发模式（推荐）"
    echo "  min   - 最小模式（仅核心服务）"
    echo "  stop  - 停止所有服务"
    echo "  down  - 停止并删除容器"
    echo "  logs  - 查看日志"
    echo "  help  - 显示此帮助信息"
    echo ""
    echo "示例:"
    echo "  $0 dev    # 以开发模式启动"
    echo "  $0 min    # 以最小模式启动"
    echo "  $0 stop   # 停止服务"
    echo ""
}

# 检查Docker是否安装
check_docker() {
    if ! command -v docker &> /dev/null; then
        echo "错误: Docker未安装，请先安装Docker"
        echo "下载地址: https://www.docker.com/get-started"
        exit 1
    fi
    
    if ! command -v docker-compose &> /dev/null; then
        echo "错误: Docker Compose未安装，请先安装Docker Compose"
        exit 1
    fi
}

# 启动服务
start_services() {
    local compose_file="docker-compose.$MODE.yml"
    
    if [ ! -f "$compose_file" ]; then
        echo "错误: 配置文件不存在: $compose_file"
        echo "请使用 'help' 查看支持的模式"
        exit 1
    fi
    
    echo "启动模式: $MODE"
    echo "配置文件: $compose_file"
    echo ""
    
    # 检查是否有服务在运行
    if docker-compose -f "$compose_file" ps 2>/dev/null | grep -q "Up"; then
        echo "警告: 检测到有服务正在运行"
        read -p "是否继续? (y/n): " -n 1 -r
        echo
        if [[ ! $REPLY =~ ^[Yy]$ ]]; then
            echo "已取消启动"
            exit 0
        fi
    fi
    
    echo ""
    echo "=========================================="
    echo "正在启动服务，请稍候..."
    echo "=========================================="
    echo ""
    
    docker-compose -f "$compose_file" up -d --build
    
    echo ""
    echo "=========================================="
    echo "服务启动成功！"
    echo "=========================================="
    echo ""
    show_access_info
}

# 停止服务
stop_services() {
    echo "正在停止所有服务..."
    
    for file in docker-compose*.yml; do
        if [ -f "$file" ]; then
            docker-compose -f "$file" stop 2>/dev/null || true
        fi
    done
    
    echo "所有服务已停止"
}

# 停止并删除容器
down_services() {
    echo "正在停止并删除所有服务..."
    
    read -p "此操作会删除所有容器和数据卷，确定继续? (y/n): " -n 1 -r
    echo
    if [[ ! $REPLY =~ ^[Yy]$ ]]; then
        echo "已取消操作"
        exit 0
    fi
    
    for file in docker-compose*.yml; do
        if [ -f "$file" ]; then
            docker-compose -f "$file" down -v 2>/dev/null || true
        fi
    done
    
    echo "所有服务已清理"
}

# 查看日志
show_logs() {
    local compose_file="docker-compose.$MODE.yml"
    if [ ! -f "$compose_file" ]; then
        compose_file="docker-compose.yml"
    fi
    
    echo "查看服务日志 (按Ctrl+C退出)..."
    echo ""
    docker-compose -f "$compose_file" logs -f
}

# 显示访问信息
show_access_info() {
    echo "服务访问地址:"
    echo ""
    echo "  前端页面:       http://localhost:5173"
    echo "  后端API:        http://localhost:8080"
    echo "  API文档:        http://localhost:8080/swagger-ui.html"
    echo ""
    
    if [ "$MODE" = "full" ] || [ "$MODE" = "dev" ]; then
        echo "  MinIO控制台:    http://localhost:9001"
        echo "    账号: admin"
        echo "    密码: admin123"
        echo ""
    fi
    
    if [ "$MODE" = "full" ]; then
        echo "  Nacos控制台:   http://localhost:8848/nacos"
        echo "    账号: nacos"
        echo "    密码: nacos"
        echo ""
    fi
    
    echo "数据库连接信息:"
    echo "  地址: localhost:3306"
    echo "  数据库: example_db"
    echo "  用户名: admin"
    echo "  密码: admin"
    echo ""
    echo "Redis连接信息:"
    echo "  地址: localhost:6379"
    echo ""
    echo "常用命令:"
    echo "  查看日志: $0 logs"
    echo "  停止服务: $0 stop"
    echo "  查看帮助: $0 help"
    echo ""
    echo "等待服务完全就绪..."
    echo "（首次启动可能需要2-3分钟）"
    echo ""
}

# 主逻辑
case "$MODE" in
    full|dev|min)
        check_docker
        start_services
        ;;
    stop)
        stop_services
        ;;
    down)
        down_services
        ;;
    logs)
        MODE=dev
        show_logs
        ;;
    help)
        show_help
        ;;
    *)
        echo "错误: 不支持的模式: $MODE"
        echo ""
        show_help
        exit 1
        ;;
esac
