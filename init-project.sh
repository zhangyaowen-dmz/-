#!/bin/bash

# 项目初始化脚本
# 使用方式: ./init-project.sh <项目名称>

set -e

PROJECT_NAME=${1:-my-project}
PROJECT_DIR=$(pwd)/${PROJECT_NAME}

echo "=============================================="
echo "    项目模板初始化脚本"
echo "=============================================="
echo ""

# 创建项目目录结构
echo "1. 创建项目目录结构..."
mkdir -p ${PROJECT_DIR}
mkdir -p ${PROJECT_DIR}/backend/src/main/java/com/example
mkdir -p ${PROJECT_DIR}/backend/src/main/resources
mkdir -p ${PROJECT_DIR}/backend/src/test/java/com/example
mkdir -p ${PROJECT_DIR}/frontend/src
mkdir -p ${PROJECT_DIR}/docs
mkdir -p ${PROJECT_DIR}/.github/workflows

echo "2. 复制后端代码..."
cp -r backend/src/main/java/com/example/* ${PROJECT_DIR}/backend/src/main/java/com/example/
cp -r backend/src/main/resources/* ${PROJECT_DIR}/backend/src/main/resources/
cp -r backend/src/test/java/com/example/* ${PROJECT_DIR}/backend/src/test/java/com/example/
cp backend/pom.xml ${PROJECT_DIR}/backend/
cp backend/Dockerfile ${PROJECT_DIR}/backend/
cp backend/checkstyle.xml ${PROJECT_DIR}/backend/
cp backend/sonar-project.properties ${PROJECT_DIR}/backend/

echo "3. 复制前端代码..."
cp -r frontend/src/* ${PROJECT_DIR}/frontend/src/
cp frontend/package.json ${PROJECT_DIR}/frontend/
cp frontend/package-lock.json ${PROJECT_DIR}/frontend/
cp frontend/vite.config.ts ${PROJECT_DIR}/frontend/
cp frontend/tsconfig.json ${PROJECT_DIR}/frontend/
cp frontend/tsconfig.node.json ${PROJECT_DIR}/frontend/
cp frontend/index.html ${PROJECT_DIR}/frontend/
cp frontend/Dockerfile ${PROJECT_DIR}/frontend/
cp frontend/.eslintrc.cjs ${PROJECT_DIR}/frontend/
cp frontend/.prettierrc ${PROJECT_DIR}/frontend/
cp frontend/.prettierignore ${PROJECT_DIR}/frontend/
cp frontend/postcss.config.js ${PROJECT_DIR}/frontend/
cp frontend/tailwind.config.js ${PROJECT_DIR}/frontend/

echo "4. 复制配置文件..."
cp pom.xml ${PROJECT_DIR}/
cp docker-compose.yml ${PROJECT_DIR}/
cp .gitignore ${PROJECT_DIR}/
cp .gitmessage ${PROJECT_DIR}/
cp CODEOWNERS ${PROJECT_DIR}/
cp CONTRIBUTING.md ${PROJECT_DIR}/
cp README.md ${PROJECT_DIR}/
cp deploy.sh ${PROJECT_DIR}/
cp env.sh ${PROJECT_DIR}/
cp install-tools.ps1 ${PROJECT_DIR}/
cp -r .github/workflows/* ${PROJECT_DIR}/.github/workflows/

echo "5. 复制文档..."
cp -r docs/* ${PROJECT_DIR}/docs/

echo ""
echo "=============================================="
echo "    项目初始化完成!"
echo "=============================================="
echo ""
echo "项目目录: ${PROJECT_DIR}"
echo ""
echo "接下来请执行:"
echo "  cd ${PROJECT_DIR}"
echo "  # 启动后端"
echo "  cd backend && mvn spring-boot:run"
echo "  # 启动前端"
echo "  cd frontend && npm install && npm run dev"
echo ""