<#
Project Development Environment Check Script
#>

$ErrorActionPreference = "Stop"

function Write-Status {
    param(
        [string]$Message,
        [string]$Type = "info"
    )
    switch ($Type) {
        "success" { Write-Host "[OK] $Message" -ForegroundColor Green }
        "error" { Write-Host "[ERR] $Message" -ForegroundColor Red }
        "warning" { Write-Host "[WARN] $Message" -ForegroundColor Yellow }
        default { Write-Host "[INFO] $Message" -ForegroundColor Cyan }
    }
}

function Test-Command {
    param([string]$Command)
    try {
        Get-Command $Command -ErrorAction Stop | Out-Null
        return $true
    } catch {
        return $false
    }
}

Write-Status "=============================================="
Write-Status "Project Environment Check"
Write-Status "=============================================="
Write-Status ""

Write-Status "Checking Java installation..."
if (Test-Command "java") {
    $javaVersion = java -version 2>&1 | Select-Object -First 1
    Write-Status "Java installed: $javaVersion" "success"
} else {
    Write-Status "Java not installed" "error"
    Write-Status "Download: https://download.oracle.com/java/21/latest/jdk-21_windows-x64_bin.exe" "warning"
}

Write-Status ""
Write-Status "Checking Maven installation..."
if (Test-Command "mvn") {
    $mvnVersion = mvn -v | Select-Object -First 1
    Write-Status "Maven installed: $mvnVersion" "success"
} else {
    Write-Status "Maven not installed" "error"
    Write-Status "Download: https://dlcdn.apache.org/maven/maven-3/3.9.9/binaries/apache-maven-3.9.9-bin.zip" "warning"
}

Write-Status ""
Write-Status "Checking Node.js installation..."
if (Test-Command "node") {
    $nodeVersion = node -v
    Write-Status "Node.js installed: $nodeVersion" "success"
} else {
    Write-Status "Node.js not installed" "error"
    Write-Status "Download: https://nodejs.org/dist/v20.11.0/node-v20.11.0-x64.msi" "warning"
}

Write-Status ""
Write-Status "Checking npm installation..."
if (Test-Command "npm") {
    $npmVersion = npm -v
    Write-Status "npm installed: $npmVersion" "success"
} else {
    Write-Status "npm not installed" "error"
}

Write-Status ""
Write-Status "=============================================="
Write-Status "Environment Check Complete"
Write-Status "=============================================="

Write-Status ""
Write-Status "Next Steps:"
Write-Status "1. Install missing tools if any" "warning"
Write-Status "2. Set JAVA_HOME and MAVEN_HOME environment variables" "warning"
Write-Status "3. Restart terminal and verify project" "warning"
Write-Status ""
Write-Status "Backend: cd backend; mvn spring-boot:run" "info"
Write-Status "Frontend: cd frontend; npm install; npm run dev" "info"
Write-Status ""