#!/bin/bash

echo "=== Nacos配置中心快速部署脚本 ==="
echo ""

NACOS_VERSION=${1:-v2.2.3}
NACOS_PORT=${2:-8848}
DATA_DIR=${3:-./nacos-data}

echo "配置信息："
echo "  Nacos版本: $NACOS_VERSION"
echo "  端口: $NACOS_PORT"
echo "  数据目录: $DATA_DIR"
echo ""

check_docker() {
    if ! command -v docker &> /dev/null; then
        echo "错误: Docker未安装"
        exit 1
    fi
    
    if ! command -v docker-compose &> /dev/null; then
        echo "错误: Docker Compose未安装"
        exit 1
    fi
}

start_nacos() {
    echo "1. 检查Docker环境..."
    check_docker
    echo "✓ Docker环境检查通过"
    echo ""
    
    echo "2. 创建数据目录..."
    mkdir -p "$DATA_DIR"
    echo "✓ 数据目录创建完成: $DATA_DIR"
    echo ""
    
    echo "3. 启动Nacos服务..."
    docker run -d \
        --name nacos-standalone \
        -p $NACOS_PORT:8848 \
        -p $((NACOS_PORT+1000)):9848 \
        -e MODE=standalone \
        -e JVM_XMS=512m \
        -e JVM_XMX=1024m \
        -v "$DATA_DIR:/home/nacos/data" \
        --restart=always \
        nacos/nacos-server:$NACOS_VERSION
    echo "✓ Nacos服务启动中..."
    echo ""
}

wait_for_nacos() {
    echo "4. 等待Nacos服务就绪..."
    max_attempts=60
    attempt=0
    
    while [ $attempt -lt $max_attempts ]; do
        if curl -s "http://localhost:$NACOS_PORT/nacos/v1/console/health/readiness" > /dev/null 2>&1; then
            echo "✓ Nacos服务就绪"
            return 0
        fi
        
        attempt=$((attempt+1))
        echo "  等待中... ($attempt/$max_attempts)"
        sleep 2
    done
    
    echo "✗ Nacos服务启动超时"
    return 1
}

create_namespace() {
    echo "5. 创建命名空间..."
    
    curl -X POST "http://localhost:$NACOS_PORT/nacos/v1/console/namespace" \
        -d "customNamespaceId=dev&namespaceName=Development&namespaceDesc=Development+Environment" \
        2>/dev/null
    
    curl -X POST "http://localhost:$NACOS_PORT/nacos/v1/console/namespace" \
        -d "customNamespaceId=test&namespaceName=Test&namespaceDesc=Test+Environment" \
        2>/dev/null
    
    curl -X POST "http://localhost:$NACOS_PORT/nacos/v1/console/namespace" \
        -d "customNamespaceId=pre&namespaceName=Pre-Production&namespaceDesc=Pre-Production+Environment" \
        2>/dev/null
    
    curl -X POST "http://localhost:$NACOS_PORT/nacos/v1/console/namespace" \
        -d "customNamespaceId=prod&namespaceName=Production&namespaceDesc=Production+Environment" \
        2>/dev/null
    
    echo "✓ 命名空间创建完成"
    echo ""
}

import_config() {
    echo "6. 导入配置模板..."
    
    TEMPLATE_DIR="./docs/nacos-templates"
    
    if [ -d "$TEMPLATE_DIR" ]; then
        echo "  找到配置模板目录: $TEMPLATE_DIR"
        echo "  请手动导入以下配置文件到Nacos："
        echo ""
        ls -1 "$TEMPLATE_DIR"/*.yaml
        echo ""
        echo "  导入步骤："
        echo "    1. 访问 http://localhost:$NACOS_PORT/nacos"
        echo "    2. 使用账号密码登录: nacos/nacos"
        echo "    3. 进入配置管理 -> 配置列表"
        echo "    4. 点击导入配置，选择对应的yaml文件"
        echo "    5. 选择对应的Namespace和Group"
        echo ""
    else
        echo "  配置文件模板目录不存在，跳过"
    fi
    
    echo "✓ 配置导入指导完成"
    echo ""
}

show_info() {
    echo "=== 部署完成 ==="
    echo ""
    echo "访问信息："
    echo "  控制台地址: http://localhost:$NACOS_PORT/nacos"
    echo "  默认账号: nacos"
    echo "  默认密码: nacos"
    echo ""
    echo "API地址："
    echo "  配置查询: http://localhost:$NACOS_PORT/nacos/v1/cs/configs"
    echo "  服务注册: http://localhost:$NACOS_PORT/nacos/v1/ns/instance"
    echo ""
    echo "数据目录: $DATA_DIR"
    echo ""
    echo "管理命令："
    echo "  查看日志: docker logs -f nacos-standalone"
    echo "  停止服务: docker stop nacos-standalone"
    echo "  启动服务: docker start nacos-standalone"
    echo "  删除服务: docker rm -f nacos-standalone"
    echo ""
    echo "命名空间ID："
    echo "  dev  - 开发环境"
    echo "  test - 测试环境"
    echo "  pre  - 预发环境"
    echo "  prod - 生产环境"
    echo ""
}

main() {
    start_nacos
    wait_for_nacos
    create_namespace
    import_config
    show_info
}

main
