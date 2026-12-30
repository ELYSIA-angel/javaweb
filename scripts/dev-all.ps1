﻿# 一键启动本地开发环境：PostgreSQL + 后端 + 前端
# 用法：powershell -ExecutionPolicy Bypass -File scripts\dev-all.ps1

$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $PSScriptRoot

Write-Output '1/4 检查本地 PostgreSQL 环境 ...'
& (Join-Path $PSScriptRoot 'env-setup.ps1') | Out-Host

Write-Output '2/4 启动本地 PostgreSQL ...'
& (Join-Path $PSScriptRoot 'dev-db.ps1') start | Out-Host

Write-Output '3/4 构建后端并准备数据库 ...'
$backend = Join-Path $root 'backend'
$jar = Join-Path $backend 'target\campuswork-backend-0.1.0.jar'
if (-not (Test-Path $jar)) {
    Push-Location $backend
    & .\mvnw.cmd -q -B -DskipTests package
    Pop-Location
}
$driver = Get-ChildItem (Join-Path $env:USERPROFILE '.m2\repository\org\postgresql\postgresql') -Recurse -Filter 'postgresql-*.jar' -ErrorAction SilentlyContinue | Select-Object -First 1
if ($driver) {
    java -cp $driver.FullName (Join-Path $PSScriptRoot 'InitDb.java') | Out-Host
} else {
    Write-Output '未找到 PostgreSQL JDBC 驱动，跳过数据库创建（后端首次启动前请先构建一次 backend）'
}

Write-Output '4/4 在新窗口启动后端与前端 ...'
Start-Process powershell -ArgumentList '-NoExit', '-ExecutionPolicy', 'Bypass', '-File', (Join-Path $PSScriptRoot 'dev-backend.ps1')
Start-Process powershell -ArgumentList '-NoExit', '-ExecutionPolicy', 'Bypass', '-File', (Join-Path $PSScriptRoot 'dev-frontend.ps1')

Write-Output ''
Write-Output '已启动：'
Write-Output '  前端  http://localhost:5173'
Write-Output '  后端  http://localhost:8080'
Write-Output '  演示账号  admin / jiaowu / teacher1 / teacher2 / student1 ~ student8'
Write-Output '  统一密码  123456'
