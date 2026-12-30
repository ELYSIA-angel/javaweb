﻿# 启动后端（本地开发模式）
# 前置：scripts\dev-db.ps1 start 已启动本地 PostgreSQL
# 用法：powershell -ExecutionPolicy Bypass -File scripts\dev-backend.ps1

$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $PSScriptRoot
$backend = Join-Path $root 'backend'
$jar = Join-Path $backend 'target\campuswork-backend-0.1.0.jar'

$port = Test-NetConnection -ComputerName 127.0.0.1 -Port 5432 -WarningAction SilentlyContinue
if (-not $port.TcpTestSucceeded) {
    Write-Output '本地 PostgreSQL 未启动，请先执行：powershell -ExecutionPolicy Bypass -File scripts\dev-db.ps1 start'
    exit 1
}

if (-not (Test-Path $jar)) {
    Write-Output '首次运行，正在构建后端 ...'
    Push-Location $backend
    & .\mvnw.cmd -q -B -DskipTests package
    Pop-Location
}

$env:DB_URL = 'jdbc:postgresql://localhost:5432/campuswork'
$env:DB_USERNAME = 'campuswork'
$env:DB_PASSWORD = 'campuswork'

Write-Output '后端启动中：http://localhost:8080（Ctrl+C 停止）'
java -jar $jar --spring.main.banner-mode=off
