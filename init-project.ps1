<#
项目初始化脚本 - Windows PowerShell版本
使用方式: .\init-project.ps1 -ProjectName <项目名称>
#>

param(
    [string]$ProjectName = "my-project"
)

$ErrorActionPreference = "Stop"

$ProjectDir = Join-Path (Get-Location) $ProjectName

Write-Host "==============================================" -ForegroundColor Cyan
Write-Host "    项目模板初始化脚本" -ForegroundColor Cyan
Write-Host "==============================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "1. 创建项目目录结构..." -ForegroundColor Cyan
New-Item -ItemType Directory -Path $ProjectDir -Force | Out-Null
New-Item -ItemType Directory -Path "$ProjectDir\backend\src\main\java\com\example" -Force | Out-Null
New-Item -ItemType Directory -Path "$ProjectDir\backend\src\main\resources" -Force | Out-Null
New-Item -ItemType Directory -Path "$ProjectDir\backend\src\test\java\com\example" -Force | Out-Null
New-Item -ItemType Directory -Path "$ProjectDir\frontend\src" -Force | Out-Null
New-Item -ItemType Directory -Path "$ProjectDir\docs" -Force | Out-Null
New-Item -ItemType Directory -Path "$ProjectDir\.github\workflows" -Force | Out-Null

Write-Host "2. 复制后端代码..." -ForegroundColor Cyan
Copy-Item -Path "backend\src\main\java\com\example\*" -Destination "$ProjectDir\backend\src\main\java\com\example\" -Recurse -Force
Copy-Item -Path "backend\src\main\resources\*" -Destination "$ProjectDir\backend\src\main\resources\" -Recurse -Force
Copy-Item -Path "backend\src\test\java\com\example\*" -Destination "$ProjectDir\backend\src\test\java\com\example\" -Recurse -Force
Copy-Item -Path "backend\pom.xml" -Destination "$ProjectDir\backend\" -Force
Copy-Item -Path "backend\Dockerfile" -Destination "$ProjectDir\backend\" -Force
Copy-Item -Path "backend\checkstyle.xml" -Destination "$ProjectDir\backend\" -Force
Copy-Item -Path "backend\sonar-project.properties" -Destination "$ProjectDir\backend\" -Force

Write-Host "3. 复制前端代码..." -ForegroundColor Cyan
Copy-Item -Path "frontend\src\*" -Destination "$ProjectDir\frontend\src\" -Recurse -Force
Copy-Item -Path "frontend\package.json" -Destination "$ProjectDir\frontend\" -Force
Copy-Item -Path "frontend\package-lock.json" -Destination "$ProjectDir\frontend\" -Force
Copy-Item -Path "frontend\vite.config.ts" -Destination "$ProjectDir\frontend\" -Force
Copy-Item -Path "frontend\tsconfig.json" -Destination "$ProjectDir\frontend\" -Force
Copy-Item -Path "frontend\tsconfig.node.json" -Destination "$ProjectDir\frontend\" -Force
Copy-Item -Path "frontend\index.html" -Destination "$ProjectDir\frontend\" -Force
Copy-Item -Path "frontend\Dockerfile" -Destination "$ProjectDir\frontend\" -Force
Copy-Item -Path "frontend\.eslintrc.cjs" -Destination "$ProjectDir\frontend\" -Force
Copy-Item -Path "frontend\.prettierrc" -Destination "$ProjectDir\frontend\" -Force
Copy-Item -Path "frontend\.prettierignore" -Destination "$ProjectDir\frontend\" -Force
Copy-Item -Path "frontend\postcss.config.js" -Destination "$ProjectDir\frontend\" -Force
Copy-Item -Path "frontend\tailwind.config.js" -Destination "$ProjectDir\frontend\" -Force

Write-Host "4. 复制配置文件..." -ForegroundColor Cyan
Copy-Item -Path "pom.xml" -Destination "$ProjectDir\" -Force
Copy-Item -Path "docker-compose.yml" -Destination "$ProjectDir\" -Force
Copy-Item -Path ".gitignore" -Destination "$ProjectDir\" -Force
Copy-Item -Path ".gitmessage" -Destination "$ProjectDir\" -Force
Copy-Item -Path "CODEOWNERS" -Destination "$ProjectDir\" -Force
Copy-Item -Path "CONTRIBUTING.md" -Destination "$ProjectDir\" -Force
Copy-Item -Path "README.md" -Destination "$ProjectDir\" -Force
Copy-Item -Path "deploy.sh" -Destination "$ProjectDir\" -Force
Copy-Item -Path "env.sh" -Destination "$ProjectDir\" -Force
Copy-Item -Path "install-tools.ps1" -Destination "$ProjectDir\" -Force
Copy-Item -Path ".github\workflows\*" -Destination "$ProjectDir\.github\workflows\" -Force

Write-Host "5. 复制文档..." -ForegroundColor Cyan
Copy-Item -Path "docs\*" -Destination "$ProjectDir\docs\" -Recurse -Force

Write-Host ""
Write-Host "==============================================" -ForegroundColor Green
Write-Host "    项目初始化完成!" -ForegroundColor Green
Write-Host "==============================================" -ForegroundColor Green
Write-Host ""
Write-Host "项目目录: $ProjectDir" -ForegroundColor Green
Write-Host ""
Write-Host "接下来请执行:" -ForegroundColor Cyan
Write-Host "  cd $ProjectDir"
Write-Host "  # 启动后端"
Write-Host "  cd backend; mvn spring-boot:run"
Write-Host "  # 启动前端"
Write-Host "  cd frontend; npm install; npm run dev"
Write-Host ""