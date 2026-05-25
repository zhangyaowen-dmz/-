#!/bin/bash

APP_NAME="project-template"
DEFAULT_ENV="dev"

function show_help() {
    echo "=========================================="
    echo "  ${APP_NAME} 环境管理脚本"
    echo "=========================================="
    echo ""
    echo "Usage: $0 [command] [environment]"
    echo ""
    echo "Commands:"
    echo "  ls          - 列出所有可用环境"
    echo "  info        - 显示当前环境信息"
    echo "  use <env>   - 切换到指定环境"
    echo "  start       - 启动应用(使用当前环境)"
    echo "  build       - 构建项目"
    echo "  help        - 显示帮助信息"
    echo ""
    echo "Environments:"
    echo "  dev         - 开发环境 (localhost)"
    echo "  test        - 测试环境"
    echo "  pre         - 预发环境"
    echo "  prod        - 生产环境"
    echo "  docker      - Docker容器环境"
    echo ""
    echo "Examples:"
    echo "  $0 use dev"
    echo "  $0 start"
    echo "  $0 info"
}

function list_envs() {
    echo "=========================================="
    echo "  可用环境列表"
    echo "=========================================="
    echo ""
    echo "  dev         - 开发环境"
    echo "    ├─ 数据库: localhost:3306"
    echo "    ├─ Redis: localhost:6379"
    echo "    └─ MinIO: localhost:9000"
    echo ""
    echo "  test        - 测试环境"
    echo "    ├─ 数据库: test-db:3306"
    echo "    ├─ Redis: test-redis:6379"
    echo "    └─ MinIO: test-minio:9000"
    echo ""
    echo "  pre         - 预发环境"
    echo "    ├─ 数据库: pre-db:3306"
    echo "    ├─ Redis: pre-redis:6379"
    echo "    └─ MinIO: pre-minio:9000"
    echo ""
    echo "  prod        - 生产环境"
    echo "    ├─ 数据库: prod-db:3306 (环境变量注入)"
    echo "    ├─ Redis: prod-redis:6379 (环境变量注入)"
    echo "    └─ MinIO: prod-minio:9000 (环境变量注入)"
    echo ""
    echo "  docker      - Docker容器环境"
    echo "    ├─ 数据库: \${DB_HOST}:\${DB_PORT}"
    echo "    └─ Redis: \${REDIS_HOST}:\${REDIS_PORT}"
}

function show_info() {
    local current_env=$(cat .env 2>/dev/null | grep ACTIVE_PROFILE | cut -d'=' -f2 || echo "$DEFAULT_ENV")
    
    echo "=========================================="
    echo "  当前环境信息"
    echo "=========================================="
    echo ""
    echo "  当前环境: ${current_env}"
    echo ""
    
    case $current_env in
        dev)
            echo "  配置文件: application.yml + application-dev.yml"
            echo "  数据库: jdbc:mysql://localhost:3306/example_db"
            echo "  Redis: localhost:6379"
            echo "  MinIO: http://localhost:9000"
            echo "  日志级别: DEBUG"
            ;;
        test)
            echo "  配置文件: application.yml + application-test.yml"
            echo "  数据库: jdbc:mysql://test-db:3306/example_db"
            echo "  Redis: test-redis:6379"
            echo "  MinIO: http://test-minio:9000"
            echo "  日志级别: INFO"
            ;;
        pre)
            echo "  配置文件: application.yml + application-pre.yml"
            echo "  数据库: jdbc:mysql://pre-db:3306/example_db"
            echo "  Redis: pre-redis:6379"
            echo "  MinIO: http://pre-minio:9000"
            echo "  日志级别: INFO"
            ;;
        prod)
            echo "  配置文件: application.yml + application-prod.yml"
            echo "  数据库: jdbc:mysql://prod-db:3306/example_db (环境变量)"
            echo "  Redis: prod-redis:6379 (环境变量)"
            echo "  MinIO: http://prod-minio:9000 (环境变量)"
            echo "  日志级别: WARN"
            echo "  CORS: https://www.example.com"
            ;;
        docker)
            echo "  配置文件: application.yml + application-docker.yml"
            echo "  数据库: \${DB_HOST}:\${DB_PORT}/\${DB_NAME}"
            echo "  Redis: \${REDIS_HOST}:\${REDIS_PORT}"
            echo "  日志级别: INFO"
            ;;
        *)
            echo "  ⚠️  未知环境配置"
            ;;
    esac
    echo ""
}

function switch_env() {
    local env=$1
    
    case $env in
        dev|test|pre|prod|docker)
            echo "切换到 ${env} 环境..."
            echo "ACTIVE_PROFILE=${env}" > .env
            echo "✅ 已切换到 ${env} 环境"
            echo ""
            echo "下次启动时使用:"
            echo "  mvn spring-boot:run -Dspring-boot.run.profiles=${env}"
            echo "  或"
            echo "  java -jar target/*.jar --spring.profiles.active=${env}"
            ;;
        *)
            echo "❌ 未知环境: ${env}"
            echo "可用环境: dev, test, pre, prod, docker"
            exit 1
            ;;
    esac
}

function start_app() {
    local current_env=$(cat .env 2>/dev/null | grep ACTIVE_PROFILE | cut -d'=' -f2 || echo "$DEFAULT_ENV")
    
    echo "使用 ${current_env} 环境启动应用..."
    cd backend
    mvn spring-boot:run -Dspring-boot.run.profiles=${current_env}
}

function build_project() {
    echo "开始构建项目..."
    mvn clean package -DskipTests
    if [ $? -eq 0 ]; then
        echo "✅ 构建成功"
    else
        echo "❌ 构建失败"
        exit 1
    fi
}

case $1 in
    ls)
        list_envs
        ;;
    info)
        show_info
        ;;
    use)
        if [ -z "$2" ]; then
            echo "请指定环境: $0 use <dev|test|pre|prod|docker>"
            exit 1
        fi
        switch_env $2
        ;;
    start)
        start_app
        ;;
    build)
        build_project
        ;;
    help|--help|-h)
        show_help
        ;;
    *)
        echo "未知命令: $1"
        echo ""
        show_help
        exit 1
        ;;
esac